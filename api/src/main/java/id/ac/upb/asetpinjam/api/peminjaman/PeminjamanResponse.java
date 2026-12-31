package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjaman;
import java.time.LocalDateTime;

public record PeminjamanResponse(
        String id, String peminjamId, String asetKode,
        LocalDateTime mulai, LocalDateTime selesai, String status, long denda) {

    static PeminjamanResponse dari(Peminjaman p, long denda) {
        return new PeminjamanResponse(p.getId(), p.getPeminjam().id(), p.getAset().getKode(),
                p.getMulai(), p.getSelesai(), p.getStatus().name(), denda);
    }
}
