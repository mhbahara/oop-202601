package id.ac.upb.asetpinjam.api.peminjaman;

import com.fasterxml.jackson.annotation.JsonAlias;
import id.ac.upb.asetpinjam.model.Kondisi;
import java.time.LocalDateTime;

/** Badan POST /api/peminjaman/{id}/kembalikan. Kosong berarti "pakai nilai bawaan". */
public record KembalikanRequest(
        @JsonAlias({"kondisiAset"}) Kondisi kondisi,
        @JsonAlias({"waktu", "dikembalikanPada"}) LocalDateTime waktuKembali) {
}
