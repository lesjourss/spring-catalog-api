package com.budiluhur.spring.catalog.api.service;

import com.budiluhur.spring.catalog.api.dto.ProductUpdateRequest;
import com.budiluhur.spring.catalog.api.exception.DuplicateProductIdException;
import com.budiluhur.spring.catalog.api.model.Product;
import com.budiluhur.spring.catalog.api.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

class ProductServiceTest {

    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final ProductService productService = new ProductService(productRepository);

    @Test
    void updateProductCanChangeId() {
        Product existingProduct = new Product("old-id", "Buku", 12000.0);
        ProductUpdateRequest request = new ProductUpdateRequest();
        request.setId("new-id");
        request.setName("Buku Baru");
        request.setPrice(15000.0);

        when(productRepository.findById("old-id")).thenReturn(Optional.of(existingProduct));
        when(productRepository.existsById("new-id")).thenReturn(false);
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product updatedProduct = productService.updateProduct("old-id", request);

        ArgumentCaptor<Product> savedProduct = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).delete(existingProduct);
        verify(productRepository).flush();
        verify(productRepository).save(savedProduct.capture());
        assertEquals("new-id", updatedProduct.getId());
        assertEquals("new-id", savedProduct.getValue().getId());
        assertEquals("Buku Baru", updatedProduct.getName());
        assertEquals(15000.0, updatedProduct.getPrice());
    }

    @Test
    void updateProductRejectsAnIdAlreadyInUse() {
        Product existingProduct = new Product("old-id", "Buku", 12000.0);
        ProductUpdateRequest request = new ProductUpdateRequest();
        request.setId("taken-id");
        request.setName("Buku Baru");
        request.setPrice(15000.0);

        when(productRepository.findById("old-id")).thenReturn(Optional.of(existingProduct));
        when(productRepository.existsById("taken-id")).thenReturn(true);

        assertThrows(
                DuplicateProductIdException.class,
                () -> productService.updateProduct("old-id", request));

        verify(productRepository, never()).delete(existingProduct);
        verify(productRepository, never()).save(any(Product.class));
    }
}
