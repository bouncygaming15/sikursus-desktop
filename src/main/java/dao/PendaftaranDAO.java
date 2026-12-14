package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.DataPendaftaran;
import model.ItemPilihan;

/** Transaksi pendaftaran: peserta mendaftar ke sebuah kelas. */
public class PendaftaranDAO {

    private static final String SELECT_DASAR
            = "SELECT p.id_pendaftaran, p.id_peserta, p.id_kelas, ps.nim, ps.nama AS nama_peserta, "
            + "kls.nama_kelas, krs.nama_kursus, ins.nama AS nama_instruktur, "
            + "p.tanggal_daftar, p.status "
            + "FROM pendaftaran p "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
            + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
            + "INNER JOIN instruktur ins ON kls.id_instruktur = ins.id_instruktur ";

    /** Daftar pendaftaran; keyword (boleh kosong) mencari di NIM, peserta, kelas, kursus, status. */
    public List<DataPendaftaran> findAll(String keyword) throws SQLException {
        String sql = SELECT_DASAR
                + "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR kls.nama_kelas LIKE ? "
                + "OR krs.nama_kursus LIKE ? OR p.status LIKE ? "
                + "ORDER BY p.id_pendaftaran DESC";
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        List<DataPendaftaran> data = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DataPendaftaran d = new DataPendaftaran();
                    d.setId(rs.getInt("id_pendaftaran"));
                    d.setIdPeserta(rs.getInt("id_peserta"));
                    d.setIdKelas(rs.getInt("id_kelas"));
                    d.setNim(rs.getString("nim"));
                    d.setNamaPeserta(rs.getString("nama_peserta"));
                    d.setNamaKelas(rs.getString("nama_kelas"));
                    d.setNamaKursus(rs.getString("nama_kursus"));
                    d.setNamaInstruktur(rs.getString("nama_instruktur"));
                    d.setTanggalDaftar(rs.getDate("tanggal_daftar"));
                    d.setStatus(rs.getString("status"));
                    data.add(d);
                }
            }
        }
        return data;
    }

    public boolean insert(DataPendaftaran d) throws SQLException {
        String sql = "INSERT INTO pendaftaran(id_peserta, id_kelas, tanggal_daftar, status) "
                + "VALUES (?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, d.getIdPeserta());
            ps.setInt(2, d.getIdKelas());
            ps.setDate(3, d.getTanggalDaftar());
            ps.setString(4, d.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(DataPendaftaran d) throws SQLException {
        String sql = "UPDATE pendaftaran SET id_peserta=?, id_kelas=?, tanggal_daftar=?, status=? "
                + "WHERE id_pendaftaran=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, d.getIdPeserta());
            ps.setInt(2, d.getIdKelas());
            ps.setDate(3, d.getTanggalDaftar());
            ps.setString(4, d.getStatus());
            ps.setInt(5, d.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM pendaftaran WHERE id_pendaftaran=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** True bila peserta yang sama sudah terdaftar di kelas yang sama (selain baris excludeId). */
    public boolean sudahTerdaftar(int idPeserta, int idKelas, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pendaftaran "
                + "WHERE id_peserta = ? AND id_kelas = ? AND id_pendaftaran <> ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPeserta);
            ps.setInt(2, idKelas);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Pilihan peserta untuk combo box: "NIM - Nama". */
    public List<ItemPilihan> findPesertaOpsi() throws SQLException {
        List<ItemPilihan> data = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id_peserta, nim, nama FROM peserta ORDER BY nama");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.add(new ItemPilihan(rs.getInt("id_peserta"),
                        rs.getString("nim") + " - " + rs.getString("nama")));
            }
        }
        return data;
    }

    /** Pilihan kelas untuk combo box: "Kelas - Kursus (Instruktur)". */
    public List<ItemPilihan> findKelasOpsi() throws SQLException {
        String sql = "SELECT kls.id_kelas, kls.nama_kelas, krs.nama_kursus, ins.nama AS nama_instruktur "
                + "FROM kelas kls "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "INNER JOIN instruktur ins ON kls.id_instruktur = ins.id_instruktur "
                + "ORDER BY kls.nama_kelas";
        List<ItemPilihan> data = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.add(new ItemPilihan(rs.getInt("id_kelas"),
                        rs.getString("nama_kelas") + " - " + rs.getString("nama_kursus")
                        + " (" + rs.getString("nama_instruktur") + ")"));
            }
        }
        return data;
    }
}
