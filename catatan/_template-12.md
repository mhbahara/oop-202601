# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
- Membuat endpoint REST untuk aset (`POST`, `GET`, `GET by kode`, `DELETE`) di `AsetController`.
- Memindahkan logika ke `AsetService` dan memakai `AsetFactory` untuk membuat objek aset.
- Menambah penanganan error di `GlobalExceptionHandler` agar kode HTTP sesuai (404/409/400).

## Keputusan desain
- Mapping `AsetRequest` ke `AsetFactory` saya buat berdasarkan `jenis`. Untuk `RUANG` kapasitas diubah ke string (kalau null jadi string kosong supaya tervalidasi). Untuk `LAPTOP` dan `ALAT_LAB` atribut diambil langsung dari field request.

## Kendala
- Awalnya bingung memastikan error 404 muncul saat aset tidak ada, ternyata perlu `GlobalExceptionHandler` agar exception dipetakan ke respons HTTP yang benar.

## Penggunaan AI
- Alat yang dipakai: ChatGPT
- Bagian yang dibantu AI: AsetController, AsetService, GlobalExceptionHandler
- Prompt utama: "Tolong bantu saya bikin API aset Spring Boot minggu 12. Controller cuma panggil service, pembuatan aset pakai AsetFactory."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya cek lagi mapping atribut request ke `AsetFactory` supaya sesuai jenis dan aman kalau ada nilai null.
- Satu hal yang saya pahami lebih baik sekarang: Pemisahan controller, service, dan repository membuat kode lebih rapi dan mudah dites.
