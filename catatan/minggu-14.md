# Catatan Minggu 14: Integrasi Individu

## Yang saya kerjakan
Saya menyambungkan lapisan API ke PostgreSQL dengan menulis `JdbcAsetRepository` (modul `api`) yang memakai `JdbcAsetDAO` dari modul `core`, aktif pada profil
Spring `jdbc`. Saya menulis `Dockerfile`, `.dockerignore`, dan memperluas `docker-compose.yml` sehingga `docker compose up --build` menjalankan database dan API
sekaligus. Saya membuktikan data tersimpan di PostgreSQL dengan me-restart API lalu memeriksa tabel `aset`, dan tes sampai minggu 14 tetap hijau.
Endpoint peminjaman, endpoint ubah aset, dan laporan per periode belum saya kerjakan. (Perbarui bagian ini bila sudah.)

## Keputusan desain
- Repository dipilih lewat profil Spring: `InMemoryAsetRepository` pada profil bawaan (dipakai tes), `JdbcAsetRepository` pada profil `jdbc` (dipakai Docker). Dengan begitu
  tes lama tidak perlu database dan tidak berubah (A-21).
- Konfigurasi dan sandi dibaca dari variabel lingkungan (`.env`), tidak ditulis di `docker-compose.yml` atau `Dockerfile`. Di dalam jaringan Docker host database adalah `db` (A-22).
- Service `api` menunggu `db` sehat lewat `healthcheck` dan `depends_on`, supaya API tidak mencoba terhubung sebelum PostgreSQL siap (A-23).
- Kegagalan database dipetakan menjadi 500 dengan pesan umum, agar detail SQL tidak bocor ke pemanggil (A-24).
- Skema dan data awal hanya dimuat saat volume database baru dibuat, jadi untuk mengulang dari nol saya memakai `docker compose down -v` (A-25).

## Kendala
- `mvn -pl api spring-boot:run` gagal karena modul `core` tidak ditemukan. Saya memasangnya dengan `mvn -pl core install -DskipTests`, lalu memasang POM induk dengan `mvn -N install`.
- Aplikasi tidak mau start karena port 8080 masih dipakai instance sebelumnya. Saya menghentikan prosesnya.
- Koneksi database ditolak karena sandi yang saya kirim ke Java berbeda dari sandi di database. Saya memuat variabel dari berkas `.env` dan menyamakan sandi database.
- Saya sudah mencoba db ever untuk melihat table database yang ada, beberapa kali gagal karna masalah db_url-Nya saya kemudian ganti ke `jdbc:postgresql://localhost:5433/asetpinjam`

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: `JdbcAsetRepository`, `Dockerfile`, `docker-compose.yml`, dan pemecahan masalah Maven, Docker, serta sandi
- Prompt utama:
1. pada minggu 14 saya di suruh apa dan langkah langkah ngerjainnya apa saja?
2. bagian db pasword ama user isi?
3. Setelah semua selesai apa langkah selanjutnya yang saya harus kerjakan
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Tidak ada
- Satu hal yang saya pahami lebih baik sekarang: Saya jadi paham bahwa AsetService hanya mengenal interface AsetRepository, jadi saya bisa mengganti penyimpanan dari memori ke PostgreSQL cukup dengan mengubah profil Spring, tanpa mengubah service atau controller. Itu juga yang membuat tes lama tetap berjalan tanpa database.