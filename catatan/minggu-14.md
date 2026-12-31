# Catatan Minggu 14: Integrasi Individu

## Yang saya kerjakan
Saya menyambungkan API aset ke PostgreSQL dengan membuat JdbcAsetRepository yang memakai JdbcAsetDAO dari modul core. Saya juga membuat Dockerfile dan memperbarui docker-compose.yml supaya database dan API berjalan bersama. Saya mencoba menambah aset lewat Swagger UI.

## Keputusan desain
InMemoryAsetRepository tidak saya hapus karena masih dipakai tes Minggu 12-13. Repositori dipilih lewat pengaturan aset.penyimpanan: di Docker memakai jdbc, sedangkan saat tes memakai memori. API baru dijalankan setelah database siap (healthcheck).

## Kendala
Docker Desktop belum berjalan, lalu Dockerfile tidak ditemukan sehingga saya membuatnya lewat terminal. Unduhan image Maven juga gagal karena masalah DNS, dan berhasil setelah DNS diganti ke 8.8.8.8.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: JdbcAsetRepository, perubahan InMemoryAsetRepository, Dockerfile, docker-compose.yml, langkah mengatasi error, dan draf catatan ini
- Prompt utama: menempelkan tugas Minggu 14 dan pesan error dari terminal
- Yang saya ubah atau tolak dari saran AI, dan alasannya: tidak ada, kode saya pakai apa adanya
- Satu hal yang saya pahami lebih baik sekarang: di dalam Docker Compose, API menghubungi database memakai nama layanan db, bukan localhost