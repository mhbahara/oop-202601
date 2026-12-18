package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.HariTerlambat;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Tes buatan saya untuk A-06 sampai A-10 di docs/asumsi.md. */
@Tag("week14")
class KeputusanIntegrasiTest {

    @Test
    void hariTerlambatDibulatkanKeAtas() {
        assertThat(HariTerlambat.dari(TestSupport.jam(11), TestSupport.jam(11))).isZero();
        assertThat(HariTerlambat.dari(TestSupport.jam(11), TestSupport.jam(11).plusMinutes(1))).isEqualTo(1);
        assertThat(HariTerlambat.dari(TestSupport.jam(11), TestSupport.jam(11).plusHours(25))).isEqualTo(2);
        assertThat(HariTerlambat.dari(TestSupport.jam(11), TestSupport.jam(10))).isZero();
    }

    @Test
    void asetSamaBolehDuaKaliSehariAsalWaktunyaTidakBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        jadwal.ajukan(pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11));

        assertThatCode(() -> jadwal.ajukan(
                pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 11, 13)))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> jadwal.ajukan(
                pinjam("3", TestSupport.peminjam("P3"), TestSupport.ruang("R-1"), 10, 12)))
                .isInstanceOf(PeminjamanBentrokException.class);
    }

    @Test
    void kondisiAsetTidakMenambahDendaKeterlambatan() {
        Ruang baik = new Ruang("R-1", "Aula", 20);
        Ruang rusakRingan = new Ruang("R-2", "Aula", 20);
        rusakRingan.setKondisi(Kondisi.RUSAK_RINGAN);
        Ruang rusakBerat = new Ruang("R-3", "Aula", 20);
        rusakBerat.setKondisi(Kondisi.RUSAK_BERAT);

        assertThat(new DendaFlat().hitung(baik, 2)).isEqualTo(new DendaFlat().hitung(rusakRingan, 2));
        assertThat(rusakRingan.bisaDipinjam()).isTrue();
        assertThat(rusakBerat.bisaDipinjam()).isFalse();
    }

    @Test
    void pengajuanDisetujuiLaluAsetRusakDibatalkan() {
        Peminjaman p = pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11);
        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        p.ubahStatus(StatusPeminjaman.DIBATALKAN);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);

        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.tambah(p);
        assertThatCode(() -> jadwal.ajukan(
                pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 9, 11)))
                .doesNotThrowAnyException();
    }

    @Test
    void diajukanTidakBisaLangsungDibatalkanDanTanpaSanksi() {
        Peminjaman p = pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11);
        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);

        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        p.ubahStatus(StatusPeminjaman.DIBATALKAN);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);
        assertThat(new DendaFlat().hitung(p.getAset(), 0)).isZero();
    }

    @Test
    void strategiDendaBisaDitukarDanMengikutiJenisAset() {
        Ruang ruang = TestSupport.ruang("R-1");
        assertThat(new LayananDenda(new DendaProgresif()).hitung(ruang, 8))
                .isGreaterThan(new LayananDenda(new DendaFlat()).hitung(ruang, 8));

        LayananDenda progresif = new LayananDenda(new DendaProgresif());
        assertThat(progresif.hitung(ruang, 8))
                .isLessThan(progresif.hitung(TestSupport.laptop("L-1"), 8))
                .isLessThan(progresif.hitung(
                        new AlatLab("T-1", "Mikroskop", "Lab", TingkatRisiko.TINGGI), 8));
        assertThat(Varian.aktif().batasDurasiJam).isPositive();
    }
}
