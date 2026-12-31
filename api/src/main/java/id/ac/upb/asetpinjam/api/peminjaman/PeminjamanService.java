package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.AsetPinjamException;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Metode yang mengubah data dibuat synchronized agar dua permintaan tidak lolos bersamaan. */
@Service
public class PeminjamanService {

    private final PeminjamanRepository peminjaman;
    private final AsetRepository aset;
    private final LayananDenda denda = new LayananDenda(new DendaFlat());

    public PeminjamanService(PeminjamanRepository peminjaman, AsetRepository aset) {
        this.peminjaman = peminjaman;
        this.aset = aset;
    }

    public synchronized PeminjamanResponse ajukan(
            String peminjamId, String asetKode, LocalDateTime mulai, LocalDateTime selesai) {
        Peminjam orang = peminjaman.cariPeminjam(peminjamId)
                .orElseThrow(() -> new TidakDitemukanException("Peminjam " + peminjamId + " tidak ditemukan"));
        Aset barang = cariAset(asetKode);
        pastikanBisaDipinjam(barang);
        Peminjaman baru = new Peminjaman(UUID.randomUUID().toString(), orang, barang, mulai, selesai);

        int batasJam = Varian.aktif().batasDurasiJam;
        if (barang instanceof Ruang && Duration.between(mulai, selesai).compareTo(Duration.ofHours(batasJam)) > 0) {
            throw new IllegalArgumentException("Durasi peminjaman ruang maksimal " + batasJam + " jam");
        }

        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        peminjaman.semua().forEach(jadwal::tambah);
        jadwal.ajukan(baru);

        peminjaman.simpan(baru);
        return PeminjamanResponse.dari(baru, 0);
    }

    public PeminjamanResponse cari(String id) {
        return PeminjamanResponse.dari(ambil(id), 0);
    }

    public synchronized PeminjamanResponse setujui(String id) {
        Peminjaman p = ambil(id);
        pastikanBisaDipinjam(cariAset(p.getAset().getKode()));
        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        pastikanKuota(p);
        peminjaman.perbaruiStatus(p);
        return PeminjamanResponse.dari(p, 0);
    }

    public synchronized PeminjamanResponse pinjam(String id) {
        Peminjaman p = ambil(id);
        Aset barang = cariAset(p.getAset().getKode());
        pastikanBisaDipinjam(barang);
        p.ubahStatus(StatusPeminjaman.DIPINJAM);
        barang.setStatus(StatusAset.DIPINJAM);
        aset.perbarui(barang);
        peminjaman.perbaruiStatus(p);
        return PeminjamanResponse.dari(p, 0);
    }

    public synchronized PeminjamanResponse kembalikan(String id, Kondisi kondisi) {
        Peminjaman p = ambil(id);
        Aset barang = cariAset(p.getAset().getKode());
        p.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);
        if (kondisi != null) {
            barang.setKondisi(kondisi);
        }
        barang.setStatus(barang.getKondisi() == Kondisi.RUSAK_BERAT ? StatusAset.RUSAK : StatusAset.TERSEDIA);
        long rupiah = denda.hitung(barang, hariTerlambat(p.getSelesai(), LocalDateTime.now()));
        aset.perbarui(barang);
        peminjaman.perbaruiStatus(p);
        return PeminjamanResponse.dari(p, rupiah);
    }

    /** Setiap periode 24 jam yang sudah dimulai dihitung satu hari. */
    static int hariTerlambat(LocalDateTime batas, LocalDateTime kembali) {
        if (!kembali.isAfter(batas)) {
            return 0;
        }
        long detik = Duration.between(batas, kembali).toSeconds();
        return (int) ((detik + 86_399) / 86_400);
    }

    private void pastikanKuota(Peminjaman p) {
        if (!(p.getAset() instanceof Laptop)) {
            return;
        }
        String orang = p.getPeminjam().id();
        long aktifLain = peminjaman.semua().stream()
                .filter(x -> !x.getId().equals(p.getId()))
                .filter(x -> x.getAset() instanceof Laptop && x.getPeminjam().id().equals(orang))
                .filter(x -> x.getStatus() == StatusPeminjaman.DISETUJUI
                        || x.getStatus() == StatusPeminjaman.DIPINJAM)
                .count();
        int kuota = Varian.aktif().kuotaLaptop;
        if (aktifLain >= kuota) {
            throw new KuotaHabisException(orang, kuota);
        }
    }

    private static void pastikanBisaDipinjam(Aset barang) {
        if (!barang.bisaDipinjam()) {
            throw new AsetPinjamException("Aset " + barang.getKode() + " sedang tidak bisa dipinjam");
        }
    }

    private Peminjaman ambil(String id) {
        return peminjaman.cariById(id)
                .orElseThrow(() -> new TidakDitemukanException("Peminjaman " + id + " tidak ditemukan"));
    }

    private Aset cariAset(String kode) {
        return aset.cariByKode(kode).orElseThrow(() -> new AsetTidakDitemukanException(kode));
    }
}
