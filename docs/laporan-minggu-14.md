# Laporan Singkat Minggu 14: Integrasi Individu

## 1. Tujuan dan ruang lingkup
Menyambungkan API, service, repository/DAO, dan PostgreSQL. Yang dibuat: implementasi JDBC `AsetRepository`,
endpoint alur peminjaman, `Dockerfile` + `docker-compose.yml`, UML final, serta keputusan dan tes buatan
untuk aturan ambigu. SQL tetap di DAO dan alur pemanggilan tetap controller -> service -> repository/DAO.

## 2. Desain
- `JdbcAsetRepository` (`@Profile("jdbc")`, `@Primary`) memanggil `JdbcAsetDAO` dari core. Kontrak
  `AsetRepository` yang disediakan dosen tidak diubah; untuk `PATCH /api/aset/{kode}` saya membuat
  kontrak kecil `AsetPenulis` dengan implementasi memori dan JDBC.
- `PeminjamanController` hanya meneruskan request ke `PeminjamanService`. Service yang mengorkestrasi
  `JadwalPeminjaman`, `PeminjamanRepository`, `AsetRepository`, dan `LayananDenda`.
- `PeminjamanRepository` punya dua implementasi: memori (profil default, untuk tes lama) dan JDBC
  (profil `jdbc`, dipakai compose).
- `DendaConfig` memilih `DendaFlat`/`DendaProgresif` lewat `denda.aturan`; `HariTerlambat` mengubah
  selisih waktu menjadi hari bulat sebelum denda dihitung.
- `GlobalExceptionHandler` memetakan error ke `KesalahanApi`: 404 tidak ditemukan, 409 konflik/status,
  400 validasi/durasi, 503 kegagalan akses data.
- Docker Compose menjalankan `db` (Postgres 16 + schema/seed) dan `api` (profil `jdbc`) dengan healthcheck.
  UML di `docs/uml/` sudah disesuaikan dengan kode akhir.

## 3. Hasil
`.\scripts\uji.ps1 -Minggu 14` (rekan bash: `bash scripts/uji.sh`) berakhir dengan **BUILD SUCCESS**:

| Modul | Tanpa database | PostgreSQL lewat Docker |
|---|---|---|
| core | `Tests run: 98, Failures: 0, Errors: 0, Skipped: 10` | `Tests run: 98, Failures: 0, Errors: 0, Skipped: 0` |
| api | `Tests run: 19, Failures: 0, Errors: 0, Skipped: 0` | `Tests run: 19, Failures: 0, Errors: 0, Skipped: 0` |

Tes baru: `KeputusanIntegrasiTest` (6 tes core, A-06 s.d. A-10) dan `Minggu14IntegrasiApiTest`
(6 tes HTTP, alur ajukan -> setujui -> pinjam -> kembalikan, bentrok, denda, dan laporan).
Dengan `docker compose up -d db` dan variabel `DB_URL`/`DB_USER`/`DB_PASSWORD` dari `.env`,
ke-10 tes `Minggu11DaoTest` ikut berjalan dan lulus. `docker compose up` (tanpa `--build`) juga
berhasil membangun image dan menyalakan `db` + `api`; smoke test `POST /api/aset`,
`POST /api/peminjaman`, `GET /api/peminjaman/{id}`, dan `POST .../setujui` memakai profil `jdbc`.

Tautan commit: **masih kosong** (pekerjaan belum di-commit sesuai instruksi).

## 4. Keputusan dan asumsi
Tujuh aturan ambigu dijawab di `docs/asumsi.md` A-01 s.d. A-10, masing-masing dengan tes buatan.
Yang paling berpengaruh: batas bentrok setengah terbuka (A-01), pembulatan keterlambatan ke atas (A-06),
tanpa denda kerusakan tanpa saksi (A-08), dan DIAJUKAN harus disetujui dulu sebelum dibatalkan (A-10).
Asumsi integrasi (profil Spring, SQL tambahan di DAO, `AsetPenulis`, jadwal, strategi denda) juga dicatat
di bagian "Asumsi integrasi lain".

## 5. Kendala dan solusi
1. **Kontrak dosen tidak boleh diubah.** `AsetRepository` tidak punya metode ubah, padahal FR-1 butuh
   `PATCH`. Solusinya: `AsetPenulis` dipisah dan konstruktor lama `AsetService` tetap dipertahankan supaya
   tes minggu 12-13 tidak rusak.
2. **`PeminjamanDAO` belum punya `semua()` dan `simpanPeminjam()`.** Tanpa itu jadwal tidak bisa diisi
   ulang dan foreign key peminjam gagal. Solusinya: dua metode ditambahkan hanya di kelas
   `JdbcPeminjamanDAO`, bukan di antarmuka yang disediakan dosen.
3. **Profil JDBC vs tes lama.** Jika repository memori langsung diganti, tes tanpa database gagal.
   Solusinya: dua implementasi dipilih dengan `@Profile`, sehingga `docker compose up` memakai JDBC dan
   tes lama tetap memakai memori.
4. **Jadwal berada di memori.** Setelah restart, bentrok bisa terlewat. Solusinya:
   `@PostConstruct PeminjamanService.muatJadwal()` mengisi ulang jadwal dari repository.
5. **Keterlambatan tidak selalu bulat.** Aturan hanya menerima jumlah hari. Solusinya:
   `HariTerlambat.dari` membulatkan ke atas sehingga 1 menit = 1 hari dan 25 jam = 2 hari.

## 6. Refleksi
Kalau mengulang, saya akan menulis tes integrasi HTTP lebih awal, sebelum menghubungkan repository JDBC,
supaya perbedaan perilaku antara profil memori dan profil `jdbc` lebih cepat terlihat. Pemeriksaan Docker
ternyata cepat dilakukan: `db` memakai `localhost:5432` untuk tes di host, sedangkan container `api`
memakai hostname `db` lewat variabel di Compose — ini yang perlu saya perhatikan sejak awal.

## Status FR-1 s.d. FR-7

| FR | Status | Bukti singkat |
|---|---|---|
| FR-1 | Terpenuhi | `POST/GET/GET {kode}/DELETE/PATCH /api/aset`, tersimpan via `JdbcAsetRepository`. |
| FR-2 | Terpenuhi | `POST /api/peminjaman` menghasilkan status `DIAJUKAN`. |
| FR-3 | Terpenuhi | Bentrok & kuota di `JadwalPeminjaman`; batas durasi ruang di service. |
| FR-4 | Terpenuhi | `setujui` menolak alat lab risiko TINGGI bila kondisinya bukan BAIK. |
| FR-5 | Terpenuhi | `pinjam` dan `kembalikan` mencatat status, kondisi, dan status aset. |
| FR-6 | Terpenuhi | `AturanDenda` + `LayananDenda`, strategi dipilih via `denda.aturan`. |
| FR-7 | Terpenuhi | `/api/laporan/aset-per-jenis`, `/api/laporan/peminjaman-per-jenis`, `/api/laporan/peminjaman-per-periode`. |

Catatan jujur: bila `DB_URL` tidak diatur, 10 tes DAO otomatis ter-skipped dan API memakai profil default
(memori). Setelah Postgres dijalankan lewat Compose dan variabel lingkungan diisi, seluruh tes hijau dan
alur HTTP terbukti menulis ke database. Satu keterbatasan lingkungan: `bash scripts/uji.sh` gagal di WSL
karena `JAVA_HOME` tidak tersedia; pengujian memakai `.\scripts\uji.ps1` yang ekuivalen.
