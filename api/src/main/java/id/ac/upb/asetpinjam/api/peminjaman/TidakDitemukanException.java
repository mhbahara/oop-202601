package id.ac.upb.asetpinjam.api.peminjaman;

public class TidakDitemukanException extends RuntimeException {

    public TidakDitemukanException(String pesan) {
        super(pesan);
    }
}
