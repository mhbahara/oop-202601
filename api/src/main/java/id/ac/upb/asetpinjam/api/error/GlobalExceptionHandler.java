package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.api.peminjaman.AsetTidakTersediaException;
import id.ac.upb.asetpinjam.api.peminjaman.DurasiMelebihiBatasException;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanTidakDitemukanException;
import id.ac.upb.asetpinjam.exception.AsetPinjamException;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tidakDitemukan(AsetTidakDitemukanException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new KesalahanApi(404, ex.getMessage(), Map.of()));
    }

    @ExceptionHandler(PeminjamanTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> peminjamanTidakDitemukan(PeminjamanTidakDitemukanException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new KesalahanApi(404, ex.getMessage(), Map.of()));
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> sudahAda(AsetSudahAdaException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new KesalahanApi(409, ex.getMessage(), Map.of()));
    }

    @ExceptionHandler({AsetTidakTersediaException.class, StatusTidakSahException.class})
    public ResponseEntity<KesalahanApi> konflik(AsetPinjamException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new KesalahanApi(409, ex.getMessage(), Map.of()));
    }

    @ExceptionHandler(DurasiMelebihiBatasException.class)
    public ResponseEntity<KesalahanApi> durasi(DurasiMelebihiBatasException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new KesalahanApi(400, ex.getMessage(), Map.of()));
    }

    @ExceptionHandler(DataAksesException.class)
    public ResponseEntity<KesalahanApi> gagalAksesData(DataAksesException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new KesalahanApi(503, ex.getMessage(), Map.of()));
    }

    @ExceptionHandler(AsetPinjamException.class)
    public ResponseEntity<KesalahanApi> aturanBisnis(AsetPinjamException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new KesalahanApi(409, ex.getMessage(), Map.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> validasiGagal(MethodArgumentNotValidException ex) {
        Map<String, String> kesalahan = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            kesalahan.put(fe.getField(), fe.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new KesalahanApi(400, "Data tidak valid", kesalahan));
    }

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<KesalahanApi> argumenTidakValid(Exception ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new KesalahanApi(400, ex.getMessage(), Map.of()));
    }
}
