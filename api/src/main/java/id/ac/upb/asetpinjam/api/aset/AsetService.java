package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Minggu 12: logika aplikasi di antara controller dan repository.
 * Gunakan AsetFactory dari modul core untuk membuat objek aset (jangan membuat sendiri per jenis di sini).
 */
@Service
public class AsetService {

    private final AsetRepository repository;
    private final AsetPenulis penulis;

    /** Konstruktor lama tetap ada untuk tes yang memakai satu repository. */
    public AsetService(AsetRepository repository) {
        this(repository, aset -> { });
    }

    @Autowired
    public AsetService(AsetRepository repository, AsetPenulis penulis) {
        this.repository = repository;
        this.penulis = penulis;
    }

    /**
     * TODO minggu 12: buat aset dari permintaan lalu simpan.
     * Minggu 13: kode yang sudah ada melempar AsetSudahAdaException.
     */
    public AsetResponse buat(AsetRequest permintaan) {
        Aset aset = dariPermintaan(permintaan);
        if (repository.cariByKode(aset.getKode()).isPresent()) {
            throw new AsetSudahAdaException(aset.getKode());
        }
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** TODO minggu 12: tidak ketemu melempar AsetTidakDitemukanException. */
    public AsetResponse cari(String kode) {
        Aset aset = repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
        return AsetResponse.dari(aset);
    }

    /** TODO minggu 12. */
    public List<AsetResponse> semua() {
        return repository.semua().stream().map(AsetResponse::dari).toList();
    }

    /** FR-1: mengubah nama, status, dan kondisi tanpa mengubah kode atau jenis. */
    public AsetResponse ubah(String kode, AsetUbahRequest permintaan) {
        Aset aset = repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
        aset.setNama(permintaan.nama());
        if (permintaan.status() != null) {
            aset.setStatus(permintaan.status());
        }
        if (permintaan.kondisi() != null) {
            aset.setKondisi(permintaan.kondisi());
        }
        penulis.perbarui(aset);
        return AsetResponse.dari(aset);
    }

    /** TODO minggu 12: tidak ketemu melempar AsetTidakDitemukanException. */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    private Aset dariPermintaan(AsetRequest p) {
        String[] atribut = switch (p.jenis()) {
            case RUANG -> new String[] { p.kapasitas() == null ? "" : p.kapasitas().toString() };
            case LAPTOP -> new String[] { p.spesifikasi(), p.nomorInventaris() };
            case ALAT_LAB -> new String[] { p.laboratorium(), p.tingkatRisiko() };
        };
        return AsetFactory.buat(p.jenis(), p.kode(), p.nama(), atribut);
    }
}
