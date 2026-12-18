# Sequence Diagram: Alur Peminjaman Lengkap (Minggu 14)

Diagram ini mengikuti kode akhir: request HTTP masuk ke controller, diteruskan ke service, lalu ke
repository/DAO. SQL hanya ada di DAO; controller dan service tidak berisi SQL. Nama metode di bawah
benar-benar ada di `PeminjamanController`, `PeminjamanService`, `PeminjamanRepository`, `JadwalPeminjaman`,
`LayananDenda`, dan `HariTerlambat`.

```mermaid
sequenceDiagram
    autonumber
    actor U as Peminjam / petugas
    participant C as PeminjamanController
    participant S as PeminjamanService
    participant J as JadwalPeminjaman
    participant R as PeminjamanRepository
    participant A as AsetRepository
    participant D as LayananDenda
    participant H as HariTerlambat

    rect rgb(238, 245, 255)
    Note over U,R: 1. Ajukan — POST /api/peminjaman
    U->>C: JSON PeminjamanRequest
    C->>S: ajukan(request)
    S->>A: cariByKode(asetKode)
    A-->>S: Aset (atau 404)
    S->>S: cek bisaDipinjam dan batas durasi ruang
    S->>S: new Peminjaman(status DIAJUKAN)
    S->>J: ajukan(peminjaman)
    J->>J: bentrok() + kuota laptop
    alt bentrok atau kuota habis
        J--xS: PeminjamanBentrokException / KuotaHabisException
        S--xC: 409 (KesalahanApi)
    else jadwal aman
        J->>J: tambah(peminjaman)
        S->>R: simpan(peminjaman)
        Note right of R: jdbc: simpanPeminjam + INSERT peminjaman
        R-->>S: tersimpan
        S-->>C: PeminjamanResponse (DIAJUKAN)
        C-->>U: 201 Created
    end
    end

    rect rgb(240, 255, 240)
    Note over U,R: 2. Setujui — POST /api/peminjaman/{id}/setujui
    U->>C: id peminjaman
    C->>S: setujui(id)
    S->>R: cariById(id)
    R-->>S: Peminjaman (atau 404)
    S->>S: cek kondisi alat lab risiko TINGGI
    S->>S: ubahStatus(DIAJUKAN -> DISETUJUI)
    S->>R: perbaruiStatus(peminjaman, DISETUJUI)
    S-->>C: PeminjamanResponse (DISETUJUI)
    C-->>U: 200 OK
    end

    rect rgb(255, 250, 235)
    Note over U,R: 3. Serah terima — POST /api/peminjaman/{id}/pinjam
    U->>C: id peminjaman
    C->>S: pinjam(id)
    S->>R: cariById(id)
    S->>S: cek aset.bisaDipinjam()
    alt aset rusak berat
        S--xC: 409 AsetTidakTersediaException
    else aset layak
        S->>S: aset.setStatus(DIPINJAM)
        S->>R: perbaruiAset(aset)
        S->>S: ubahStatus(DISETUJUI -> DIPINJAM)
        S->>R: perbaruiStatus(peminjaman, DIPINJAM)
        S-->>C: PeminjamanResponse (DIPINJAM)
        C-->>U: 200 OK
    end
    end

    rect rgb(255, 240, 240)
    Note over U,R: 4. Kembalikan — POST /api/peminjaman/{id}/kembalikan
    U->>C: KembalikanRequest (opsional kondisi & waktuKembali)
    C->>S: kembalikan(id, request)
    S->>R: cariById(id)
    S->>H: dari(selesai, waktuKembali)
    H-->>S: hari terlambat (pembulatan ke atas, A-06)
    alt terlambat saat status DIPINJAM
        S->>R: perbaruiStatus(peminjaman, TERLAMBAT)
    end
    S->>S: ubahStatus(-> DIKEMBALIKAN)
    S->>R: perbaruiStatus(peminjaman, DIKEMBALIKAN)
    S->>D: hitung(aset, hariTerlambat)
    D-->>S: denda (Strategi AturanDenda)
    S->>S: set kondisi & status aset
    S->>R: perbaruiAset(aset)
    S-->>C: PeminjamanResponse (status, hariTerlambat, denda, kondisi)
    C-->>U: 200 OK
    end
```

## Skenario utama

| Skenario | Yang terjadi |
|---|---|
| Ajukan sukses | Jadwal tidak bentrok, kuota cukup, data tersimpan, respons `201` dengan status `DIAJUKAN`. |
| Ajukan bentrok / kuota habis | `JadwalPeminjaman.ajukan` melempar exception; `GlobalExceptionHandler` mengembalikan `409`. |
| Aset tidak ada / tidak layak | Service melempar `AsetTidakDitemukanException` (`404`) atau `AsetTidakTersediaException` (`409`). |
| Durasi ruang berlebih | `DurasiMelebihiBatasException` dipetakan menjadi `400`. |
| Perpindahan status tidak sah | `Peminjaman.ubahStatus` melempar `StatusTidakSahException`, dibalas `409`. |
| Persetujuan alat lab risiko TINGGI | Hanya boleh bila kondisi `BAIK`; selain itu `409` (FR-4). |
| Kembalikan terlambat | `HariTerlambat.dari` membulatkan ke atas, lalu `LayananDenda.hitung` memakai strategi dari `DendaConfig`. |

Catatan: diagram lama hanya menampilkan `JadwalPeminjaman` di minggu 9. Versi ini menggantikannya dengan
alur HTTP lengkap sesuai kode minggu 14, termasuk lapisan repository/DAO dan pengembalian denda.
