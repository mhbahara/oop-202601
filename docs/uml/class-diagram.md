# Class Diagram Aset-Pinjam

Sumber Mermaid di bawah dirender otomatis oleh GitHub. Isinya mengikuti kode di
`core/src/main/java/id/ac/upb/asetpinjam/` (bukan rancangan ideal).

- `model` = `id.ac.upb.asetpinjam.model`
- `kontrak` = `id.ac.upb.asetpinjam.kontrak`
- `denda` = `id.ac.upb.asetpinjam.denda`
- `katalog` = `id.ac.upb.asetpinjam.katalog`
- `jadwal` = `id.ac.upb.asetpinjam.jadwal`
- `config` = `id.ac.upb.asetpinjam.config`
- `factory` = `id.ac.upb.asetpinjam.factory`
- `dao` = `id.ac.upb.asetpinjam.dao`
- `exception` = `id.ac.upb.asetpinjam.exception`
- `api` = `id.ac.upb.asetpinjam.api` dan subpaketnya (`aset`, `peminjaman`, `laporan`, `config`, `error`)

```mermaid
classDiagram
    namespace model {
        class Aset {
            <<abstract>>
            -kode: String
            -nama: String
            -status: StatusAset
            -kondisi: Kondisi
            +Aset(kode: String, nama: String)
            +getKode() String
            +getNama() String
            +getStatus() StatusAset
            +getKondisi() Kondisi
            +setNama(nama: String) void
            +setStatus(status: StatusAset) void
            +setKondisi(kondisi: Kondisi) void
            +bisaDipinjam() boolean
            +getJenis() JenisAset
            +hitungDenda(hariTerlambat: int) long*
        }

        class Ruang {
            -kapasitas: int
            +Ruang(kode: String, nama: String, kapasitas: int)
            +getKapasitas() int
            +getJenis() JenisAset
            +hitungDenda(hariTerlambat: int) long
        }

        class Laptop {
            -spesifikasi: String
            -nomorInventaris: String
            +Laptop(kode: String, nama: String, spesifikasi: String, nomorInventaris: String)
            +getSpesifikasi() String
            +getNomorInventaris() String
            +getJenis() JenisAset
            +hitungDenda(hariTerlambat: int) long
        }

        class AlatLab {
            -laboratorium: String
            -tingkatRisiko: TingkatRisiko
            +AlatLab(kode: String, nama: String, laboratorium: String, tingkatRisiko: TingkatRisiko)
            +getLaboratorium() String
            +getTingkatRisiko() TingkatRisiko
            +getJenis() JenisAset
            +hitungDenda(hariTerlambat: int) long
        }

        class Peminjam {
            <<record>>
            +id: String
            +nama: String
        }

        class Peminjaman {
            -id: String
            -peminjam: Peminjam
            -aset: Aset
            -mulai: LocalDateTime
            -selesai: LocalDateTime
            -status: StatusPeminjaman
            +Peminjaman(id: String, peminjam: Peminjam, aset: Aset, mulai: LocalDateTime, selesai: LocalDateTime)
            +getId() String
            +getPeminjam() Peminjam
            +getAset() Aset
            +getMulai() LocalDateTime
            +getSelesai() LocalDateTime
            +getStatus() StatusPeminjaman
            +setStatusDariPenyimpanan(status: StatusPeminjaman) void
            +ubahStatus(baru: StatusPeminjaman) void
        }

        class JenisAset {
            <<enumeration>>
            RUANG
            LAPTOP
            ALAT_LAB
        }

        class StatusAset {
            <<enumeration>>
            TERSEDIA
            DIPINJAM
            RUSAK
        }

        class Kondisi {
            <<enumeration>>
            BAIK
            RUSAK_RINGAN
            RUSAK_BERAT
        }

        class TingkatRisiko {
            <<enumeration>>
            RENDAH
            SEDANG
            TINGGI
        }

        class StatusPeminjaman {
            <<enumeration>>
            DIAJUKAN
            DISETUJUI
            DITOLAK
            DIBATALKAN
            DIPINJAM
            TERLAMBAT
            DIKEMBALIKAN
        }
    }

    namespace kontrak {
        class DapatDipinjam {
            <<interface>>
            +bisaDipinjam() boolean*
        }

        class AturanDenda {
            <<interface>>
            +hitung(aset: Aset, hariTerlambat: int) long*
        }
    }

    namespace denda {
        class DendaFlat {
            +hitung(aset: Aset, hariTerlambat: int) long
        }

        class DendaProgresif {
            -BATAS_HARI_NORMAL: int = 7$
            +hitung(aset: Aset, hariTerlambat: int) long
        }

        class LayananDenda {
            -aturan: AturanDenda
            +LayananDenda(aturan: AturanDenda)
            +hitung(aset: Aset, hariTerlambat: int) long
        }

        class HariTerlambat {
            -MILLISE_PER_HARI: long$
            -HariTerlambat()
            +dari(selesai: LocalDateTime, kembali: LocalDateTime) int$
        }
    }

    namespace katalog {
        class KatalogAset {
            -daftar: List~Aset~
            +tambah(aset: Aset) void
            +semua() List~Aset~
            +cari(kata: String) List~Aset~
            +cari(kata: String, jenis: JenisAset) List~Aset~
        }
    }

    namespace jadwal {
        class JadwalPeminjaman {
            -daftar: List~Peminjaman~
            -kuotaLaptop: int
            +JadwalPeminjaman(kuotaLaptop: int)
            #kuotaLaptop() int
            #daftarMutable() List~Peminjaman~
            +tambah(p: Peminjaman) void
            +bentrok(baru: Peminjaman) boolean
            +semuaUrutMulai() List~Peminjaman~
            +perAset() Map~String,List~Peminjaman~~
            +hapus(id: String) boolean
            +ajukan(baru: Peminjaman) void
        }
    }

    namespace config {
        class Varian {
            -DENDA_PER_HARI: int[]$
            -BATAS_DURASI_JAM: int[]$
            -KUOTA_LAPTOP: int[]$
            -aktif: Varian$
            +nim: String
            +nama: String
            +dendaPerHari: int
            +batasDurasiJam: int
            +kuotaLaptop: int
            -Varian(nim: String, nama: String)
            +dariNim(nim: String, nama: String) Varian$
            +aktif() Varian$
        }
    }

    namespace factory {
        class AsetFactory {
            -AsetFactory()
            +buat(jenis: JenisAset, kode: String, nama: String, atribut: String...) Aset$
        }
    }

    namespace dao {
        class AsetDAO {
            <<interface>>
            +simpan(aset: Aset) void*
            +cariByKode(kode: String) Optional~Aset~*
            +semua() List~Aset~*
            +perbarui(aset: Aset) void*
            +hapus(kode: String) boolean*
        }

        class PeminjamanDAO {
            <<interface>>
            +simpan(peminjaman: Peminjaman) void*
            +cariById(id: String) Optional~Peminjaman~*
            +perbaruiStatus(id: String, status: StatusPeminjaman) boolean*
        }

        class JdbcAsetDAO {
            -sumberKoneksi: Supplier~Connection~
            +JdbcAsetDAO(sumberKoneksi: Supplier~Connection~)
            +simpan(aset: Aset) void
            +cariByKode(kode: String) Optional~Aset~
            +semua() List~Aset~
            +perbarui(aset: Aset) void
            +hapus(kode: String) boolean
        }

        class JdbcPeminjamanDAO {
            -sumberKoneksi: Supplier~Connection~
            -asetDao: AsetDAO
            +JdbcPeminjamanDAO(sumberKoneksi: Supplier~Connection~, asetDao: AsetDAO)
            +simpan(peminjaman: Peminjaman) void
            +cariById(id: String) Optional~Peminjaman~
            +perbaruiStatus(id: String, status: StatusPeminjaman) boolean
            +semua() List~Peminjaman~
            +simpanPeminjam(peminjam: Peminjam) void
        }
    }

    namespace exception {
        class AsetPinjamException {
            +AsetPinjamException(pesan: String)
            +AsetPinjamException(pesan: String, sebab: Throwable)
        }

        class PeminjamanBentrokException {
            +PeminjamanBentrokException()
        }

        class KuotaHabisException {
            +KuotaHabisException()
        }

        class StatusTidakSahException {
            +StatusTidakSahException()
        }

        class DataAksesException {
            +DataAksesException(pesan: String, sebab: Throwable)
        }
    }

    namespace api {
        class AsetRepository {
            <<interface>>
            +simpan(aset: Aset) void*
            +cariByKode(kode: String) Optional~Aset~*
            +semua() List~Aset~*
            +hapus(kode: String) boolean*
        }

        class InMemoryAsetRepository {
            +simpan(aset: Aset) void
            +cariByKode(kode: String) Optional~Aset~
            +semua() List~Aset~
            +hapus(kode: String) boolean
        }

        class AsetPenulis {
            <<interface>>
            +perbarui(aset: Aset) void*
        }

        class InMemoryAsetPenulis {
            +perbarui(aset: Aset) void
        }

        class JdbcAsetRepository {
            +JdbcAsetRepository()
            +JdbcAsetRepository(dao: AsetDAO)
            +simpan(aset: Aset) void
            +cariByKode(kode: String) Optional~Aset~
            +semua() List~Aset~
            +hapus(kode: String) boolean
            +perbarui(aset: Aset) void
        }

        class AsetUbahRequest {
            <<record>>
            +nama: String
            +status: StatusAset
            +kondisi: Kondisi
        }

        class AsetController {
            +buat(permintaan: AsetRequest) ResponseEntity~AsetResponse~
            +semua() List~AsetResponse~
            +cari(kode: String) AsetResponse
            +ubah(kode: String, permintaan: AsetUbahRequest) AsetResponse
            +hapus(kode: String) ResponseEntity~Void~
        }

        class AsetService {
            -repository: AsetRepository
            -penulis: AsetPenulis
            +buat(permintaan: AsetRequest) AsetResponse
            +ubah(kode: String, permintaan: AsetUbahRequest) AsetResponse
            +cari(kode: String) AsetResponse
            +semua() List~AsetResponse~
            +hapus(kode: String) void
        }

        class PeminjamanRepository {
            <<interface>>
            +simpan(peminjaman: Peminjaman) void*
            +cariById(id: String) Optional~Peminjaman~*
            +semua() List~Peminjaman~*
            +perbaruiStatus(peminjaman: Peminjaman, status: StatusPeminjaman) void*
            +perbaruiAset(aset: Aset) void*
        }

        class InMemoryPeminjamanRepository {
            +simpan(peminjaman: Peminjaman) void
            +cariById(id: String) Optional~Peminjaman~
            +semua() List~Peminjaman~
            +perbaruiStatus(peminjaman: Peminjaman, status: StatusPeminjaman) void
            +perbaruiAset(aset: Aset) void
        }

        class JdbcPeminjamanRepository {
            -dao: JdbcPeminjamanDAO
            -asetDao: AsetDAO
            +JdbcPeminjamanRepository()
            +simpan(peminjaman: Peminjaman) void
            +cariById(id: String) Optional~Peminjaman~
            +semua() List~Peminjaman~
            +perbaruiStatus(peminjaman: Peminjaman, status: StatusPeminjaman) void
            +perbaruiAset(aset: Aset) void
        }

        class PeminjamanRequest {
            <<record>>
            +peminjamId: String
            +peminjamNama: String
            +asetKode: String
            +mulai: LocalDateTime
            +selesai: LocalDateTime
        }

        class KembalikanRequest {
            <<record>>
            +kondisi: Kondisi
            +waktuKembali: LocalDateTime
        }

        class PeminjamanResponse {
            <<record>>
            +id: String
            +asetKode: String
            +status: StatusPeminjaman
            +hariTerlambat: int
            +denda: long
            +kondisi: Kondisi
            +dari(p: Peminjaman) PeminjamanResponse$
        }

        class PeminjamanService {
            -asetRepository: AsetRepository
            -repository: PeminjamanRepository
            -layananDenda: LayananDenda
            -jadwal: JadwalPeminjaman
            +muatJadwal() void
            +ajukan(request: PeminjamanRequest) PeminjamanResponse
            +setujui(id: String) PeminjamanResponse
            +tolak(id: String) PeminjamanResponse
            +batalkan(id: String) PeminjamanResponse
            +pinjam(id: String) PeminjamanResponse
            +kembalikan(id: String, request: KembalikanRequest) PeminjamanResponse
            +semua() List~PeminjamanResponse~
        }

        class PeminjamanController {
            +ajukan(request: PeminjamanRequest) ResponseEntity~PeminjamanResponse~
            +setujui(id: String) PeminjamanResponse
            +tolak(id: String) PeminjamanResponse
            +batalkan(id: String) PeminjamanResponse
            +pinjam(id: String) PeminjamanResponse
            +kembalikan(id: String, request: KembalikanRequest) PeminjamanResponse
            +cari(id: String) PeminjamanResponse
            +semua() List~PeminjamanResponse~
        }

        class PeminjamanLaporanService {
            +perJenis() Map
            +perPeriode(dari: LocalDateTime, sampai: LocalDateTime) Map
        }

        class PeminjamanLaporanController {
            +perJenis() Map
            +perPeriode(dari: LocalDateTime, sampai: LocalDateTime) Map
        }

        class DendaConfig {
            +aturanDenda(pilihan: String) AturanDenda
            +layananDenda(aturan: AturanDenda) LayananDenda
        }

        class GlobalExceptionHandler {
            +konflik(ex: AsetPinjamException) ResponseEntity~KesalahanApi~
            +durasi(ex: DurasiMelebihiBatasException) ResponseEntity~KesalahanApi~
            +gagalAksesData(ex: DataAksesException) ResponseEntity~KesalahanApi~
        }

        class KesalahanApi {
            <<record>>
            +status: int
            +pesan: String
            +kesalahan: Map
        }
    }

    %% --- generalisasi dan realisasi ---
    Aset <|-- Ruang
    Aset <|-- Laptop
    Aset <|-- AlatLab
    DapatDipinjam <|.. Aset
    AturanDenda <|.. DendaFlat
    AturanDenda <|.. DendaProgresif
    AsetDAO <|.. JdbcAsetDAO
    PeminjamanDAO <|.. JdbcPeminjamanDAO
    AsetPinjamException <|-- PeminjamanBentrokException
    AsetPinjamException <|-- KuotaHabisException
    AsetPinjamException <|-- StatusTidakSahException
    AsetPinjamException <|-- DataAksesException
    AsetRepository <|.. InMemoryAsetRepository
    AsetRepository <|.. JdbcAsetRepository
    AsetPenulis <|.. InMemoryAsetPenulis
    AsetPenulis <|.. JdbcAsetRepository
    PeminjamanRepository <|.. InMemoryPeminjamanRepository
    PeminjamanRepository <|.. JdbcPeminjamanRepository

    %% --- alur controller -> service -> repository/DAO ---
    AsetController --> AsetService
    AsetService --> AsetRepository
    AsetService --> AsetPenulis
    PeminjamanController --> PeminjamanService
    PeminjamanService --> AsetRepository
    PeminjamanService --> PeminjamanRepository
    PeminjamanService --> LayananDenda
    PeminjamanService --> JadwalPeminjaman
    PeminjamanService ..> HariTerlambat
    PeminjamanLaporanController --> PeminjamanLaporanService
    PeminjamanLaporanService --> PeminjamanRepository
    DendaConfig ..> AturanDenda
    DendaConfig ..> LayananDenda
    JdbcAsetRepository ..> AsetDAO
    JdbcPeminjamanRepository ..> JdbcPeminjamanDAO
    JdbcPeminjamanRepository ..> AsetDAO
    GlobalExceptionHandler ..> KesalahanApi

    %% --- agregasi: objek dibuat di luar, lalu dikumpulkan ---
    KatalogAset "1" o-- "0..*" Aset : daftar
    JadwalPeminjaman "1" o-- "0..*" Peminjaman : daftar

    %% --- asosiasi dengan multiplicity ---
    Peminjaman "0..*" --> "1" Peminjam : peminjam
    Peminjaman "0..*" --> "1" Aset : aset

    %% --- ketergantungan ---
    Peminjaman ..> StatusPeminjaman
    Aset ..> StatusAset
    Aset ..> Kondisi
    AlatLab ..> TingkatRisiko
    KatalogAset ..> JenisAset
    AsetFactory ..> Aset
    AsetFactory ..> JenisAset
    Ruang ..> Varian
    Laptop ..> Varian
    AlatLab ..> Varian
    DendaFlat ..> Aset
    DendaProgresif ..> Aset
    JdbcPeminjamanDAO ..> AsetDAO
```

## Keterangan relasi

| Relasi | Arti di kode |
|---|---|
| `Aset <|-- Ruang/Laptop/AlatLab` | Warisan; tiap subclass mengisi `getJenis()` dan `hitungDenda()`. |
| `Aset <|.. DapatDipinjam` | `Aset` mengimplementasikan `bisaDipinjam()`. |
| `AturanDenda <|.. DendaFlat/DendaProgresif` | Dua strategi denda yang bisa saling menggantikan. |
| `KatalogAset o-- Aset` | Agregasi: `KatalogAset.tambah()` menerima objek aset yang sudah dibuat di luar. |
| `JadwalPeminjaman o-- Peminjaman` | Agregasi: `Peminjaman` dibuat pemanggil, lalu disimpan lewat `tambah()`. |
| `Peminjaman --> Peminjam/Aset` | Satu peminjaman menunjuk tepat satu peminjam dan satu aset. |
| `JdbcPeminjamanDAO ..> AsetDAO` | DAO JDBC memakai kontrak `AsetDAO` lewat konstruktor (inversi dependensi). |
| `AsetRepository <|.. JdbcAsetRepository` | Implementasi JDBC menggantikan repository memori saat profil `jdbc` aktif. |
| `AsetPenulis <|.. JdbcAsetRepository` | Kontrak tulis dipisah agar `AsetRepository` yang disediakan dosen tidak diubah. |
| `PeminjamanRepository <|.. InMemory/JdbcPeminjamanRepository` | Dua implementasi dipilih oleh profil Spring. |
| `Controller --> Service --> Repository/DAO` | Controller hanya meneruskan request; SQL tidak pernah ada di controller. |
| `PeminjamanService --> LayananDenda/JadwalPeminjaman` | Service mengorkestrasi denda dan aturan jadwal milik core. |
| `DendaConfig ..> AturanDenda` | `denda.aturan` memilih strategi tanpa mengubah service (FR-6). |

Tidak ada relasi composition di kode saat ini: `Peminjaman` tidak membuat sendiri `Peminjam`/`Aset`, dan
`JadwalPeminjaman` tidak membuat sendiri `Peminjaman`. Karena itu semuanya digambar sebagai agregasi.

Diagram ini sekarang mencakup paket `api` hasil integrasi minggu 14: `JdbcAsetRepository`, `AsetPenulis`,
`PeminjamanController`/`PeminjamanService`/`PeminjamanRepository`, laporan, dan konfigurasi denda.
