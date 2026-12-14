package view;

import dao.InstrukturDAO;
import dao.KelasDAO;
import dao.KursusDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.util.Date;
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
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.DataKelas;
import model.ItemPilihan;
import report.LaporanService;
import util.UiKit;

/** Master Kelas: CRUD + pencarian. Kelas menghubungkan satu Kursus dengan satu Instruktur. */
public class KelasFrame extends JFrame {

    private final KelasDAO dao = new KelasDAO();
    private final KursusDAO kursusDao = new KursusDAO();
    private final InstrukturDAO instrukturDao = new InstrukturDAO();

    private final JTextField txtNamaKelas = new JTextField();
    private final JComboBox<ItemPilihan> cmbKursus = new JComboBox<>();
    private final JComboBox<ItemPilihan> cmbInstruktur = new JComboBox<>();
    private final JSpinner spMulai = new JSpinner(new SpinnerDateModel());
    private final JSpinner spKapasitas = new JSpinner(new SpinnerNumberModel(20, 1, 1000, 1));

    private final JButton btnSimpan = UiKit.buatTombol("Simpan", UiKit.BIRU_MUDA);
    private final JButton btnUbah = UiKit.buatTombol("Ubah", UiKit.BIRU);
    private final JButton btnHapus = UiKit.buatTombol("Hapus", UiKit.MERAH);
    private final JButton btnReset = UiKit.buatTombol("Reset", UiKit.ABU);
    private final JButton btnCetakSemua = UiKit.buatTombol("Cetak Semua", UiKit.HIJAU);

    private final JTextField txtCari = new JTextField(18);
    private final JButton btnCari = UiKit.buatTombol("Cari", UiKit.BIRU);

    // Kolom 3 & 4 (id kursus / id instruktur) disimpan di model tetapi disembunyikan dari tampilan
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama Kelas", "Kursus", "Instruktur", "Mulai", "Kapasitas",
                "id_kursus", "id_instruktur"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        // Tipe kolom agar sorting angka/tanggal benar (bukan urutan teks)
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 0:
                case 5:
                case 6:
                case 7:
                    return Integer.class;
                case 4:
                    return java.util.Date.class;
                default:
                    return String.class;
            }
        }
    };
    private final JTable tabel = new JTable(model);

    private int selectedId = -1;

    public KelasFrame() {
        setTitle("Master Kelas - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(UiKit.buatHeader("Master Kelas"), BorderLayout.NORTH);
        spMulai.setEditor(new JSpinner.DateEditor(spMulai, "yyyy-MM-dd"));

        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        isi.add(buatPanelForm(), BorderLayout.NORTH);
        isi.add(buatPanelData(), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        pasangEvent();
        muatPilihan();
        resetForm();
        muatTabel();
    }

    private JPanel buatPanelForm() {
        JPanel panel = UiKit.buatPanelForm("Form Kelas");
        GridBagConstraints g = UiKit.buatConstraints();
        UiKit.tambahBaris(panel, g, 0, "Nama Kelas", txtNamaKelas);
        UiKit.tambahBaris(panel, g, 1, "Kursus", cmbKursus);
        UiKit.tambahBaris(panel, g, 2, "Instruktur", cmbInstruktur);
        UiKit.tambahBaris(panel, g, 3, "Tanggal Mulai", spMulai);
        UiKit.tambahBaris(panel, g, 4, "Kapasitas", spKapasitas);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnReset);
        tombol.add(btnCetakSemua);
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2; g.weightx = 1;
        panel.add(tombol, g);
        return panel;
    }

    private JPanel buatPanelData() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Data Kelas"));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filter.add(new JLabel("Cari (kelas / kursus / instruktur)"));
        filter.add(txtCari);
        filter.add(btnCari);
        panel.add(filter, BorderLayout.NORTH);

        tabel.setRowHeight(24);
        UiKit.aktifkanSorting(tabel);   // klik header kolom untuk mengurutkan
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setFont(tabel.getTableHeader().getFont().deriveFont(Font.BOLD));

        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        tabel.getColumnModel().getColumn(0).setCellRenderer(tengah);
        tabel.getColumnModel().getColumn(4).setCellRenderer(tengah);
        tabel.getColumnModel().getColumn(5).setCellRenderer(tengah);

        int[] lebar = {50, 150, 250, 200, 90, 80};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        // sembunyikan kolom id_kursus & id_instruktur (data tetap ada di model)
        tabel.removeColumn(tabel.getColumnModel().getColumn(7));
        tabel.removeColumn(tabel.getColumnModel().getColumn(6));

        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        return panel;
    }

    private void pasangEvent() {
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());
        btnCetakSemua.addActionListener(e -> LaporanService.cetakSemuaKelas());
        btnCari.addActionListener(e -> muatTabel());
        txtCari.addActionListener(e -> muatTabel());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
    }

    // ================= DATA =================

    private void muatPilihan() {
        cmbKursus.removeAllItems();
        cmbInstruktur.removeAllItems();
        try {
            for (ItemPilihan o : kursusDao.findOpsi()) {
                cmbKursus.addItem(o);
            }
            for (ItemPilihan o : instrukturDao.findOpsi()) {
                cmbInstruktur.addItem(o);
            }
        } catch (Exception ex) {
            tampilError("Gagal memuat pilihan kursus / instruktur", ex);
        }
    }

    private void muatTabel() {
        model.setRowCount(0);
        try {
            List<DataKelas> list = dao.findAll(txtCari.getText());
            for (DataKelas k : list) {
                model.addRow(new Object[]{k.getId(), k.getNamaKelas(), k.getNamaKursus(),
                    k.getNamaInstruktur(), k.getTanggalMulai(), k.getKapasitas(),
                    k.getIdKursus(), k.getIdInstruktur()});
            }
        } catch (Exception ex) {
            tampilError("Gagal memuat data kelas", ex);
        }
    }

    private void simpan() {
        DataKelas k = bacaForm();
        if (k == null) {
            return;
        }
        try {
            dao.insert(k);
            JOptionPane.showMessageDialog(this, "Data kelas berhasil disimpan.");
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
        DataKelas k = bacaForm();
        if (k == null) {
            return;
        }
        k.setId(selectedId);
        try {
            dao.update(k);
            JOptionPane.showMessageDialog(this, "Data kelas berhasil diubah.");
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
                "Hapus kelas ID " + selectedId + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (pilih != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(selectedId);
            JOptionPane.showMessageDialog(this, "Data kelas berhasil dihapus.");
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            if (UiKit.isConstraintError(ex)) {
                JOptionPane.showMessageDialog(this,
                        "Kelas tidak dapat dihapus karena masih dipakai oleh data Pendaftaran.",
                        "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
            } else {
                tampilError("Gagal menghapus data", ex);
            }
        }
    }

    // ================= BANTUAN FORM =================

    private DataKelas bacaForm() {
        String nama = txtNamaKelas.getText().trim();
        ItemPilihan kursus = (ItemPilihan) cmbKursus.getSelectedItem();
        ItemPilihan instruktur = (ItemPilihan) cmbInstruktur.getSelectedItem();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kelas wajib diisi.");
            return null;
        }
        if (kursus == null) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada data Kursus. Isi Master Kursus terlebih dahulu.");
            return null;
        }
        if (instruktur == null) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada data Instruktur. Isi Master Instruktur terlebih dahulu.");
            return null;
        }
        DataKelas k = new DataKelas();
        k.setNamaKelas(nama);
        k.setIdKursus(kursus.getId());
        k.setIdInstruktur(instruktur.getId());
        k.setTanggalMulai(new java.sql.Date(((Date) spMulai.getValue()).getTime()));
        k.setKapasitas(((Number) spKapasitas.getValue()).intValue());
        return k;
    }

    private void pilihItem(JComboBox<ItemPilihan> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void isiFormDariTabel() {
        int row = UiKit.barisModel(tabel);
        if (row == -1) {
            return;
        }
        selectedId = (Integer) model.getValueAt(row, 0);
        txtNamaKelas.setText(model.getValueAt(row, 1).toString());
        pilihItem(cmbKursus, (Integer) model.getValueAt(row, 6));
        pilihItem(cmbInstruktur, (Integer) model.getValueAt(row, 7));
        Object mulai = model.getValueAt(row, 4);
        if (mulai instanceof Date) {
            spMulai.setValue((Date) mulai);
        }
        spKapasitas.setValue(model.getValueAt(row, 5));
        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void resetForm() {
        selectedId = -1;
        tabel.clearSelection();
        txtNamaKelas.setText("");
        if (cmbKursus.getItemCount() > 0) {
            cmbKursus.setSelectedIndex(0);
        }
        if (cmbInstruktur.getItemCount() > 0) {
            cmbInstruktur.setSelectedIndex(0);
        }
        spMulai.setValue(new Date());
        spKapasitas.setValue(20);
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
        SwingUtilities.invokeLater(() -> new KelasFrame().setVisible(true));
    }
}
