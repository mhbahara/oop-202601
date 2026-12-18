package id.ac.upb.asetpinjam.api.laporan;

import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** FR-7: endpoint laporan; semua agregasi ada di service. */
@RestController
@RequestMapping("/api/laporan")
public class PeminjamanLaporanController {

    private final PeminjamanLaporanService service;

    public PeminjamanLaporanController(PeminjamanLaporanService service) {
        this.service = service;
    }

    /** Jumlah peminjaman per jenis aset. */
    @GetMapping("/peminjaman-per-jenis")
    public Map<String, Long> perJenis() {
        return service.perJenis();
    }

    /** Jumlah peminjaman per tanggal mulai, opsional dibatasi dari-sampai. */
    @GetMapping("/peminjaman-per-periode")
    public Map<String, Long> perPeriode(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dari,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime sampai) {
        return service.perPeriode(dari, sampai);
    }
}
