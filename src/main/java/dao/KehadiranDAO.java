package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;
import model.PendaftaranPilihan;

/** Seluruh SQL modul Kehadiran. View tidak boleh berisi SQL. */
public class KehadiranDAO {

    private static final String SELECT_JOIN =
            "SELECT k.id_kehadiran, k.id_pendaftaran, k.pertemuan, k.tanggal, "
            + "k.status, k.keterangan, ps.nim, ps.nama AS nama_peserta, kls.nama_kelas "
            + "FROM kehadiran k "
            + "INNER JOIN pendaftaran p ON k.id_pendaftaran = p.id_pendaftaran "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas ";

    private Kehadiran mapRow(ResultSet rs) throws SQLException {
        Kehadiran k = new Kehadiran();
        k.setId(rs.getInt("id_kehadiran"));
        k.setIdPendaftaran(rs.getInt("id_pendaftaran"));
        k.setPertemuan(rs.getInt("pertemuan"));
        k.setTanggal(rs.getDate("tanggal"));
        k.setStatus(rs.getString("status"));
        k.setKeterangan(rs.getString("keterangan"));
        k.setNim(rs.getString("nim"));
        k.setNamaPeserta(rs.getString("nama_peserta"));
        k.setNamaKelas(rs.getString("nama_kelas"));
        return k;
    }

    /** Daftar pendaftaran untuk JComboBox. */
    public List<PendaftaranPilihan> findPendaftaranPilihan() throws SQLException {
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama, kls.nama_kelas "
                + "FROM pendaftaran p "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "ORDER BY ps.nama, kls.nama_kelas";
        List<PendaftaranPilihan> data = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.add(new PendaftaranPilihan(rs.getInt("id_pendaftaran"),
                        rs.getString("nim"), rs.getString("nama"),
                        rs.getString("nama_kelas")));
            }
        }
        return data;
    }

    /** Semua data; keyword (boleh kosong) mencari di NIM, nama peserta, atau kelas. */
    public List<Kehadiran> findAll(String keyword) throws SQLException {
        String sql = SELECT_JOIN
                + "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR kls.nama_kelas LIKE ? "
                + "ORDER BY k.tanggal DESC, k.id_kehadiran DESC";
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<Kehadiran> data = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(mapRow(rs));
                }
            }
        }
        return data;
    }

    /** True jika peserta (pendaftaran) sudah punya catatan di pertemuan itu. */
    public boolean exists(int idPendaftaran, int pertemuan, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kehadiran "
                + "WHERE id_pendaftaran = ? AND pertemuan = ? AND id_kehadiran <> ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            ps.setInt(2, pertemuan);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public boolean insert(Kehadiran k) throws SQLException {
        String sql = "INSERT INTO kehadiran(id_pendaftaran, pertemuan, tanggal, status, keterangan) "
                + "VALUES (?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, k.getKeterangan());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Kehadiran k) throws SQLException {
        String sql = "UPDATE kehadiran SET id_pendaftaran=?, pertemuan=?, tanggal=?, "
                + "status=?, keterangan=? WHERE id_kehadiran=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, k.getKeterangan());
            ps.setInt(6, k.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM kehadiran WHERE id_kehadiran=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
