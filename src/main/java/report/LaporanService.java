package report;

import config.Database;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Laporan "Cetak Semua" untuk master Instruktur, Kursus, Kelas, Peserta,
 * dan menu Laporan Pendaftaran.
 */
public final class LaporanService {

    private LaporanService() {}

    /** Cache report yang sudah dikompilasi (.jrxml hanya dikompilasi sekali per sesi aplikasi). */
    private static final Map<String, JasperReport> CACHE_REPORT = new HashMap<>();

    /**
     * Memuat report: memakai /report/NAMA.jasper bila ada, jika tidak
     * mengompilasi /report/NAMA.jrxml saat pertama dipakai.
     */
    private static synchronized JasperReport muatReport(String nama)
            throws JRException, IOException {
        JasperReport report = CACHE_REPORT.get(nama);
        if (report != null) {
            return report;
        }
        try (InputStream jasper = LaporanService.class.getResourceAsStream(
                "/report/" + nama + ".jasper")) {
            if (jasper != null) {
                report = (JasperReport) JRLoader.loadObject(jasper);
            }
        }
        if (report == null) {
            try (InputStream jrxml = LaporanService.class.getResourceAsStream(
                    "/report/" + nama + ".jrxml")) {
                if (jrxml == null) {
                    throw new IllegalStateException(
                        "File " + nama + ".jrxml tidak ditemukan di resource /report.");
                }
                report = JasperCompileManager.compileReport(jrxml);
            }
        }
        CACHE_REPORT.put(nama, report);
        return report;
    }

    /** Mengisi report dengan koneksi database (tanpa parameter). */
    static JasperPrint isiDariDatabase(String nama) throws Exception {
        JasperReport report = muatReport(nama);
        try (Connection conn = Database.getConnection()) {
            return JasperFillManager.fillReport(report, new HashMap<String, Object>(), conn);
        }
    }

    private static void tampilkanDariDatabase(String nama, String judul, String pesanKosong) {
        try {
            JasperPrint print = isiDariDatabase(nama);
            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, pesanKosong, judul,
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            JasperViewer.viewReport(print, false);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Gagal membuka laporan: " + ex.getMessage(),
                judul, JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void cetakSemuaInstruktur() {
        tampilkanDariDatabase("laporan_instruktur", "Laporan Instruktur",
            "Belum ada data instruktur.");
    }

    public static void cetakSemuaKursus() {
        tampilkanDariDatabase("laporan_kursus", "Laporan Kursus",
            "Belum ada data kursus.");
    }

    public static void cetakSemuaKelas() {
        tampilkanDariDatabase("laporan_kelas", "Laporan Kelas",
            "Belum ada data kelas.");
    }

    public static void cetakSemuaPeserta() {
        tampilkanDariDatabase("laporan_peserta_semua", "Laporan Peserta",
            "Belum ada data peserta.");
    }

    /** Cetak seluruh pendaftaran langsung dari database (laporan_pendaftaran_semua.jrxml). */
    public static void cetakSemuaPendaftaran() {
        tampilkanDariDatabase("laporan_pendaftaran_semua", "Laporan Pendaftaran",
            "Belum ada data pendaftaran.");
    }

    /** Dipertahankan agar pemanggil lama tetap jalan. */
    public static void cetakSemuaPendaftaranDariDatabase() {
        cetakSemuaPendaftaran();
    }
}