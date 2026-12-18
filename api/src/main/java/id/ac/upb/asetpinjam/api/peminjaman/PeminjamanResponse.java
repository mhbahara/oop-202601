package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;

/** Bentuk JSON peminjaman, termasuk hasil denda saat dikembalikan. */
public record PeminjamanResponse(
        String id,
        String peminjamId,
        String peminjamNama,
        String asetKode,
        LocalDateTime mulai,
        LocalDateTime selesai,
        StatusPeminjaman status,
        int hariTerlambat,
        long denda,
        Kondisi kondisi) {

    public static PeminjamanResponse dari(Peminjaman p) {
        return dari(p, 0, 0L);
    }

    public static PeminjamanResponse dari(Peminjaman p, int hariTerlambat, long denda) {
        return new PeminjamanResponse(
                p.getId(),
                p.getPeminjam().id(),
                p.getPeminjam().nama(),
                p.getAset().getKode(),
                p.getMulai(),
                p.getSelesai(),
                p.getStatus(),
                hariTerlambat,
                denda,
                p.getAset().getKondisi());
    }
}
