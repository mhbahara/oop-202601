package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import java.util.List;
import java.util.Optional;

public interface PeminjamanRepository {

    void simpan(Peminjaman peminjaman);

    Optional<Peminjaman> cariById(String id);

    List<Peminjaman> semua();

    void perbaruiStatus(Peminjaman peminjaman);

    Optional<Peminjam> cariPeminjam(String id);
}
