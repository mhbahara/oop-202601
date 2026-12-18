package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

/** Penyimpanan peminjaman saat profil jdbc tidak aktif (tes minggu 12-13). */
@Repository
@Profile("!jdbc")
public class InMemoryPeminjamanRepository implements PeminjamanRepository {

    private final Map<String, Peminjaman> data = new ConcurrentHashMap<>();

    @Override
    public void simpan(Peminjaman peminjaman) {
        data.put(peminjaman.getId(), peminjaman);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<Peminjaman> semua() {
        return data.values().stream()
                .sorted(Comparator.comparing(Peminjaman::getMulai).thenComparing(Peminjaman::getId))
                .toList();
    }

    @Override
    public void perbaruiStatus(Peminjaman peminjaman, StatusPeminjaman status) {
        // Objek di map adalah referensi yang sama, jadi ubahStatus() sudah cukup.
    }

    @Override
    public void perbaruiAset(Aset aset) {
        // Sama: aset di InMemoryAsetRepository adalah objek yang sama.
    }
}
