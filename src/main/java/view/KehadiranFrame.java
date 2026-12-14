package view;

import dao.KehadiranDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Kehadiran;
import model.PendaftaranPilihan;
import util.UiKit;

/**
 * Modul Kehadiran: mencatat kehadiran peserta pada setiap pertemuan kelas.
 * CRUD + pencarian. Seluruh SQL ada di KehadiranDAO.
 */
public class KehadiranFrame extends JFrame {

    private static final Color BIRU = new Color(0x1565C0);
    private static final Color BIRU_MUDA = new Color(0x4FB3F6);
    private static final Color MERAH = new Color(0xE05A47);
    private static final Color ABU = new Color(0x607D8B);

    private final KehadiranDAO dao = new KehadiranDAO();

    private final JComboBox<PendaftaranPilihan> cmbPendaftaran = new JComboBox<>();
    private final JSpinner spnPertemuan = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final JTextField txtTanggal = new JTextField();
    private final JComboBox<String> cmbStatus =
            new JComboBox<>(new String[]{"HADIR", "IZIN", "SAKIT", "ALPA"});
    private final JTextField txtKeterangan = new JTextField();

    private final JButton btnSimpan = buatTombol("Simpan", BIRU_MUDA);
    private final JButton btnUbah = buatTombol("Ubah", BIRU);
    private final JButton btnHapus = buatTombol("Hapus", MERAH);
    private final JButton btnReset = buatTombol("Reset", ABU);

    private final JTextField txtCari = new JTextField(18);
    private final JButton btnCari = buatTombol("Cari", BIRU);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "ID Daftar", "NIM", "Peserta", "Kelas",
                "Pertemuan", "Tanggal", "Status", "Keterangan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        // Tipe kolom agar sorting angka/tanggal benar (bukan urutan teks)
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 0:
                case 1:
                case 5:
                    return Integer.class;
                default:
                    return String.class;
            }
        }
    };
    private final JTable tblKehadiran = new JTable(model);

    private int selectedId = -1;

    public KehadiranFrame() {
        setTitle("Kehadiran Peserta - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        isi.add(buatPanelForm(), BorderLayout.NORTH);
        isi.add(buatPanelData(), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        pasangEvent();
        muatPendaftaran();
        resetForm();
        muatTabel();
    }

    // ================= TAMPILAN =================

    private static JButton buatTombol(String teks, Color warna) {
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

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BIRU);
        header.setPreferredSize(new Dimension(100, 56));
        JLabel judul = new JLabel("Kehadiran Peserta", SwingConstants.CENTER);
        judul.setForeground(Color.WHITE);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 17f));
        header.add(judul, BorderLayout.CENTER);
        return header;
    }

    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Form Kehadiran"));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        tambahBaris(panel, g, 0, "Peserta / Pendaftaran", cmbPendaftaran);
        tambahBaris(panel, g, 1, "Pertemuan ke-", spnPertemuan);
        tambahBaris(panel, g, 2, "Tanggal (yyyy-MM-dd)", txtTanggal);
        tambahBaris(panel, g, 3, "Status", cmbStatus);
        tambahBaris(panel, g, 4, "Keterangan", txtKeterangan);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnReset);
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2; g.weightx = 1;
        panel.add(tombol, g);
        return panel;
    }

    private void tambahBaris(JPanel p, GridBagConstraints g, int baris,
            String label, java.awt.Component isi) {
        g.gridx = 0; g.gridy = baris; g.gridwidth = 1; g.weightx = 0;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        p.add(isi, g);
    }

    private JPanel buatPanelData() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Data Kehadiran"));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filter.add(new JLabel("Cari (NIM / nama / kelas)"));
        filter.add(txtCari);
        filter.add(btnCari);
        panel.add(filter, BorderLayout.NORTH);

        tblKehadiran.setRowHeight(24);
        UiKit.aktifkanSorting(tblKehadiran);   // klik header kolom untuk mengurutkan
        tblKehadiran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKehadiran.getTableHeader().setReorderingAllowed(false);
        tblKehadiran.getTableHeader().setFont(
                tblKehadiran.getTableHeader().getFont().deriveFont(Font.BOLD));

        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        int[] kolomTengah = {0, 1, 5, 6, 7};
        for (int c : kolomTengah) {
            tblKehadiran.getColumnModel().getColumn(c).setCellRenderer(tengah);
        }

        int[] lebar = {40, 70, 90, 160, 120, 80, 95, 70, 200};
        for (int i = 0; i < lebar.length; i++) {
            tblKehadiran.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        panel.add(new JScrollPane(tblKehadiran), BorderLayout.CENTER);
        return panel;
    }

    // ================= EVENT =================

    private void pasangEvent() {
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> muatTabel());
        txtCari.addActionListener(e -> muatTabel());

        tblKehadiran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
    }

    // ================= DATA =================

    private void muatPendaftaran() {
        cmbPendaftaran.removeAllItems();
        try {
            for (PendaftaranPilihan o : dao.findPendaftaranPilihan()) {
                cmbPendaftaran.addItem(o);
            }
        } catch (Exception ex) {
            tampilError("Gagal memuat data pendaftaran", ex);
        }
    }

    private void muatTabel() {
        model.setRowCount(0);
        try {
            List<Kehadiran> list = dao.findAll(txtCari.getText());
            for (Kehadiran k : list) {
                model.addRow(new Object[]{
                    k.getId(), k.getIdPendaftaran(), k.getNim(), k.getNamaPeserta(),
                    k.getNamaKelas(), k.getPertemuan(), k.getTanggal().toString(),
                    k.getStatus(), k.getKeterangan() == null ? "" : k.getKeterangan()
                });
            }
        } catch (Exception ex) {
            tampilError("Gagal memuat data kehadiran", ex);
        }
    }

    private void simpan() {
        Kehadiran k = bacaForm(-1);
        if (k == null) {
            return;
        }
        try {
            dao.insert(k);
            JOptionPane.showMessageDialog(this, "Data kehadiran berhasil disimpan.");
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            tampilError("Gagal menyimpan data", ex);
        }
    }

    private void ubah() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }
        Kehadiran k = bacaForm(selectedId);
        if (k == null) {
            return;
        }
        k.setId(selectedId);
        try {
            dao.update(k);
            JOptionPane.showMessageDialog(this, "Data kehadiran berhasil diubah.");
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            tampilError("Gagal mengubah data", ex);
        }
    }

    private void hapus() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }
        int pilih = JOptionPane.showConfirmDialog(this,
                "Hapus data kehadiran ID " + selectedId + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (pilih != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(selectedId);
            JOptionPane.showMessageDialog(this, "Data kehadiran berhasil dihapus.");
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            tampilError("Gagal menghapus data", ex);
        }
    }

    // ================= BANTUAN FORM =================

    /** Membaca dan memvalidasi form; null jika tidak valid. */
    private Kehadiran bacaForm(int excludeId) {
        PendaftaranPilihan item = (PendaftaranPilihan) cmbPendaftaran.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Pilih peserta / pendaftaran.");
            return null;
        }
        try {
            spnPertemuan.commitEdit();
        } catch (java.text.ParseException ex) {
            JOptionPane.showMessageDialog(this, "Pertemuan harus berupa angka.");
            return null;
        }
        int pertemuan = (Integer) spnPertemuan.getValue();
        if (pertemuan < 1) {
            JOptionPane.showMessageDialog(this, "Pertemuan minimal 1.");
            return null;
        }
        java.sql.Date tanggal;
        try {
            tanggal = java.sql.Date.valueOf(txtTanggal.getText().trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal salah. Gunakan yyyy-MM-dd, contoh 2026-12-14.");
            return null;
        }
        String keterangan = txtKeterangan.getText().trim();
        if (keterangan.length() > 255) {
            JOptionPane.showMessageDialog(this, "Keterangan maksimal 255 karakter.");
            return null;
        }
        String status = cmbStatus.getSelectedItem().toString();
        if (!status.equals("HADIR") && keterangan.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Keterangan wajib diisi untuk status " + status + ".");
            return null;
        }
        try {
            if (dao.exists(item.getId(), pertemuan, excludeId)) {
                JOptionPane.showMessageDialog(this,
                        "Peserta ini sudah tercatat pada pertemuan ke-" + pertemuan
                        + ".\nPilih datanya di tabel lalu gunakan Ubah.",
                        "Data Ganda", JOptionPane.WARNING_MESSAGE);
                return null;
            }
        } catch (Exception ex) {
            tampilError("Gagal memeriksa data ganda", ex);
            return null;
        }
        Kehadiran k = new Kehadiran();
        k.setIdPendaftaran(item.getId());
        k.setPertemuan(pertemuan);
        k.setTanggal(tanggal);
        k.setStatus(status);
        k.setKeterangan(keterangan.isEmpty() ? null : keterangan);
        return k;
    }

    private void isiFormDariTabel() {
        int row = UiKit.barisModel(tblKehadiran);
        if (row == -1) {
            return;
        }
        selectedId = (Integer) model.getValueAt(row, 0);
        int idDaftar = (Integer) model.getValueAt(row, 1);
        for (int i = 0; i < cmbPendaftaran.getItemCount(); i++) {
            if (cmbPendaftaran.getItemAt(i).getId() == idDaftar) {
                cmbPendaftaran.setSelectedIndex(i);
                break;
            }
        }
        spnPertemuan.setValue(model.getValueAt(row, 5));
        txtTanggal.setText(model.getValueAt(row, 6).toString());
        cmbStatus.setSelectedItem(model.getValueAt(row, 7));
        txtKeterangan.setText(model.getValueAt(row, 8).toString());

        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void resetForm() {
        selectedId = -1;
        tblKehadiran.clearSelection();
        if (cmbPendaftaran.getItemCount() > 0) {
            cmbPendaftaran.setSelectedIndex(0);
        }
        spnPertemuan.setValue(1);
        txtTanggal.setText(java.time.LocalDate.now().toString());
        cmbStatus.setSelectedIndex(0);
        txtKeterangan.setText("");
        txtCari.setText("");

        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    private void tampilError(String pesan, Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, pesan + ":\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KehadiranFrame().setVisible(true));
    }
}
