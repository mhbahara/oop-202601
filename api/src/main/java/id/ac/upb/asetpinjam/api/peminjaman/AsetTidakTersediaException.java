package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.exception.AsetPinjamException;

/** Aset sedang dipinjam atau rusak berat, dipetakan ke HTTP 409. */
public class AsetTidakTersediaException extends AsetPinjamException {

    public AsetTidakTersediaException(String kode) {
        super("Aset " + kode + " sedang tidak tersedia untuk dipinjam");
    }
}
