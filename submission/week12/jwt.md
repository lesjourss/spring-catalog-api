# Jawaban JWT Week 12

## Question 1: Mengapa JWT lebih baik daripada session-based authentication?

JWT tidak selalu lebih baik; pilihannya bergantung pada kebutuhan aplikasi. Pada autentikasi JWT stateless, server dapat memvalidasi token dengan key tanpa mencari sesi di penyimpanan terpusat untuk setiap request. Ini memudahkan beberapa instance backend melayani request yang sama. Sebaliknya, session berbasis server lebih mudah dicabut secara langsung. JWT juga membutuhkan pengelolaan kedaluwarsa dan pencabutan token, serta perlindungan dari pencurian token.

## Question 2: Mengapa secret key harus disimpan di environment variable, bukan di application.properties?

Secret yang ditulis langsung dalam `application.properties` bisa ikut ter-commit dan tersebar melalui repository. Environment variable memisahkan nilai rahasia dari kode dan memungkinkan konfigurasi berbeda di tiap lingkungan. Cara ini bukan jaminan keamanan mutlak: akses ke environment tetap harus dibatasi, dan secret manager lebih tepat untuk banyak deployment produksi. File properties boleh memuat referensi `${JWT_SECRET}`, bukan nilai secret-nya.

## Question 3: Mengapa JwtAuthenticationFilter harus berjalan sebelum UsernamePasswordAuthenticationFilter?

Filter JWT perlu memeriksa Bearer token dan mengisi `SecurityContext` sebelum tahap pemeriksaan autentikasi dan otorisasi yang mengandalkan identitas tersebut. Menempatkannya sebelum `UsernamePasswordAuthenticationFilter` adalah posisi yang lazim dalam rantai Spring Security. Urutan tepat relatif terhadap filter itu bukan satu-satunya susunan yang mungkin, terutama ketika form login dinonaktifkan; yang penting autentikasi JWT selesai sebelum otorisasi dilakukan.

## Question 4: Mengapa endpoint `/api/auth/**` harus public, sedangkan `/api/products/**` harus authenticated?

Pengguna harus dapat mengakses endpoint login sebelum memiliki token. Karena itu `/api/auth/**` diizinkan tanpa autentikasi. Endpoint `/api/products/**` dilindungi agar operasi produk hanya dapat dilakukan setelah backend memverifikasi identitas melalui token yang valid. Aturan ini tetap tidak membedakan hak akses berdasarkan peran.

## Question 5: Mengapa token yang sudah dikirim dari browser masih valid setelah logout di frontend?

Logout pada lab hanya menghapus token dari `localStorage` browser. Server tidak menyimpan sesi atau daftar token yang telah dicabut, sehingga salinan token yang masih memiliki signature valid dan belum kedaluwarsa tetap diterima. Pencabutan sebelum expiry memerlukan mekanisme tambahan di server, misalnya daftar token yang dicabut atau perubahan strategi autentikasi.
