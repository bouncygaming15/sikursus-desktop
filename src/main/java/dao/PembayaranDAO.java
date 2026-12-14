package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Kuitansi;
import model.Pembayaran;
import model.PendaftaranOpsi;

public class PembayaranDAO {

    /** Mengambil data kuitansi satu pembayaran; null jika id tidak ditemukan. */
    public Kuitansi findKuitansiById(int idPembayaran) throws SQLException {
        String sql = "SELECT pb.id_pembayaran, pb.tanggal_bayar, pb.nominal, pb.metode, "
                + "pb.status, ps.nim, ps.nama AS nama_peserta, kls.nama_kelas, krs.nama_kursus "
                + "FROM pembayaran pb "
                + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "WHERE pb.id_pembayaran = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Kuitansi k = new Kuitansi();
                k.setIdPembayaran(rs.getInt("id_pembayaran"));
                k.setNamaPeserta(rs.getString("nama_peserta"));
                k.setNim(rs.getString("nim"));
                k.setNamaKursus(rs.getString("nama_kursus"));
                k.setNamaKelas(rs.getString("nama_kelas"));
                k.setTanggalBayar(rs.getDate("tanggal_bayar"));
                k.setNominal(rs.getBigDecimal("nominal"));
                k.setMetode(rs.getString("metode"));
                k.setStatus(rs.getString("status"));
                return k;
            }
        }
    }

    private static final String SELECT_PEMBAYARAN
            = "SELECT pb.id_pembayaran, pb.id_pendaftaran, ps.nama, kls.nama_kelas, "
            + "pb.tanggal_bayar, pb.nominal, pb.metode, pb.status "
            + "FROM pembayaran pb "
            + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas ";

    /** Daftar pembayaran; keyword (boleh kosong) mencari di nama peserta, kelas, metode, status. */
    public List<Pembayaran> findAll(String keyword) throws SQLException {
        String key = keyword == null ? "" : keyword.trim();
        String sql = SELECT_PEMBAYARAN;
        if (!key.isEmpty()) {
            sql += "WHERE ps.nama LIKE ? OR kls.nama_kelas LIKE ? "
                 + "OR pb.metode LIKE ? OR pb.status LIKE ? ";
        }
        sql += "ORDER BY pb.id_pembayaran DESC";
        List<Pembayaran> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (!key.isEmpty()) {
                for (int i = 1; i <= 4; i++) {
                    ps.setString(i, "%" + key + "%");
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pembayaran p = new Pembayaran();
                    p.setId(rs.getInt("id_pembayaran"));
                    p.setIdPendaftaran(rs.getInt("id_pendaftaran"));
                    p.setNamaPeserta(rs.getString("nama"));
                    p.setNamaKelas(rs.getString("nama_kelas"));
                    p.setTanggalBayar(rs.getDate("tanggal_bayar"));
                    p.setNominal(rs.getBigDecimal("nominal"));
                    p.setMetode(rs.getString("metode"));
                    p.setStatus(rs.getString("status"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    public List<PendaftaranOpsi> findPendaftaranOpsi() throws SQLException {
        String sql = "SELECT p.id_pendaftaran, ps.nama, kls.nama_kelas "
                + "FROM pendaftaran p "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "ORDER BY p.id_pendaftaran";
        List<PendaftaranOpsi> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("id_pendaftaran");
                list.add(new PendaftaranOpsi(id, "#" + id + " - " + rs.getString("nama")
                        + " / " + rs.getString("nama_kelas")));
            }
        }
        return list;
    }

    public boolean insert(Pembayaran p) throws SQLException {
        String sql = "INSERT INTO pembayaran "
                + "(id_pendaftaran, tanggal_bayar, nominal, metode, status) VALUES (?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Pembayaran p) throws SQLException {
        String sql = "UPDATE pembayaran SET id_pendaftaran=?, tanggal_bayar=?, nominal=?, "
                + "metode=?, status=? WHERE id_pembayaran=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            ps.setInt(6, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM pembayaran WHERE id_pembayaran=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void isi(PreparedStatement ps, Pembayaran p) throws SQLException {
        ps.setInt(1, p.getIdPendaftaran());
        ps.setDate(2, p.getTanggalBayar());
        ps.setBigDecimal(3, p.getNominal());
        ps.setString(4, p.getMetode());
        ps.setString(5, p.getStatus());
    }
}
