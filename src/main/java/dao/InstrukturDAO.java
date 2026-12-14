package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.DataInstruktur;
import model.ItemPilihan;

public class InstrukturDAO {

    private DataInstruktur mapRow(ResultSet rs) throws SQLException {
        DataInstruktur i = new DataInstruktur();
        i.setId(rs.getInt("id_instruktur"));
        i.setNama(rs.getString("nama"));
        i.setNoHp(rs.getString("no_hp"));
        i.setKeahlian(rs.getString("keahlian"));
        i.setEmail(rs.getString("email"));
        return i;
    }

    public List<DataInstruktur> findAll(String keyword) throws SQLException {
        String sql = "SELECT id_instruktur, nama, no_hp, keahlian, email FROM instruktur "
                + "WHERE nama LIKE ? OR no_hp LIKE ? OR keahlian LIKE ? OR email LIKE ? "
                + "ORDER BY id_instruktur DESC";
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<DataInstruktur> data = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(mapRow(rs));
                }
            }
        }
        return data;
    }

    /** Pilihan instruktur untuk combo box (dipakai form Kelas). */
    public List<ItemPilihan> findOpsi() throws SQLException {
        String sql = "SELECT id_instruktur, nama, keahlian FROM instruktur ORDER BY nama";
        List<ItemPilihan> data = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.add(new ItemPilihan(rs.getInt("id_instruktur"),
                        rs.getString("nama") + " (" + rs.getString("keahlian") + ")"));
            }
        }
        return data;
    }

    public boolean insert(DataInstruktur i) throws SQLException {
        String sql = "INSERT INTO instruktur(nama, no_hp, keahlian, email) VALUES (?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, i.getNama());
            ps.setString(2, i.getNoHp());
            ps.setString(3, i.getKeahlian());
            ps.setString(4, i.getEmail());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(DataInstruktur i) throws SQLException {
        String sql = "UPDATE instruktur SET nama=?, no_hp=?, keahlian=?, email=? WHERE id_instruktur=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, i.getNama());
            ps.setString(2, i.getNoHp());
            ps.setString(3, i.getKeahlian());
            ps.setString(4, i.getEmail());
            ps.setInt(5, i.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM instruktur WHERE id_instruktur=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
