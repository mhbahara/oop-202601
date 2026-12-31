package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import java.util.List;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "aset.penyimpanan", havingValue = "jdbc")
public class JdbcPeminjamanRepository implements PeminjamanRepository {

    private final JdbcPeminjamanDAO dao =
            new JdbcPeminjamanDAO(Koneksi::baru, new JdbcAsetDAO(Koneksi::baru));

    @Override
    public void simpan(Peminjaman p) {
        dao.simpan(p);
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
    public void perbaruiStatus(Peminjaman p) {
        dao.perbaruiStatus(p.getId(), p.getStatus());
    }

    @Override
    public Optional<Peminjam> cariPeminjam(String id) {
        return dao.cariPeminjam(id);
    }
}
