package util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;

/** Bantuan tampilan bersama untuk frame master (Kursus, Instruktur, Kelas). */
public final class UiKit {

    public static final Color BIRU = new Color(0x1565C0);
    public static final Color BIRU_MUDA = new Color(0x4FB3F6);
    public static final Color MERAH = new Color(0xE05A47);
    public static final Color ABU = new Color(0x607D8B);
    public static final Color HIJAU = new Color(0x1E9E6A);

    /**
     * Mengaktifkan sorting tabel: klik header kolom (naik -> turun -> urutan awal).
     * Tipe kolom diambil dari getColumnClass() model, sehingga angka dan tanggal
     * diurutkan sebagai angka/tanggal, bukan sebagai teks.
     * Catatan: setelah sorting aktif, indeks baris dari getSelectedRow() adalah indeks
     * tampilan; ubah dengan {@link #barisModel(JTable)} sebelum dipakai ke model.
     */
    public static void aktifkanSorting(JTable tabel) {
        tabel.setAutoCreateRowSorter(true);
    }

    /** Indeks baris terpilih di model (sudah memperhitungkan sorting), -1 bila tidak ada. */
    public static int barisModel(JTable tabel) {
        int row = tabel.getSelectedRow();
        return row == -1 ? -1 : tabel.convertRowIndexToModel(row);
    }

    private UiKit() {}

    public static JButton buatTombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 11f));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setPreferredSize(new Dimension(b.getPreferredSize().width + 16, 30));
        return b;
    }

    public static JPanel buatHeader(String teks) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BIRU);
        header.setPreferredSize(new Dimension(100, 56));
        JLabel judul = new JLabel(teks, SwingConstants.CENTER);
        judul.setForeground(Color.WHITE);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 17f));
        header.add(judul, BorderLayout.CENTER);
        return header;
    }

    public static GridBagConstraints buatConstraints() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        return g;
    }

    public static void tambahBaris(JPanel p, GridBagConstraints g, int baris,
            String label, Component isi) {
        g.gridx = 0; g.gridy = baris; g.gridwidth = 1; g.weightx = 0;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        p.add(isi, g);
    }

    public static JPanel buatPanelForm(String judul) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(judul));
        return panel;
    }

    /** SQLState 23xxx = pelanggaran constraint (data masih dipakai tabel lain / duplikat). */
    public static boolean isConstraintError(Throwable ex) {
        while (ex != null) {
            if (ex instanceof SQLException) {
                String st = ((SQLException) ex).getSQLState();
                if (st != null && st.startsWith("23")) {
                    return true;
                }
            }
            ex = ex.getCause();
        }
        return false;
    }
}
