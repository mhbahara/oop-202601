package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanRepository;
import id.ac.upb.asetpinjam.model.Peminjaman;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/** FR-7: agregasi laporan peminjaman per jenis dan per periode. */
@Service
public class PeminjamanLaporanService {

    private final PeminjamanRepository repository;

    public PeminjamanLaporanService(PeminjamanRepository repository) {
        this.repository = repository;
    }

    public Map<String, Long> perJenis() {
        return repository.semua().stream()
                .collect(Collectors.groupingBy(
                        p -> p.getAset().getJenis().name(), Collectors.counting()));
    }

    public Map<String, Long> perPeriode(LocalDateTime dari, LocalDateTime sampai) {
        return repository.semua().stream()
                .filter(p -> dari == null || !p.getMulai().isBefore(dari))
                .filter(p -> sampai == null || !p.getMulai().isAfter(sampai))
                .collect(Collectors.groupingBy(
                        p -> p.getMulai().toLocalDate().toString(),
                        java.util.TreeMap::new,
                        Collectors.counting()));
    }
}
