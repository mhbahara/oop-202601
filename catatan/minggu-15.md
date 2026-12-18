# Catatan Minggu 15: Ulasan Sejawat dan Dokumentasi

## Yang saya kerjakan
Saya menambah dokumentasi cara menjalankan aplikasi di README, JavaDoc pada kelas API utama, dan anotasi OpenAPI untuk endpoint aset, peminjaman, dan laporan. Saya juga menyiapkan catatan ini dan mengecek ulang rubrik ulasan sejawat. PR belum dibuka karena belum ada commit/push; ulasan dua PR teman juga masih menunggu PR dari dosen.

## Keputusan desain
Dokumentasi memakai bahasa Indonesia dan contoh perintah PowerShell serta Bash. OpenAPI memakai `springdoc` yang sudah ada, tanpa menambah dependensi baru. Saya tidak mengubah logika bisnis atau kontrak dosen; perubahan hanya dokumentasi dan anotasi.

## Kendala
PR dan ulasan sejawat belum bisa dikerjakan karena instruksi melarang commit/push dan dosen belum memberikan dua PR yang harus diulas. Saya menyiapkan rubrik dan menunggu penugasan tersebut.

## Penggunaan AI
- Alat yang dipakai: ChatGPT
- Bagian yang dibantu AI: draf README, JavaDoc, dan anotasi OpenAPI.
- Prompt utama: "Bantu rapikan README dan JavaDoc API ini. Jelaskan cara menjalankan aplikasinya dan lengkapi dokumentasi Swagger tanpa mengubah logika."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya tolak dependensi dan perubahan kontrak yang diusulkan karena `springdoc` sudah tersedia dan kontrak dosen harus utuh; saya cek sendiri isi Swagger dan perintah menjalankan aplikasi.
- Satu hal yang saya pahami lebih baik sekarang: dokumentasi yang baik harus menjelaskan cara menjalankan aplikasi dan makna setiap endpoint, bukan hanya daftar URL.
