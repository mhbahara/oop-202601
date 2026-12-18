package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

/**
 * Minggu 14: jembatan lapisan API ke AsetDAO (core). SQL tetap di DAO, bukan di sini.
 *
 * <p>Profil {@code jdbc} dipakai docker-compose; profil default memakai repository memori
 * supaya tes minggu 12-13 tetap hijau tanpa database.
 */
@Repository
@Profile("jdbc")
@Primary
public class JdbcAsetRepository implements AsetRepository, AsetPenulis {

    private final AsetDAO dao;

    @Autowired
    public JdbcAsetRepository() {
        this(new JdbcAsetDAO(Koneksi::baru));
    }

    /** Konstruktor untuk tes: DAO bisa diganti tanpa menyentuh database. */
    public JdbcAsetRepository(AsetDAO dao) {
        this.dao = dao;
    }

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

    @Override
    public void perbarui(Aset aset) {
        dao.perbarui(aset);
    }
}
