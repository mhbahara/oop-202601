package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.api.peminjaman.TidakDitemukanException;
import id.ac.upb.asetpinjam.exception.AsetPinjamException;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> validasi(MethodArgumentNotValidException e) {
        Map<String, String> field = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> field.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return balas(HttpStatus.BAD_REQUEST, "Validasi gagal", field);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<KesalahanApi> tidakTerbaca(HttpMessageNotReadableException e) {
        return balas(HttpStatus.BAD_REQUEST, "Isi permintaan tidak valid", Map.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<KesalahanApi> domain(IllegalArgumentException e) {
        return balas(HttpStatus.BAD_REQUEST, e.getMessage(), Map.of());
    }

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tidakDitemukan(AsetTidakDitemukanException e) {
        return balas(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> sudahAda(AsetSudahAdaException e) {
        return balas(HttpStatus.CONFLICT, e.getMessage(), Map.of());
    }

    @ExceptionHandler(TidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> peminjamanTidakDitemukan(TidakDitemukanException e) {
        return balas(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
    }

    /** Bentrok, kuota habis, status tidak sah. */
    @ExceptionHandler(AsetPinjamException.class)
    public ResponseEntity<KesalahanApi> aturanPeminjaman(AsetPinjamException e) {
        return balas(HttpStatus.CONFLICT, e.getMessage(), Map.of());
    }

    @ExceptionHandler(DataAksesException.class)
    public ResponseEntity<KesalahanApi> database(DataAksesException e) {
        return balas(HttpStatus.INTERNAL_SERVER_ERROR, "Gagal mengakses database", Map.of());
    }

    private ResponseEntity<KesalahanApi> balas(
            HttpStatus status, String pesan, Map<String, String> kesalahan) {
        return ResponseEntity.status(status)
                .body(new KesalahanApi(status.value(), pesan, kesalahan));
    }
}
