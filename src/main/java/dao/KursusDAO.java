package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.DataKursus;
import model.ItemPilihan;

public class KursusDAO {

    private DataKursus mapRow(ResultSet rs) throws SQLException {
        DataKursus k = new DataKursus();
        k.setId(rs.getInt("id_kursus"));
        k.setKode(rs.getString("kode_kursus"));
        k.setNama(rs.getString("nama_kursus"));
        k.setLevel(rs.getString("level"));
        k.setBiaya(rs.getBigDecimal("biaya"));
        return k;
    }

    public List<DataKursus> findAll(String keyword) throws SQLException {
        String sql = "SELECT id_kursus, kode_kursus, nama_kursus, level, biaya FROM kursus "
                + "WHERE kode_kursus LIKE ? OR nama_kursus LIKE ? OR level LIKE ? "
                + "ORDER BY id_kursus DESC";
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<DataKursus> data = new ArrayList<>();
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

    /** Pilihan kursus untuk combo box (dipakai form Kelas). */
    public List<ItemPilihan> findOpsi() throws SQLException {
        String sql = "SELECT id_kursus, kode_kursus, nama_kursus FROM kursus ORDER BY nama_kursus";
        List<ItemPilihan> data = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.add(new ItemPilihan(rs.getInt("id_kursus"),
                        rs.getString("kode_kursus") + " - " + rs.getString("nama_kursus")));
            }
        }
        return data;
    }

    public boolean existsKode(String kode, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kursus WHERE kode_kursus = ? AND id_kursus <> ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public boolean insert(DataKursus k) throws SQLException {
        String sql = "INSERT INTO kursus(kode_kursus, nama_kursus, level, biaya) VALUES (?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getKode());
            ps.setString(2, k.getNama());
            ps.setString(3, k.getLevel());
            ps.setBigDecimal(4, k.getBiaya());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(DataKursus k) throws SQLException {
        String sql = "UPDATE kursus SET kode_kursus=?, nama_kursus=?, level=?, biaya=? "
                + "WHERE id_kursus=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getKode());
            ps.setString(2, k.getNama());
            ps.setString(3, k.getLevel());
            ps.setBigDecimal(4, k.getBiaya());
            ps.setInt(5, k.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM kursus WHERE id_kursus=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
