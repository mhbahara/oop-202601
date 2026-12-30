package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Minggu 13: laporan memakai stream. */
@RestController
@RequestMapping("/api/laporan")
public class LaporanController {

    private final AsetRepository repository;

    public LaporanController(AsetRepository repository) {
        this.repository = repository;
    }

    /** Jumlah aset per jenis, mis. {"RUANG":2,"LAPTOP":1}. */
    @GetMapping("/aset-per-jenis")
    public Map<String, Long> asetPerJenis() {
        return hitungPer(repository.semua(), aset -> aset.getJenis().name());
    }

    /** Metode generik: menghitung jumlah data per kunci, untuk tipe apa pun. */
    private static <T, K> Map<K, Long> hitungPer(
            Collection<T> data, Function<? super T, K> kunci) {
        return data.stream()
                .collect(Collectors.groupingBy(kunci, Collectors.counting()));
    }
}