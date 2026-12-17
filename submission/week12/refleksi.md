# Refleksi Week 12

**Bagian kode mana yang memvalidasi JWT?**

`JwtAuthenticationFilter` mengambil Bearer token dari header `Authorization` dan memanggil `JwtUtils.validateToken`. `JwtUtils` mem-parsing token menggunakan signing key untuk memeriksa signature dan masa berlaku. Jika valid, filter menempatkan autentikasi di `SecurityContext`.

**Apa respons API produk ketika request dikirim tanpa token?**

Endpoint `/api/products/**` merespons `401 Unauthorized` karena endpoint tersebut membutuhkan autentikasi dan request tidak memiliki token yang valid.
