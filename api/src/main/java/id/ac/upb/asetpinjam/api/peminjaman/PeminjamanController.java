package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Kondisi;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/peminjaman")
public class PeminjamanController {

    public record Pengajuan(
            @NotBlank String peminjamId, @NotBlank String asetKode,
            @NotNull LocalDateTime mulai, @NotNull LocalDateTime selesai) {
    }

    public record Pengembalian(Kondisi kondisi) {
    }

    private final PeminjamanService service;

    public PeminjamanController(PeminjamanService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PeminjamanResponse ajukan(@Valid @RequestBody Pengajuan p) {
        return service.ajukan(p.peminjamId(), p.asetKode(), p.mulai(), p.selesai());
    }

    @GetMapping("/{id}")
    public PeminjamanResponse cari(@PathVariable("id") String id) {
        return service.cari(id);
    }

    @PostMapping("/{id}/setujui")
    public PeminjamanResponse setujui(@PathVariable("id") String id) {
        return service.setujui(id);
    }

    @PostMapping("/{id}/pinjam")
    public PeminjamanResponse pinjam(@PathVariable("id") String id) {
        return service.pinjam(id);
    }

    @PostMapping("/{id}/kembalikan")
    public PeminjamanResponse kembalikan(
            @PathVariable("id") String id, @RequestBody(required = false) Pengembalian p) {
        return service.kembalikan(id, p == null ? null : p.kondisi());
    }
}
