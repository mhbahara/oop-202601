package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

/** Minggu 14: penyimpanan aset di PostgreSQL lewat DAO dari modul core. */
@Repository
@ConditionalOnProperty(name = "aset.penyimpanan", havingValue = "jdbc")
public class JdbcAsetRepository implements AsetRepository {

    private final AsetDAO dao = new JdbcAsetDAO(Koneksi::baru);

    @Override
    public void simpan(Aset aset) {
        dao.simpan(aset);
    }

    @Override
    public void perbarui(Aset aset) {
        dao.perbarui(aset);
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
