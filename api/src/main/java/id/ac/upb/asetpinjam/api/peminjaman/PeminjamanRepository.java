package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.List;
import java.util.Optional;

/** Penyimpanan peminjaman untuk lapisan API. Tidak ada logika bisnis di sini. */
public interface PeminjamanRepository {

    void simpan(Peminjaman peminjaman);

    Optional<Peminjaman> cariById(String id);

    List<Peminjaman> semua();

    /** Menulis status baru ke penyimpanan. Objek domain sudah diubah oleh service. */
    void perbaruiStatus(Peminjaman peminjaman, StatusPeminjaman status);

    /** Menulis status/kondisi aset setelah serah terima atau pengembalian. */
    void perbaruiAset(Aset aset);
}
