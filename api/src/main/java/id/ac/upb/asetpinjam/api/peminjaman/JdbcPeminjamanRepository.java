package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

/** Minggu 14: repository JDBC yang memakai DAO dari modul core. */
@Repository
@Profile("jdbc")
public class JdbcPeminjamanRepository implements PeminjamanRepository {

    private final JdbcPeminjamanDAO dao;
    private final AsetDAO asetDao;

    @Autowired
    public JdbcPeminjamanRepository() {
        this(new JdbcPeminjamanDAO(Koneksi::baru, new JdbcAsetDAO(Koneksi::baru)),
                new JdbcAsetDAO(Koneksi::baru));
    }

    /** Konstruktor untuk tes dengan DAO buatan. */
    public JdbcPeminjamanRepository(JdbcPeminjamanDAO dao, AsetDAO asetDao) {
        this.dao = dao;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        dao.simpanPeminjam(peminjaman.getPeminjam());
        dao.simpan(peminjaman);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return dao.cariById(id);
    }

    @Override
    public List<Peminjaman> semua() {
        return dao.semua();
    }

    @Override
    public void perbaruiStatus(Peminjaman peminjaman, StatusPeminjaman status) {
        dao.perbaruiStatus(peminjaman.getId(), status);
    }

    @Override
    public void perbaruiAset(Aset aset) {
        asetDao.perbarui(aset);
    }
}
