package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Data untuk laporan yang dikirim ke JasperReports lewat JRMapCollectionDataSource. */
public class LaporanDAO {

    /**
     * Seluruh pendaftaran. Key map = nama field pada laporan_pendaftaran
     * (sama dengan yang dipakai PendaftaranFrame.cetakSemua).
     */
    public List<Map<String, ?>> findPendaftaran() throws SQLException {
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama AS nama_peserta, "
                + "ps.prodi, ps.no_hp, kls.nama_kelas, krs.kode_kursus, krs.nama_kursus, "
                + "krs.level, krs.biaya, ins.nama AS nama_instruktur, p.tanggal_daftar, "
                + "p.status AS status_pendaftaran "
                + "FROM pendaftaran p "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "INNER JOIN instruktur ins ON kls.id_instruktur = ins.id_instruktur "
                + "ORDER BY p.id_pendaftaran";
        String[] kolom = {"id_pendaftaran", "nim", "nama_peserta", "prodi", "no_hp",
            "nama_kelas", "kode_kursus", "nama_kursus", "level", "biaya",
            "nama_instruktur", "tanggal_daftar", "status_pendaftaran"};
        List<Map<String, ?>> rows = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> baris = new HashMap<>();
                for (String k : kolom) {
                    baris.put(k, rs.getObject(k));
                }
                rows.add(baris);
            }
        }
        return rows;
    }
}
