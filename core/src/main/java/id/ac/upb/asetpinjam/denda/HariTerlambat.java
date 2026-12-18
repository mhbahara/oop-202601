package id.ac.upb.asetpinjam.denda;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Mengubah selisih waktu keterlambatan menjadi hari bulat untuk {@code hitungDenda}.
 * Keputusan A-06 di docs/asumsi.md: pembulatan ke atas, minimal satu hari bila ada keterlambatan.
 */
public final class HariTerlambat {

    private static final long MILLISE_PER_HARI = 86_400_000L;

    private HariTerlambat() {
    }

    /** 0 bila belum terlambat; 1 untuk satu menit; 2 untuk 25 jam. */
    public static int dari(LocalDateTime selesai, LocalDateTime kembali) {
        if (selesai == null || kembali == null || !kembali.isAfter(selesai)) {
            return 0;
        }
        long millis = Duration.between(selesai, kembali).toMillis();
        return (int) Math.max(1, Math.ceilDiv(millis, MILLISE_PER_HARI));
    }
}
