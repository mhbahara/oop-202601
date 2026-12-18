# Catatan Minggu 14: Integrasi API, Service, DAO, dan PostgreSQL

## Yang saya kerjakan
Saya menyambungkan controller, service, repository, dan DAO. Saya menambah endpoint peminjaman lengkap,
implementasi JDBC untuk aset dan peminjaman, `Dockerfile` serta Compose, dan tes integrasi. Diagram UML
dan laporan juga sudah diperbarui.

## Keputusan desain
Saya memakai profil `jdbc` untuk repository PostgreSQL dan profil default untuk repository memori agar tes
lama tetap hijau. Kontrak dosen tidak diubah; untuk ubah aset saya membuat `AsetPenulis` terpisah.
Keputusan aturan ambigu ada di `docs/asumsi.md`.

## Kendala
Bagian paling sulit adalah menjaga kontrak lama tetap utuh sambil menambah `PATCH` dan `semua()`. Saya
mengatasinya dengan kontrak tambahan dan metode baru di kelas implementasi DAO, bukan di antarmuka dosen.

## Penggunaan AI
- Alat yang dipakai: ChatGPT
- Bagian yang dibantu AI: kerangka `JdbcAsetRepository`, `PeminjamanService`, dan tes integrasi.
- Prompt utama: "Bantu sambungkan controller, service, dan repository Java Spring ini. Jangan taruh SQL di controller. Jelaskan bagian yang kamu buat."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya tolak saran mengubah `AsetRepository` dan `PeminjamanDAO` karena kontrak dosen harus utuh; saya ganti dengan `AsetPenulis` dan metode tambahan di implementasi DAO. Keputusan denda dan status juga saya putuskan sendiri, lalu saya tuliskan di `docs/asumsi.md`.
- Satu hal yang saya pahami lebih baik sekarang: `@Profile` memisahkan implementasi JDBC dan memori tanpa mengubah tes minggu sebelumnya.
