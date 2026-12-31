package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "aset.penyimpanan", havingValue = "memori", matchIfMissing = true)
public class InMemoryPeminjamanRepository implements PeminjamanRepository {

    private final Map<String, Peminjaman> data = new ConcurrentHashMap<>();

    @Override
    public void simpan(Peminjaman p) {
        data.put(p.getId(), p);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<Peminjaman> semua() {
        return List.copyOf(data.values());
    }

    @Override
    public void perbaruiStatus(Peminjaman p) {
        data.put(p.getId(), p);
    }

    /** Sama dengan data awal di sql/seed.sql. */
    @Override
    public Optional<Peminjam> cariPeminjam(String id) {
        return "P-01".equals(id) ? Optional.of(new Peminjam("P-01", "Peminjam Contoh")) : Optional.empty();
    }
}
