# Laporan Minggu 14: Integrasi Individu

## 1. Tujuan dan ruang lingkup
Minggu ini seluruh lapisan disambungkan: controller, service, repository, DAO, dan PostgreSQL, lalu sistem dijalankan dari nol dengan satu
perintah `docker compose up`. Yang sudah selesai: repository aset berbasis JDBC (menggantikan penyimpanan di memori saat profil `jdbc` aktif),
`Dockerfile`, `.dockerignore`, dan `docker-compose.yml` dengan dua layanan (`db` dan `api`). Yang belum selesai dicatat jujur di bagian 5.

## 2. Desain
- **Alur lapisan**: `AsetController` -> `AsetService` -> `AsetRepository` -> `JdbcAsetDAO` -> PostgreSQL. Tidak ada SQL di controller maupun service;
  seluruh SQL tetap berada di DAO modul `core`.
- **`JdbcAsetRepository`** (modul `api`) membungkus `JdbcAsetDAO`. Kelas ini hanya aktif pada profil Spring `jdbc` dan diutamakan (`@Primary`),
  sedangkan pada profil bawaan tetap `InMemoryAsetRepository`, sehingga tes minggu 12 dan 13 tidak berubah.
- **Docker**: `Dockerfile` bertahap (tahap build dengan Maven JDK 21, tahap jalan dengan JRE 21). `docker-compose.yml` memuat layanan `db`
  (PostgreSQL 16, skema dan data awal dimuat dari `sql/`, dilengkapi `healthcheck`) dan layanan `api` yang menunggu `db` sehat
  (`depends_on: condition: service_healthy`). Host database dari dalam container adalah `db`, bukan `localhost`.
- **Konfigurasi dan rahasia**: `DB_USER` dan `DB_PASSWORD` dibaca dari berkas `.env` yang tidak masuk Git. `.dockerignore` mengecualikan `.env`,
  `target/`, `.git/`, dan `*.md` dari image.
- **Penanganan kegagalan penyimpanan**: `DataAksesException` dipetakan menjadi 500 dengan pesan umum, supaya detail SQL tidak sampai ke pemanggil.

## 3. Hasil (bukti)
- Sistem berjalan dari nol: `docker compose down -v` lalu `docker compose up --build` menjalankan `db` dan `api`; log memperlihatkan
  `Started AsetPinjamApplication`. 

![minggu-14-1-compose-up](../catatan/assets/minggu-14-1-compose-up.png)

- `docker compose ps` menampilkan `db` berstatus `healthy` dan `api` berstatus `Up`. 

![minggu-14-2-compose-ps](../catatan/assets/minggu-14-2-compose-ps.png)

- Swagger UI menampilkan seluruh endpoint aset dan laporan. 

![minggu-14-3-swagger](../catatan/assets/minggu-14-3-swagger.png)

- `POST /api/aset` mengembalikan 201 dan isi aset. 

![minggu-14-4-post-201](../catatan/assets/minggu-14-4-post-201.png)

- Kode yang sama dikirim lagi menghasilkan 409 berbentuk `KesalahanApi`. 

![minggu-14-5-post-409](../catatan/assets/minggu-14-5-post-409.png)

- Kapasitas negatif menghasilkan 400 dengan pesan "Kapasitas harus lebih dari 0". 

![minggu-14-6-post-400](../catatan/assets/minggu-14-6-post-400.png)

- `GET /api/aset/R-2` mengembalikan 200. 

![minggu-14-7-get-r2](../catatan/assets/minggu-14-7-get-r2.png)

- Setelah `docker compose restart api`, `SELECT kode, nama, jenis FROM aset;` di PostgreSQL masih menampilkan R-1 dan R-2, jadi data tersimpan di
  database, tidak hilang seperti pada penyimpanan di memori. 

![minggu-14-8-restart-psql](../catatan/assets/minggu-14-8-restart-psql.png)

- `.\scripts\uji.ps1 -Minggu 14` berakhir `BUILD SUCCESS`; modul `api` menjalankan 13 tes (6 minggu 12 dan 7 minggu 13) tanpa kegagalan.
  

![minggu-14-9-uji](../catatan/assets/minggu-14-9-uji.png)


## 4. Keputusan dan asumsi
Dicatat di `docs/asumsi.md`: pemilihan repository lewat profil Spring (A-21), konfigurasi lewat variabel lingkungan dan host `db` (A-22), urutan
start dengan `healthcheck` (A-23), pemetaan kegagalan database menjadi 500 umum (A-24), dan pemuatan skema hanya pada volume baru (A-25).

## 5. Kendala dan solusi
1. **`mvn -pl api spring-boot:run` gagal mencari `asetpinjam-core`.** Modul `api` bergantung pada `core`, tetapi `-pl api` hanya membangun `api`, sehingga
   Maven mencari `core` di internet. Solusi: pasang `core` ke repositori lokal dengan `mvn -pl core install -DskipTests`. Setelah itu muncul galat lanjutan
   karena POM induk belum terpasang, dan diselesaikan dengan `mvn -N install`.
2. **Aplikasi gagal start: "Port 8080 was already in use".** Ada instance API sebelumnya yang belum dihentikan. Solusi: hentikan proses tersebut
   (`Ctrl+C` pada terminalnya) atau jalankan di port lain dengan `--server.port`.
3. **`password authentication failed for user "asetpinjam"`.** Sandi yang saya kirim ke Java tidak sama dengan sandi di database (sempat tertulis `.env`
   sebagai bagian sandi, dan sandi database terkunci saat volume pertama dibuat). Solusi: membaca variabel dari berkas `.env`, dan menyamakan sandi
   database dengan `ALTER USER` atau membuat ulang volume dengan `docker compose down -v`.
4. **Tes tidak mau jalan dari tombol di editor.** Test Runner tidak mewarisi variabel lingkungan dari terminal. Solusi: menjalankan tes lewat terminal
   (`.\scripts\uji.ps1`) yang juga dipakai CI.

### Status kebutuhan fungsional (jujur)
- **FR-1 (kelola aset)**: sebagian. Tambah, lihat, cari, dan hapus sudah ada, ubah aset belum.
- **FR-2 sampai FR-6 (peminjaman: ajukan, setujui, pinjam, kembalikan, denda)**: logika domain sudah ada di modul `core` (jadwal, bentrok, kuota, status, denda),
  tetapi **endpoint peminjaman di modul `api` belum dibuat**. (Perbarui bagian ini bila sudah dikerjakan.)
- **FR-7 (laporan)**: laporan jumlah aset per jenis sudah ada, laporan per periode belum.
- **Aturan ambigu**: baru satu yang dijawab beserta tes buatan sendiri (batas waktu bentrok). Sisanya belum. (Perbarui bila sudah dikerjakan.)

## 6. Refleksi
Sepertinya banyak hal yang perlu saya pelajari lagi tentang hal ini, saya rasa dengan pemahaman 1x ini saya belum tentu akan sepenuhnya paham dengan apa yang saya sudah kerjakan sejauh ini. 