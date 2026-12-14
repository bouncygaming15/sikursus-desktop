package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.DataKelas;

public class KelasDAO {

    private DataKelas mapRow(ResultSet rs) throws SQLException {
        DataKelas k = new DataKelas();
        k.setId(rs.getInt("id_kelas"));
        k.setNamaKelas(rs.getString("nama_kelas"));
        k.setIdKursus(rs.getInt("id_kursus"));
        k.setIdInstruktur(rs.getInt("id_instruktur"));
        k.setNamaKursus(rs.getString("nama_kursus"));
        k.setNamaInstruktur(rs.getString("nama_instruktur"));
        k.setTanggalMulai(rs.getDate("tanggal_mulai"));
        k.setKapasitas(rs.getInt("kapasitas"));
        return k;
    }

    public List<DataKelas> findAll(String keyword) throws SQLException {
        String sql = "SELECT kls.id_kelas, kls.nama_kelas, kls.id_kursus, kls.id_instruktur, "
                + "kls.tanggal_mulai, kls.kapasitas, "
                + "krs.nama_kursus, ins.nama AS nama_instruktur "
                + "FROM kelas kls "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "INNER JOIN instruktur ins ON kls.id_instruktur = ins.id_instruktur "
                + "WHERE kls.nama_kelas LIKE ? OR krs.nama_kursus LIKE ? OR ins.nama LIKE ? "
                + "ORDER BY kls.id_kelas DESC";
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<DataKelas> data = new ArrayList<>();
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

    public boolean insert(DataKelas k) throws SQLException {
        String sql = "INSERT INTO kelas(id_kursus, id_instruktur, nama_kelas, tanggal_mulai, kapasitas) "
                + "VALUES (?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, k.getIdKursus());
            ps.setInt(2, k.getIdInstruktur());
            ps.setString(3, k.getNamaKelas());
            ps.setDate(4, k.getTanggalMulai());
            ps.setInt(5, k.getKapasitas());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(DataKelas k) throws SQLException {
        String sql = "UPDATE kelas SET id_kursus=?, id_instruktur=?, nama_kelas=?, "
                + "tanggal_mulai=?, kapasitas=? WHERE id_kelas=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, k.getIdKursus());
            ps.setInt(2, k.getIdInstruktur());
            ps.setString(3, k.getNamaKelas());
            ps.setDate(4, k.getTanggalMulai());
            ps.setInt(5, k.getKapasitas());
            ps.setInt(6, k.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM kelas WHERE id_kelas=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
