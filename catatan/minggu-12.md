# Catatan Minggu 12: REST API dengan Spring Boot

## Yang saya kerjakan
Saya melengkapi REST API aset untuk menambah, melihat, dan menghapus aset. Controller menerima permintaan HTTP, Service memprosesnya, dan Repository menyimpan data di memori. API diuji dengan Minggu12AsetApiTest dan Swagger UI.

## Keputusan desain
Atribut dari AsetRequest dipilih sesuai jenis aset lalu diteruskan ke AsetFactory. Atribut wajib yang null ditolak oleh factory atau model dan dikembalikan sebagai 400. Aset yang tidak ditemukan dikembalikan sebagai 404.

## Kendala
Bingung mencari letak file Minggu 12, dan kesulitan mencari folder api

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: AsetService, AsetController, GlobalExceptionHandler, dan draf catatan ini
- Prompt utama: menempelkan tugas Minggu 12 dan langkah-langkah mengerjakannya
- Yang saya ubah atau tolak dari saran AI, dan alasannya: tidak ada
- Satu hal yang saya pahami lebih baik sekarang: Controller hanya mengurus HTTP, sedangkan logika ada di Service