# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan
Saya menambahkan validasi input pada AsetRequest dan @Valid di AsetController. Saya melengkapi GlobalExceptionHandler agar semua error memakai bentuk KesalahanApi. Saya juga membuat laporan di minggu-13

## Keputusan desain
- Hanya jenis (@NotNull), kode, dan nama (@NotBlank) yang divalidasi di request. Atribut khusus jenis tidak diwajibkan di level field, supaya jenis lain tidak ikut tertolak.
- Metode generik hitungPer<T, K> menghitung data per kunci. Metode ini bisa dipakai untuk tipe data lain, dan tipenya tetap diperiksa saat kompilasi.

## Kendala
Saya sempat bingung mencari letak AsetRequest.java dan GlobalExceptionHandler.java. Saya mengatasinya dengan menelusuri folder di panel Explorer: AsetRequest ada di folder aset, sedangkan GlobalExceptionHandler ada di folder error.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: AsetRequest, AsetController (@Valid), GlobalExceptionHandler, LaporanController (asetPerJenis, hitungPer), dan draf catatan ini.
- Prompt utama: meminta penjelasan maksud dari tugas minggu-13
- Yang saya ubah atau tolak dari saran AI, dan alasannya: memakai KesalahanApi dengan dua parameter. Setelah saya kirim berkas aslinya, kodenya diperbaiki menjadi tiga parameter (status, pesan, kesalahan).
- Satu hal yang saya pahami lebih baik sekarang: Error validasi terjadi saat input tidak lengkap dan ditampilkan per field di "kesalahan", sedangkan pelanggaran aturan domain.