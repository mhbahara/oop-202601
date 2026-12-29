# Catatan Minggu 11: DAO dan JDBC

## Yang saya kerjakan
Minggu 11 data aset dan peminjaman disimpan di PostgreSQL melalui JDBC. JdbcAsetDAO dipakai untuk menyimpan, mencari, memperbarui, dan menghapus aset. JdbcPeminjamanDAO dipakai untuk menyimpan peminjaman, mencarinya, dan memperbarui statusnya. Database dijalankan dengan Docker, lalu diuji dengan Minggu11DaoTest.

## Keputusan desain
Semua jenis aset disimpan di satu tabel dan dibedakan dengan kolom jenis. Kolom yang tidak dipakai diisi NULL. Kelebihannya, query sederhana karena tidak perlu JOIN antar tabel aset. Kekurangannya, banyak kolom kosong dan database tidak memaksa kolom khusus tiap jenis terisi.

## Kendala
Docker Desktop belum berjalan, sehingga saya membukanya dulu. Image postgres:16 juga sempat gagal diunduh karena masalah jaringan, dan berhasil setelah koneksi diperbaiki. Skrip uji.ps1 diblokir Execution Policy, sehingga dijalankan dengan -ExecutionPolicy Bypass. Hasil akhirnya 86 tes lulus tanpa gagal dan tanpa di-skip.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: seluruh implementasi JdbcAsetDAO dan JdbcPeminjamanDAO, langkah menjalankan database dan tes, serta draf catatan
- Prompt utama:
  1. Menempelkan panduan setting PostgreSQL/JDBC dan tugas Minggu 11
  2. "BANTU SAYA MENGERJAKAN MINGGU 11 TANPA EROR DAN MUDAH DIPAHAMI CARA MENGERJAKANNYA"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: tidak ada, kode dipakai apa adanya setelah lulus tes
- Satu hal yang saya pahami lebih baik sekarang: PreparedStatement mencegah SQL injection karena input dikirim sebagai data, bukan bagian dari perintah SQL