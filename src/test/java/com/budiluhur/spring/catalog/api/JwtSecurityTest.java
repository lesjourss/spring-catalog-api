package com.budiluhur.spring.catalog.api;

import com.budiluhur.spring.catalog.api.config.JwtAuthenticationFilter;
import com.budiluhur.spring.catalog.api.config.JwtUtils;
import com.budiluhur.spring.catalog.api.config.SecurityConfig;
import com.budiluhur.spring.catalog.api.controller.AuthController;
import com.budiluhur.spring.catalog.api.controller.ProductController;
import com.budiluhur.spring.catalog.api.service.ProductService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.web.WebAppConfiguration;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringJUnitConfig(JwtSecurityTest.Config.class)
@WebAppConfiguration
@TestPropertySource(properties = "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=")
class JwtSecurityTest {
    @Configuration
    @EnableWebMvc
    @Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtUtils.class, AuthController.class, ProductController.class})
    static class Config { }

    @MockitoBean
    ProductService products;
    @org.springframework.beans.factory.annotation.Autowired
    WebApplicationContext context;
    @org.springframework.beans.factory.annotation.Autowired
    JwtUtils jwt;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(SecurityMockMvcConfigurers.springSecurity()).build();
    }

    @Test
    void loginAndProtectedProducts() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"password123\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
        when(products.getAllProducts()).thenReturn(List.of());
        mvc.perform(get("/api/products").header("Authorization", "Bearer " + jwt.generateToken("admin")))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void rejectsMissingInvalidAndExpiredTokensForAllMethods() throws Exception {
        String expired = Jwts.builder().setSubject("admin").setExpiration(new Date(System.currentTimeMillis() - 10000))
                .signWith(Keys.hmacShaKeyFor("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256).compact();
        for (String token : List.of("", "Bearer invalid", "Bearer " + expired)) {
            mvc.perform(get("/api/products").header("Authorization", token)).andExpect(status().isUnauthorized());
            mvc.perform(post("/api/products").header("Authorization", token)).andExpect(status().isUnauthorized());
            mvc.perform(put("/api/products/1").header("Authorization", token)).andExpect(status().isUnauthorized());
            mvc.perform(delete("/api/products/1").header("Authorization", token)).andExpect(status().isUnauthorized());
        }
    }

    @Test
    void permitsCorsPreflight() throws Exception {
        for (String path : List.of("/api/auth/login", "/api/products")) {
            mvc.perform(options(path).header("Origin", "http://localhost:5500")
                    .header("Access-Control-Request-Method", "POST")
                    .header("Access-Control-Request-Headers", "authorization,content-type"))
                    .andExpect(status().isOk()).andExpect(header().exists("Access-Control-Allow-Origin"));
        }
    }
}
