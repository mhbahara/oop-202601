package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.StatusAset;
import jakarta.validation.constraints.NotBlank;

/** Badan PATCH /api/aset/{kode}. Field kosong berarti "tidak diubah". */
public record AsetUbahRequest(
        @NotBlank(message = "nama wajib diisi") String nama,
        StatusAset status,
        Kondisi kondisi) {
}
