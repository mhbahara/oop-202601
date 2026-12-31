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

/** Minggu 11. Peminjam dimuat dengan JOIN, aset dimuat lewat AsetDAO. */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        String sql = "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        String sql = "SELECT p.aset_kode, p.mulai, p.selesai, p.status, j.id AS peminjam_id, j.nama "
                + "FROM peminjaman p JOIN peminjam j ON j.id = p.peminjam_id WHERE p.id = ?";
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Aset aset = asetDao.cariByKode(rs.getString("aset_kode")).orElseThrow();
                Peminjaman hasil = new Peminjaman(
                        id,
                        new Peminjam(rs.getString("peminjam_id"), rs.getString("nama")),
                        aset,
                        rs.getTimestamp("mulai").toLocalDateTime(),
                        rs.getTimestamp("selesai").toLocalDateTime());
                hasil.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(rs.getString("status")));
                return Optional.of(hasil);
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman " + id, e);
        }
    }

    public List<Peminjaman> semua() {
        String sql = "SELECT id FROM peminjaman ORDER BY mulai";
        List<String> daftarId = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftarId.add(rs.getString("id"));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca daftar peminjaman", e);
        }
        return daftarId.stream().map(id -> cariById(id).orElseThrow()).toList();
    }

    public Optional<Peminjam> cariPeminjam(String id) {
        String sql = "SELECT nama FROM peminjam WHERE id = ?";
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(new Peminjam(id, rs.getString("nama"))) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjam " + id, e);
        }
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
