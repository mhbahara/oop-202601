# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

| No. | Pertanyaan | Entri |
|---|---|---|
| 1 | Batas waktu bentrok | A-01 |
| 2 | Denda 1 menit atau 25 jam | A-06 |
| 3 | Aset sama dua kali sehari | A-07 |
| 4 | Kondisi lebih buruk tanpa saksi | A-08 |
| 5 | Aset rusak sebelum serah terima | A-09 |
| 6 | Pembatalan mendadak dan DIAJUKAN -> DIBATALKAN | A-10 |
| 7 | Status akhir dan kuota | A-03, A-04 |

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: tidak bentrok. Rentang diperlakukan setengah terbuka, `[mulai, selesai)`.
- Alasan: aset bisa langsung dipakai lagi tepat saat peminjaman sebelumnya selesai, jadi tidak ada waktu menganggur yang tidak perlu. Ini juga tidak menolak pengajuan bersebelahan yang sebenarnya sah.
- Dampak ke kode: `JadwalPeminjaman.bentrok` memakai `mulai < selesaiLain && mulaiLain < selesai`, sehingga batas yang hanya bersentuhan tidak dihitung bentrok.
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulaiTidakBentrok`.

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

## A-02: rumus denda progresif
- Pertanyaan: bagaimana denda naik setelah beberapa hari terlambat?
- Keputusan: pakai denda flat, lalu tambah tarif harian untuk setiap hari setelah hari ke-7.
- Alasan: tetap sederhana, tidak pernah lebih murah dari flat, dan makin berat untuk keterlambatan lama.
- Dampak ke kode: `DendaProgresif.hitung`.
- Tes yang membuktikan: `Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal`.

## A-03: DIAJUKAN dan kuota laptop
- Pertanyaan: apakah peminjaman berstatus DIAJUKAN dihitung dalam kuota laptop?
- Keputusan: tidak. Kuota hanya menghitung status DISETUJUI dan DIPINJAM.
- Alasan: kuota membatasi laptop yang benar-benar sudah dipegang peminjam. Pengajuan yang belum disetujui belum tentu diberikan, jadi tidak adil jika langsung memakan kuota. Pengajuan tetap menempati jadwal agar aset tidak diajukan dua kali.
- Dampak ke kode: `JadwalPeminjaman.laptopAktifPeminjam`.
- Tes yang membuktikan: `KeputusanJadwalTest.diajukanTidakDihitungDalamKuotaLaptop` dan `KeputusanJadwalTest.diajukanMasihMenempatiJadwal`.

## A-04: status akhir dan jadwal
- Pertanyaan: apakah DITOLAK atau DIBATALKAN masih menempati jadwal?
- Keputusan: tidak. Saya juga tidak menghitung DIKEMBALIKAN sebagai penempati jadwal.
- Alasan: ketiganya sudah berakhir, sehingga aset tidak lagi dipakai dan slot waktunya boleh dipakai pengajuan baru.
- Dampak ke kode: `JadwalPeminjaman.bentrok` melewati peminjaman yang tidak lagi menempati jadwal.
- Tes yang membuktikan: `KeputusanJadwalTest.ditolakDanDibatalkanTidakMenempatiJadwal` dan `KeputusanJadwalTest.dikembalikanTidakMenempatiJadwal`.


## A-05: pemetaan hierarki aset ke satu tabel
- Pertanyaan: bagaimana Ruang, Laptop, dan Alat Lab disimpan ke database?
- Keputusan: satu tabel `aset` dengan kolom umum plus kolom khusus jenis yang boleh NULL.
- Alasan: mengikuti skema yang disediakan, query tetap sederhana, dan pembuatan objek tetap lewat `AsetFactory`.
- Dampak ke kode: `JdbcAsetDAO` mengisi `kapasitas` untuk Ruang, `spesifikasi` dan `nomor_inventaris` untuk Laptop, serta `laboratorium` dan `tingkat_risiko` untuk Alat Lab, lalu mengosongkan kolom jenis lain.
- Tes yang membuktikan: `Minggu11DaoTest.simpanLaluCariRuang` dan `Minggu11DaoTest.simpanLaluCariLaptop`.

## A-06: pembulatan hari keterlambatan
- Pertanyaan: bagaimana denda dihitung bila terlambat 1 menit atau 25 jam?
- Keputusan: selisih waktu dibulatkan ke atas menjadi hari bulat, minimal 1 hari bila ada keterlambatan. Jadi 1 menit = 1 hari, 25 jam = 2 hari, tepat waktu = 0.
- Alasan: sistem hanya mengenal `hitungDenda(hari)`, jadi keterlambatan sekecil apa pun tidak boleh gratis; pembulatan ke atas juga adil untuk keterlambatan lebih dari satu hari.
- Dampak ke kode: `HariTerlambat.dari` dipakai `PeminjamanService.kembalikan` sebelum memanggil `LayananDenda.hitung`.
- Tes yang membuktikan: `KeputusanIntegrasiTest.hariTerlambatDibulatkanKeAtas` dan `Minggu14IntegrasiApiTest.pengembalianTerlambatDuaPuluhLimaJamMenghasilkanDendaDuaHari`.

## A-07: dua pengajuan aset yang sama dalam sehari
- Pertanyaan: bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- Keputusan: boleh, selama rentang waktunya tidak tumpang tindih. Batas yang bersentuhan tidak bentrok (A-01).
- Alasan: yang dibatasi aturan adalah pemakaian bersamaan, bukan jumlah pengajuan per hari; memblokir jadwal bersambung akan membuang slot yang sah.
- Dampak ke kode: `JadwalPeminjaman.ajukan` hanya menolak bentrok dan kuota; `PeminjamanService.ajukan` tidak menambah larangan per hari.
- Tes yang membuktikan: `KeputusanIntegrasiTest.asetSamaBolehDuaKaliSehariAsalWaktunyaTidakBentrok`.

## A-08: kondisi lebih buruk tanpa saksi
- Pertanyaan: siapa menanggung biaya bila kondisi aset saat kembali lebih buruk dan tidak ada saksi?
- Keputusan: kondisi dicatat apa adanya oleh petugas, tetapi tidak ada denda kerusakan tambahan. Denda tetap dihitung hanya dari keterlambatan.
- Alasan: sistem belum menyimpan bukti atau tarif kerusakan, jadi memungut biaya tambahan tanpa saksi tidak dapat dipertanggungjawabkan.
- Dampak ke kode: `PeminjamanService.kembalikan` hanya memanggil `LayananDenda.hitung`; `Kondisi` tidak masuk ke rumus denda.
- Tes yang membuktikan: `KeputusanIntegrasiTest.kondisiAsetTidakMenambahDendaKeterlambatan`.

## A-09: aset rusak sebelum serah terima
- Pertanyaan: apa yang terjadi pada pengajuan yang sudah disetujui bila aset dinyatakan rusak sebelum serah terima?
- Keputusan: pengajuan dibatalkan (`DISETUJUI -> DIBATALKAN`) dan aset tidak boleh dipinjamkan sampai kondisinya diperbaiki.
- Alasan: aturan pasti sudah melarang aset RUSAK_BERAT dipinjam, jadi serah terima harus ditolak; status akhir juga membebaskan slot jadwal.
- Dampak ke kode: `PeminjamanService.pinjam` menolak bila `!aset.bisaDipinjam()`; endpoint `/batalkan` memakai perpindahan DISETUJUI -> DIBATALKAN.
- Tes yang membuktikan: `KeputusanIntegrasiTest.pengajuanDisetujuiLaluAsetRusakDibatalkan`.

## A-10: pembatalan mendadak
- Pertanyaan: apakah pembatalan mendadak dikenai sanksi dan bolehkah DIAJUKAN langsung DIBATALKAN?
- Keputusan: tidak ada sanksi denda untuk pembatalan, tetapi DIAJUKAN harus disetujui dulu sebelum dibatalkan karena peta status dosen tidak mengizinkan perpindahan langsung.
- Alasan: denda hanya untuk keterlambatan pengembalian, sedangkan batasan status sudah diuji di minggu 9 dan tidak boleh dilanggar di API.
- Dampak ke kode: `Peminjaman.ubahStatus` melempar `StatusTidakSahException` untuk DIAJUKAN -> DIBATALKAN; `PeminjamanService.batalkan` memanggil metode itu apa adanya.
- Tes yang membuktikan: `KeputusanIntegrasiTest.diajukanTidakBisaLangsungDibatalkanDanTanpaSanksi`.

## Asumsi integrasi lain

- **Profil Spring:** `jdbc` mengaktifkan `JdbcAsetRepository` (`@Primary`) dan `JdbcPeminjamanRepository`; profil default memakai repository memori agar tes minggu 12-13 tetap hijau. `InMemoryAsetRepository` tidak diubah.
- **SQL tambahan:** `JdbcPeminjamanDAO.semua()` dan `simpanPeminjam()` ditambahkan di kelas implementasi (bukan antarmuka `PeminjamanDAO` yang disediakan dosen).
- **Penulisan aset:** `AsetPenulis` dipisah dari `AsetRepository` agar kontrak dosen utuh; JDBC memanggil `AsetDAO.perbarui`, profil memori cukup memutasi objek yang sama.
- **Jadwal:** `JadwalPeminjaman` tetap di memori service, diisi ulang dari `PeminjamanRepository.semua()` saat start.
- **Persetujuan jenis (FR-4):** alat lab risiko TINGGI hanya disetujui bila kondisinya BAIK; ruang dibatasi `Varian.aktif().batasDurasiJam`; laptop dibatasi kuota oleh `JadwalPeminjaman`.
- **Strategi denda (FR-6):** `denda.aturan=progresif` di `application.properties`; nilai `flat` memilih `DendaFlat`.
- **Laporan (FR-7):** per jenis dan per tanggal mulai, difilter opsional dengan `dari`/`sampai` berformat ISO.
