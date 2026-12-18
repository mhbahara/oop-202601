package id.ac.upb.asetpinjam.api;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** Integrasi HTTP controller - service - repository dengan profil memori (tanpa database). */
@Tag("week14")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class Minggu14IntegrasiApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String buatRuang(String kode) throws Exception {
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"RUANG\",\"kode\":\"" + kode + "\",\"nama\":\"Aula\",\"kapasitas\":80}"))
                .andExpect(status().isCreated());
        return kode;
    }

    private String ajukan(String asetKode, int dariJam, int sampaiJam) throws Exception {
        String json = """
                {"peminjamId":"P-01","peminjamNama":"Peminjam Contoh","asetKode":"%s",
                 "mulai":"2026-03-02T%02d:00:00","selesai":"2026-03-02T%02d:00:00"}
                """.formatted(asetKode, dariJam, sampaiJam);
        MvcResult hasil = mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DIAJUKAN"))
                .andReturn();
        return objectMapper.readTree(hasil.getResponse().getContentAsString()).get("id").asText();
    }

    @Test
    void alurLengkapAjukanSetujuiPinjamKembalikan() throws Exception {
        String kode = buatRuang("R-14A");
        String id = ajukan(kode, 9, 11);

        mvc.perform(post("/api/peminjaman/" + id + "/setujui"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DISETUJUI"));
        mvc.perform(post("/api/peminjaman/" + id + "/pinjam"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DIPINJAM"));
        mvc.perform(get("/api/aset/" + kode))
                .andExpect(jsonPath("$.status").value("DIPINJAM"));
        mvc.perform(post("/api/peminjaman/" + id + "/kembalikan").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kondisi\":\"BAIK\",\"waktuKembali\":\"2026-03-02T11:00:00\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIKEMBALIKAN"))
                .andExpect(jsonPath("$.hariTerlambat").value(0))
                .andExpect(jsonPath("$.denda").value(0));
        mvc.perform(get("/api/aset/" + kode))
                .andExpect(jsonPath("$.status").value("TERSEDIA"));
    }

    @Test
    void pengajuanBentrokDanDurasiLebihBatasDitolak() throws Exception {
        String kode = buatRuang("R-14B");
        ajukan(kode, 9, 11);
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"peminjamId":"P-02","asetKode":"%s",
                                 "mulai":"2026-03-02T10:00:00","selesai":"2026-03-02T12:00:00"}
                                """.formatted(kode)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"peminjamId":"P-02","asetKode":"%s",
                                 "mulai":"2026-03-02T09:00:00","selesai":"2026-03-02T23:00:00"}
                                """.formatted(kode)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pengembalianTerlambatDuaPuluhLimaJamMenghasilkanDendaDuaHari() throws Exception {
        String kode = buatRuang("R-14C");
        String id = ajukan(kode, 9, 11);
        mvc.perform(post("/api/peminjaman/" + id + "/setujui"));
        mvc.perform(post("/api/peminjaman/" + id + "/pinjam"));
        mvc.perform(post("/api/peminjaman/" + id + "/kembalikan").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"waktuKembali\":\"2026-03-03T12:00:00\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hariTerlambat").value(2))
                .andExpect(jsonPath("$.denda", greaterThan(0)));
    }

    @Test
    void perpindahanStatusTidakSahDanIdTidakAda() throws Exception {
        String kode = buatRuang("R-14D");
        String id = ajukan(kode, 9, 11);
        mvc.perform(post("/api/peminjaman/" + id + "/setujui"));
        mvc.perform(post("/api/peminjaman/" + id + "/setujui"))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/peminjaman/TIDAK-ADA"))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"peminjamId":"P-01","asetKode":"TIDAK-ADA",
                                 "mulai":"2026-03-02T09:00:00","selesai":"2026-03-02T11:00:00"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void ubahAsetMengubahNamaDanStatus() throws Exception {
        String kode = buatRuang("R-14E");
        mvc.perform(patch("/api/aset/" + kode).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nama\":\"Aula Besar\",\"status\":\"RUSAK\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nama").value("Aula Besar"))
                .andExpect(jsonPath("$.status").value("RUSAK"));
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"peminjamId":"P-01","asetKode":"%s",
                                 "mulai":"2026-03-02T09:00:00","selesai":"2026-03-02T11:00:00"}
                                """.formatted(kode)))
                .andExpect(status().isConflict());
    }

    @Test
    void laporanPerJenisDanPeriodeMenghitungData() throws Exception {
        String kode = buatRuang("R-14G");
        String id = ajukan(kode, 9, 11);
        mvc.perform(get("/api/laporan/peminjaman-per-jenis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.RUANG").value(1));
        mvc.perform(get("/api/laporan/peminjaman-per-periode")
                        .param("dari", "2026-03-02T00:00:00")
                        .param("sampai", "2026-03-02T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['2026-03-02']").value(1));
        mvc.perform(get("/api/peminjaman/" + id))
                .andExpect(status().isOk());
    }
}
