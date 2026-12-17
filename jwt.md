2411501642 - R.Ezra Rahmaditya - Java Week 12

Question 1: Mengapa JWT lebih baik daripada session-based authentication?
Karena JWT bersifat stateless, jadi server tidak perlu menyimpan data sesi setiap user. Server cukup memeriksa tanda tangan dan masa berlaku token di setiap request. Ini lebih ringan, mudah di-scale, dan cocok untuk REST API dengan frontend yang terpisah.

Question 2: Mengapa secret key harus disimpan di environment variable, bukan di application.properties?
Karena application.properties ikut ter-commit ke GitHub, sehingga secret bisa terlihat orang lain. Kalau secret bocor, siapa saja bisa membuat token palsu yang dianggap valid oleh server. Dengan environment variable, secret tetap di luar kode dan bisa diganti tanpa mengubah source code.

Question 3: Mengapa JwtAuthenticationFilter harus berjalan sebelum UsernamePasswordAuthenticationFilter?
Karena filter JWT harus memeriksa token dan mengisi identitas user ke SecurityContext lebih dulu. Kalau berjalan sesudahnya, request sudah dianggap anonim dan langsung ditolak, padahal tokennya sebenarnya valid.

Question 4: Mengapa endpoint /api/auth/** harus public, sedangkan /api/products/** harus authenticated?
Karena saat login user belum punya token, jadi kalau endpoint login diproteksi maka tidak ada yang bisa login. Sedangkan /api/products/** berisi data yang harus dilindungi, sehingga hanya user dengan token valid yang boleh mengaksesnya.

Question 5: Mengapa token yang sudah dikirim dari browser masih valid setelah logout di frontend?
Karena logout di frontend hanya menghapus token dari localStorage di browser. Server tidak menyimpan daftar token, jadi token yang sudah tersalin tetap valid sampai masa berlakunya habis, yaitu 24 jam.