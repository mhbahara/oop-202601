package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.exception.AsetPinjamException;

/** Batas durasi ruang sesuai varian NIM dilanggar, dipetakan ke HTTP 400. */
public class DurasiMelebihiBatasException extends AsetPinjamException {

    public DurasiMelebihiBatasException(int batasJam) {
        super("Durasi peminjaman ruang maksimal " + batasJam + " jam");
    }
}
