package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tidakDitemukan(AsetTidakDitemukanException e) {
        return balas(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<KesalahanApi> masukanSalah(IllegalArgumentException e) {
        return balas(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    private ResponseEntity<KesalahanApi> balas(HttpStatus status, String pesan) {
        return ResponseEntity.status(status)
                .body(new KesalahanApi(status.value(), pesan, Map.of()));
    }
}