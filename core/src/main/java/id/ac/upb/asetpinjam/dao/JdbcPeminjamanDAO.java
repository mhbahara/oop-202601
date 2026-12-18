package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11. Aturan sama dengan JdbcAsetDAO. Aset dimuat lewat AsetDAO yang diberikan,
 * peminjam dari tabel peminjam (join atau query terpisah, keputusan Anda).
 *
 * <p>Minggu 14: ditambah {@link #semua()} untuk memuat jadwal dan {@link #simpanPeminjam(Peminjam)}
 * untuk memenuhi kunci asing. Keduanya dicatat di docs/asumsi.md.
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private static final String KOLOM =
            "p.id, p.peminjam_id, m.nama AS peminjam_nama, p.aset_kode, p.mulai, p.selesai, p.status";
    private static final String DARI = " FROM peminjaman p JOIN peminjam m ON m.id = p.peminjam_id";

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman p) {
        String sql = "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getPeminjam().id());
            ps.setString(3, p.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(p.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(p.getSelesai()));
            ps.setString(6, p.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman " + p.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return cari(id);
    }

    /** Semua peminjaman, dipakai untuk mengisi JadwalPeminjaman saat aplikasi start. */
    public List<Peminjaman> semua() {
        String sql = "SELECT " + KOLOM + DARI + " ORDER BY p.mulai, p.id";
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Peminjaman p = dariBaris(rs, rs.getString("id"));
                if (p != null) {
                    hasil.add(p);
                }
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca semua peminjaman", e);
        }
        return hasil;
    }

    /** Peminjam dibuat bila belum ada, supaya INSERT peminjaman tidak melanggar kunci asing. */
    public void simpanPeminjam(Peminjam peminjam) {
        String sql = "INSERT INTO peminjam (id, nama) VALUES (?, ?) ON CONFLICT (id) DO NOTHING";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, peminjam.id());
            ps.setString(2, peminjam.nama());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjam " + peminjam.id(), e);
        }
    }

    private Optional<Peminjaman> cari(String id) {
        String sql = "SELECT " + KOLOM + DARI + " WHERE p.id = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.ofNullable(dariBaris(rs, id));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman " + id, e);
        }
    }

    /** Null bila asetnya sudah tidak ada, sama seperti perilaku cariById semula. */
    private Peminjaman dariBaris(ResultSet rs, String id) throws SQLException {
        Optional<Aset> aset = asetDao.cariByKode(rs.getString("aset_kode"));
        if (aset.isEmpty()) {
            return null;
        }
        Peminjam peminjam = new Peminjam(rs.getString("peminjam_id"), rs.getString("peminjam_nama"));
        Peminjaman p = new Peminjaman(id, peminjam, aset.get(),
                rs.getTimestamp("mulai").toLocalDateTime(),
                rs.getTimestamp("selesai").toLocalDateTime());
        p.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(rs.getString("status")));
        return p;
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        String sql = "UPDATE peminjaman SET status = ? WHERE id = ?";
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman " + id, e);
        }
    }
}
