package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Profil;
import util.PasswordUtil;

public class ProfilDAO {

    /** Ambil profil berdasarkan id user yang sedang login. */
    public Profil cariById(int idUser) throws SQLException {
        String sql = "SELECT id_user, username, role, aktif, nama_lengkap, "
                + "email, no_hp, foto FROM users WHERE id_user = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Profil p = new Profil();
                p.setIdUser(rs.getInt("id_user"));
                p.setUsername(rs.getString("username"));
                p.setRole(rs.getString("role"));
                p.setAktif(rs.getInt("aktif") == 1);
                p.setNamaLengkap(rs.getString("nama_lengkap"));
                p.setEmail(rs.getString("email"));
                p.setNoHp(rs.getString("no_hp"));
                p.setFoto(rs.getString("foto"));
                return p;
            }
        }
    }

    /** Simpan perubahan nama lengkap, email, no HP, dan foto. */
    public boolean updateProfil(Profil p) throws SQLException {
        String sql = "UPDATE users SET nama_lengkap = ?, email = ?, no_hp = ?, "
                + "foto = ? WHERE id_user = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaLengkap());
            ps.setString(2, p.getEmail());
            ps.setString(3, p.getNoHp());
            ps.setString(4, p.getFoto());
            ps.setInt(5, p.getIdUser());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Ganti password.
     * @return null jika berhasil, atau teks pesan kesalahan jika ditolak.
     */
        public String gantiPassword(int idUser, String lama, String baru, String konfirmasi)
            throws SQLException {

        if (lama == null || lama.isEmpty()) {
            return "Password lama wajib diisi.";
        }
        if (baru == null || baru.trim().isEmpty()) {
            return "Password baru tidak boleh kosong.";
        }
        if (!baru.equals(konfirmasi)) {
            return "Konfirmasi password baru tidak sama.";
        }

        String hashLama = ambilHash(idUser);
        if (hashLama == null) {
            return "User tidak ditemukan.";
        }

        char[] cLama = lama.toCharArray();
        char[] cBaru = baru.toCharArray();
        String hashBaru;
        try {
            if (!PasswordUtil.verify(cLama, hashLama)) {
                return "Password lama salah.";
            }
            if (PasswordUtil.verify(cBaru, hashLama)) {
                return "Password baru tidak boleh sama dengan password lama.";
            }
            hashBaru = PasswordUtil.hash(cBaru);
        } finally {
            java.util.Arrays.fill(cLama, '\0');
            java.util.Arrays.fill(cBaru, '\0');
        }

        String sql = "UPDATE users SET password_hash = ? WHERE id_user = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashBaru);
            ps.setInt(2, idUser);
            ps.executeUpdate();
        }
        return null;
    }

    private String ambilHash(int idUser) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE id_user = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }
}