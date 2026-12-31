package id.ac.upb.asetpinjam.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@Tag("week14")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class Minggu14PeminjamanApiTest {

    private static final String PENGAJUAN = """
            {"peminjamId":"P-01","asetKode":"R-14","mulai":"2099-01-01T09:00:00","selesai":"2099-01-01T11:00:00"}
            """;

    @Autowired
    private MockMvc mvc;

    private String ajukan() throws Exception {
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"RUANG\",\"kode\":\"R-14\",\"nama\":\"Aula\",\"kapasitas\":50}"))
                .andExpect(status().isCreated());
        String isi = mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(PENGAJUAN))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(isi, "$.id");
    }

    @Test
    void alurAjukanSampaiKembali() throws Exception {
        String id = ajukan();
        mvc.perform(post("/api/peminjaman/" + id + "/setujui")).andExpect(jsonPath("$.status").value("DISETUJUI"));
        mvc.perform(post("/api/peminjaman/" + id + "/pinjam")).andExpect(jsonPath("$.status").value("DIPINJAM"));
        mvc.perform(post("/api/peminjaman/" + id + "/kembalikan"))
                .andExpect(jsonPath("$.status").value("DIKEMBALIKAN"))
                .andExpect(jsonPath("$.denda").value(0));
    }

    @Test
    void jadwalBentrokDitolak() throws Exception {
        ajukan();
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(PENGAJUAN))
                .andExpect(status().isConflict());
    }

    @Test
    void pinjamSebelumDisetujuiDitolak() throws Exception {
        String id = ajukan();
        mvc.perform(post("/api/peminjaman/" + id + "/pinjam")).andExpect(status().isConflict());
    }
}
