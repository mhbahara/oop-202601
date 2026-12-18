package id.ac.upb.asetpinjam.api.peminjaman;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/** Badan POST /api/peminjaman. Nama field mengikuti contoh di panduan minggu 14. */
public record PeminjamanRequest(
        @NotBlank(message = "peminjamId wajib diisi") @JsonAlias({"peminjam", "idPeminjam"}) String peminjamId,
        @JsonAlias({"namaPeminjam"}) String peminjamNama,
        @NotBlank(message = "asetKode wajib diisi") @JsonAlias({"kodeAset", "aset"}) String asetKode,
        @NotNull(message = "mulai wajib diisi") LocalDateTime mulai,
        @NotNull(message = "selesai wajib diisi") LocalDateTime selesai) {

    public String namaPeminjam() {
        return peminjamNama == null || peminjamNama.isBlank() ? "Peminjam " + peminjamId : peminjamNama;
    }
}
