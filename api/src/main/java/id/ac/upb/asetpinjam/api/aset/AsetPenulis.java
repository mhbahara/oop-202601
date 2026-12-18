package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.Aset;

/**
 * Kontrak kecil untuk memperbarui aset. Dipisah dari {@link AsetRepository} yang disediakan
 * dosen agar kontrak lama tidak diubah (FR-1: ubah aset; FR-5: status saat serah terima).
 */
public interface AsetPenulis {

    void perbarui(Aset aset);
}
