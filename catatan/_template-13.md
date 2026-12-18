# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan
- Menambah validasi Jakarta di `AsetRequest` dan `@Valid` di controller.
- Melengkapi `GlobalExceptionHandler` agar error jadi format `KesalahanApi`.
- Membuat endpoint laporan `/api/laporan/aset-per-jenis` dengan stream.
- Menambah kelas generik `Halaman<T>` sebagai pembungkus hasil daftar.

## Keputusan desain
- `jenis`, `kode`, dan `nama` divalidasi dengan anotasi (`@NotNull`/`@NotBlank`).
- Atribut yang bergantung pada jenis tidak dipaksa anotasi khusus, karena aturan detailnya sudah dicek di `AsetFactory`/domain supaya tidak dobel.

## Kendala
- Awalnya validasi tidak jalan karena `@Valid` belum dipasang di controller. Setelah ditambah, pesan error per field muncul.

## Penggunaan AI
- Alat yang dipakai: ChatGPT
- Bagian yang dibantu AI: contoh anotasi validasi dan stream `groupingBy`.
- Prompt utama: "Tolong bantu tambahkan validasi sederhana di request Java Spring dan contoh hitung data per jenis pakai stream."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya sesuaikan nama field dan pesan error agar cocok dengan kode proyek.
- Satu hal yang saya pahami lebih baik sekarang: `@Valid` perlu dipasang di controller supaya anotasi validasi di request benar-benar dicek.
