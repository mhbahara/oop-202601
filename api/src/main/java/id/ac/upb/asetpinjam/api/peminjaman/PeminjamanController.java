package id.ac.upb.asetpinjam.api.peminjaman;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Kontrak HTTP peminjaman. Controller hanya meneruskan ke service: tidak ada SQL dan tidak ada
 * aturan bisnis di sini.
 *
 * POST   /api/peminjaman              ajukan (alias: /ajukan)      -> 201
 * POST   /api/peminjaman/{id}/setujui | tolak | batalkan | pinjam | terlambat | kembalikan -> 200
 * GET    /api/peminjaman/{id}         -> 200 atau 404
 * GET    /api/peminjaman              -> 200
 */
@RestController
@RequestMapping("/api/peminjaman")
public class PeminjamanController {

    private final PeminjamanService service;

    public PeminjamanController(PeminjamanService service) {
        this.service = service;
    }

    @PostMapping({"", "/ajukan"})
    public ResponseEntity<PeminjamanResponse> ajukan(@Valid @RequestBody PeminjamanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajukan(request));
    }

    @PostMapping("/{id}/setujui")
    public PeminjamanResponse setujui(@PathVariable String id) {
        return service.setujui(id);
    }

    @PostMapping("/{id}/tolak")
    public PeminjamanResponse tolak(@PathVariable String id) {
        return service.tolak(id);
    }

    @PostMapping("/{id}/batalkan")
    public PeminjamanResponse batalkan(@PathVariable String id) {
        return service.batalkan(id);
    }

    @PostMapping("/{id}/pinjam")
    public PeminjamanResponse pinjam(@PathVariable String id) {
        return service.pinjam(id);
    }

    @PostMapping("/{id}/terlambat")
    public PeminjamanResponse terlambat(@PathVariable String id) {
        return service.terlambat(id);
    }

    @PostMapping("/{id}/kembalikan")
    public PeminjamanResponse kembalikan(@PathVariable String id,
            @RequestBody(required = false) KembalikanRequest request) {
        return service.kembalikan(id, request == null ? new KembalikanRequest(null, null) : request);
    }

    @GetMapping("/{id}")
    public PeminjamanResponse cari(@PathVariable String id) {
        return service.cariById(id);
    }

    @GetMapping
    public List<PeminjamanResponse> semua() {
        return service.semua();
    }
}
