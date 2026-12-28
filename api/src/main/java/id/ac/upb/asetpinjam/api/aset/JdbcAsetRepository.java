package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

/**
 * Minggu 14: repository yang menyimpan aset ke PostgreSQL lewat JdbcAsetDAO (modul core).
 *
 * <p>Hanya aktif pada profil "jdbc" (SPRING_PROFILES_ACTIVE=jdbc). Pada profil bawaan, yang aktif tetap
 * InMemoryAsetRepository, sehingga tes minggu 12 dan 13 tidak berubah. Dengan profil jdbc, kelas ini diutamakan
 * (@Primary) di atas InMemoryAsetRepository, jadi Spring tidak bingung memilih dua bean AsetRepository.
 *
 * <p>Tidak ada SQL di sini: seluruh SQL tetap berada di JdbcAsetDAO. Koneksi dibaca dari variabel lingkungan
 * DB_URL, DB_USER, DB_PASSWORD oleh Koneksi.baru.
 */
@Repository
@Profile("jdbc")
@Primary
public class JdbcAsetRepository implements AsetRepository {

    private final AsetDAO dao = new JdbcAsetDAO(Koneksi::baru);

    @Override
    public void simpan(Aset aset) {
        dao.simpan(aset);
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        return dao.cariByKode(kode);
    }

    @Override
    public List<Aset> semua() {
        return dao.semua();
    }

    @Override
    public boolean hapus(String kode) {
        return dao.hapus(kode);
    }
}