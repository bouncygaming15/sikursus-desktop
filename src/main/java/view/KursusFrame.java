package view;

import dao.KursusDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.DataKursus;
import report.LaporanService;
import util.UiKit;

/** Master Kursus: CRUD + pencarian. SQL ada di KursusDAO. */
public class KursusFrame extends JFrame {

    private final KursusDAO dao = new KursusDAO();

    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbLevel = new JComboBox<>(
            new String[]{"BASIC", "INTERMEDIATE", "ADVANCED"});
    private final JTextField txtBiaya = new JTextField();

    private final JButton btnSimpan = UiKit.buatTombol("Simpan", UiKit.BIRU_MUDA);
    private final JButton btnUbah = UiKit.buatTombol("Ubah", UiKit.BIRU);
    private final JButton btnHapus = UiKit.buatTombol("Hapus", UiKit.MERAH);
    private final JButton btnReset = UiKit.buatTombol("Reset", UiKit.ABU);
    private final JButton btnCetakSemua = UiKit.buatTombol("Cetak Semua", UiKit.HIJAU);

    private final JTextField txtCari = new JTextField(18);
    private final JButton btnCari = UiKit.buatTombol("Cari", UiKit.BIRU);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Kode", "Nama Kursus", "Level", "Biaya"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        // Tipe kolom agar sorting angka/tanggal benar (bukan urutan teks)
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 0:
                    return Integer.class;
                case 4:
                    return java.math.BigDecimal.class;
                default:
                    return String.class;
            }
        }
    };
    private final JTable tabel = new JTable(model);

    private int selectedId = -1;

    public KursusFrame() {
        setTitle("Master Kursus - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(UiKit.buatHeader("Master Kursus"), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        isi.add(buatPanelForm(), BorderLayout.NORTH);
        isi.add(buatPanelData(), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        cmbLevel.setEditable(false); // level di database berupa ENUM: BASIC / INTERMEDIATE / ADVANCED
        pasangEvent();
        resetForm();
        muatTabel();
    }

    private JPanel buatPanelForm() {
        JPanel panel = UiKit.buatPanelForm("Form Kursus");
        GridBagConstraints g = UiKit.buatConstraints();
        UiKit.tambahBaris(panel, g, 0, "Kode Kursus", txtKode);
        UiKit.tambahBaris(panel, g, 1, "Nama Kursus", txtNama);
        UiKit.tambahBaris(panel, g, 2, "Level", cmbLevel);
        UiKit.tambahBaris(panel, g, 3, "Biaya (Rp)", txtBiaya);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnReset);
        tombol.add(btnCetakSemua);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; g.weightx = 1;
        panel.add(tombol, g);
        return panel;
    }

    private JPanel buatPanelData() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Data Kursus"));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filter.add(new JLabel("Cari (kode / nama / level)"));
        filter.add(txtCari);
        filter.add(btnCari);
        panel.add(filter, BorderLayout.NORTH);

        tabel.setRowHeight(24);
        UiKit.aktifkanSorting(tabel);   // klik header kolom untuk mengurutkan
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setFont(tabel.getTableHeader().getFont().deriveFont(Font.BOLD));

        final DecimalFormat fmt = new DecimalFormat("#,##0");
        DefaultTableCellRenderer rupiah = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof BigDecimal) {
                    setText(fmt.format(value));
                } else {
                    super.setValue(value);
                }
            }
        };
        rupiah.setHorizontalAlignment(SwingConstants.RIGHT);
        tabel.getColumnModel().getColumn(4).setCellRenderer(rupiah);

        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        tabel.getColumnModel().getColumn(0).setCellRenderer(tengah);

        int[] lebar = {50, 100, 320, 120, 120};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        return panel;
    }

    private void pasangEvent() {
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());
        btnCetakSemua.addActionListener(e -> LaporanService.cetakSemuaKursus());
        btnCari.addActionListener(e -> muatTabel());
        txtCari.addActionListener(e -> muatTabel());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
    }

    // ================= DATA =================

    private void muatTabel() {
        model.setRowCount(0);
        try {
            List<DataKursus> list = dao.findAll(txtCari.getText());
            for (DataKursus k : list) {
                model.addRow(new Object[]{k.getId(), k.getKode(), k.getNama(),
                    k.getLevel(), k.getBiaya()});
            }
        } catch (Exception ex) {
            tampilError("Gagal memuat data kursus", ex);
        }
    }

    private void simpan() {
        DataKursus k = bacaForm(-1);
        if (k == null) {
            return;
        }
        try {
            dao.insert(k);
            JOptionPane.showMessageDialog(this, "Data kursus berhasil disimpan.");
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
        DataKursus k = bacaForm(selectedId);
        if (k == null) {
            return;
        }
        k.setId(selectedId);
        try {
            dao.update(k);
            JOptionPane.showMessageDialog(this, "Data kursus berhasil diubah.");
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
                "Hapus kursus ID " + selectedId + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (pilih != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(selectedId);
            JOptionPane.showMessageDialog(this, "Data kursus berhasil dihapus.");
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            if (UiKit.isConstraintError(ex)) {
                JOptionPane.showMessageDialog(this,
                        "Kursus tidak dapat dihapus karena masih dipakai oleh data Kelas.",
                        "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
            } else {
                tampilError("Gagal menghapus data", ex);
            }
        }
    }

    // ================= BANTUAN FORM =================

    private DataKursus bacaForm(int excludeId) {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        Object lv = cmbLevel.getSelectedItem();
        String level = lv == null ? "" : lv.toString().trim();

        if (kode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode kursus wajib diisi.");
            return null;
        }
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kursus wajib diisi.");
            return null;
        }
        if (level.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Level kursus wajib diisi.");
            return null;
        }
        BigDecimal biaya;
        try {
            biaya = new BigDecimal(txtBiaya.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Biaya harus berupa angka.");
            return null;
        }
        if (biaya.signum() < 0) {
            JOptionPane.showMessageDialog(this, "Biaya tidak boleh negatif.");
            return null;
        }
        try {
            if (dao.existsKode(kode, excludeId)) {
                JOptionPane.showMessageDialog(this,
                        "Kode kursus \"" + kode + "\" sudah dipakai.",
                        "Data Ganda", JOptionPane.WARNING_MESSAGE);
                return null;
            }
        } catch (Exception ex) {
            tampilError("Gagal memeriksa kode kursus", ex);
            return null;
        }
        DataKursus k = new DataKursus();
        k.setKode(kode);
        k.setNama(nama);
        k.setLevel(level);
        k.setBiaya(biaya);
        return k;
    }

    private void isiFormDariTabel() {
        int row = UiKit.barisModel(tabel);
        if (row == -1) {
            return;
        }
        selectedId = (Integer) model.getValueAt(row, 0);
        txtKode.setText(model.getValueAt(row, 1).toString());
        txtNama.setText(model.getValueAt(row, 2).toString());
        cmbLevel.setSelectedItem(model.getValueAt(row, 3));
        txtBiaya.setText(((BigDecimal) model.getValueAt(row, 4))
                .stripTrailingZeros().toPlainString());
        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void resetForm() {
        selectedId = -1;
        tabel.clearSelection();
        txtKode.setText("");
        txtNama.setText("");
        cmbLevel.setSelectedIndex(0);
        txtBiaya.setText("");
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
        SwingUtilities.invokeLater(() -> new KursusFrame().setVisible(true));
    }
}
