package view;

import dao.PendaftaranDAO;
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
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.DataPendaftaran;
import model.ItemPilihan;
import report.LaporanService;
import report.ReportService;
import util.UiKit;

/** Transaksi Pendaftaran: peserta mendaftar ke kelas (simpan/ubah/hapus), cetak terpilih & cetak semua. */
public class PendaftaranFrame extends JFrame {

    private static final String[] STATUS = {"DAFTAR", "AKTIF", "SELESAI", "BATAL"};

    private final PendaftaranDAO dao = new PendaftaranDAO();

    private final JComboBox<ItemPilihan> cmbPeserta = new JComboBox<>();
    private final JComboBox<ItemPilihan> cmbKelas = new JComboBox<>();
    private final JSpinner spTanggal = new JSpinner(new SpinnerDateModel());
    private final JComboBox<String> cmbStatus = new JComboBox<>(STATUS);

    private final JButton btnSimpan = UiKit.buatTombol("Simpan", UiKit.BIRU_MUDA);
    private final JButton btnUbah = UiKit.buatTombol("Ubah", UiKit.BIRU);
    private final JButton btnHapus = UiKit.buatTombol("Hapus", UiKit.MERAH);
    private final JButton btnReset = UiKit.buatTombol("Reset", UiKit.ABU);
    private final JButton btnCetakTerpilih = UiKit.buatTombol("Cetak Terpilih", UiKit.BIRU);
    private final JButton btnCetakSemua = UiKit.buatTombol("Cetak Semua", UiKit.HIJAU);

    private final JTextField txtCari = new JTextField(18);
    private final JButton btnCari = UiKit.buatTombol("Cari", UiKit.BIRU);
    private final JLabel lblJumlah = new JLabel("Total: 0 pendaftaran");

    // Kolom 6 & 7 (id peserta / id kelas) disimpan di model tetapi disembunyikan dari tampilan
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "NIM", "Peserta", "Kelas", "Kursus", "Tanggal", "Status",
                "id_peserta", "id_kelas"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        // Tipe kolom agar sorting angka/tanggal benar (bukan urutan teks)
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 0:
                case 7:
                case 8:
                    return Integer.class;
                case 5:
                    return java.util.Date.class;
                default:
                    return String.class;
            }
        }
    };
    private final JTable tabel = new JTable(model);

    private int selectedId = -1;

    public PendaftaranFrame() {
        setTitle("Transaksi Pendaftaran - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(UiKit.buatHeader("Transaksi Pendaftaran Kursus"), BorderLayout.NORTH);

        spTanggal.setEditor(new JSpinner.DateEditor(spTanggal, "yyyy-MM-dd"));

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
        JPanel panel = UiKit.buatPanelForm("Form Pendaftaran");
        GridBagConstraints g = UiKit.buatConstraints();
        UiKit.tambahBaris(panel, g, 0, "Peserta", cmbPeserta);
        UiKit.tambahBaris(panel, g, 1, "Kelas", cmbKelas);
        UiKit.tambahBaris(panel, g, 2, "Tanggal Daftar", spTanggal);
        UiKit.tambahBaris(panel, g, 3, "Status", cmbStatus);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnReset);
        tombol.add(btnCetakTerpilih);
        tombol.add(btnCetakSemua);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; g.weightx = 1;
        panel.add(tombol, g);
        return panel;
    }

    private JPanel buatPanelData() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Data Pendaftaran"));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filter.add(new JLabel("Cari (NIM / peserta / kelas / kursus / status)"));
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
        int[] lebar = {40, 80, 170, 110, 220, 90, 80};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tabel.getColumnModel().getColumn(0).setCellRenderer(tengah);
        tabel.getColumnModel().getColumn(5).setCellRenderer(tengah);
        tabel.getColumnModel().getColumn(6).setCellRenderer(tengah);
        // sembunyikan kolom id_peserta & id_kelas (data tetap ada di model)
        tabel.removeColumn(tabel.getColumnModel().getColumn(8));
        tabel.removeColumn(tabel.getColumnModel().getColumn(7));

        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);

        lblJumlah.setFont(lblJumlah.getFont().deriveFont(Font.BOLD));
        lblJumlah.setBorder(BorderFactory.createEmptyBorder(2, 6, 4, 6));
        panel.add(lblJumlah, BorderLayout.SOUTH);
        return panel;
    }

    private void pasangEvent() {
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());
        btnCetakTerpilih.addActionListener(e -> cetakTerpilih());
        btnCetakSemua.addActionListener(e -> LaporanService.cetakSemuaPendaftaran());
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
        cmbPeserta.removeAllItems();
        cmbKelas.removeAllItems();
        try {
            for (ItemPilihan o : dao.findPesertaOpsi()) {
                cmbPeserta.addItem(o);
            }
            for (ItemPilihan o : dao.findKelasOpsi()) {
                cmbKelas.addItem(o);
            }
        } catch (Exception ex) {
            tampilError("Gagal memuat pilihan peserta / kelas", ex);
        }
    }

    private void muatTabel() {
        model.setRowCount(0);
        try {
            List<DataPendaftaran> list = dao.findAll(txtCari.getText());
            for (DataPendaftaran d : list) {
                model.addRow(new Object[]{d.getId(), d.getNim(), d.getNamaPeserta(),
                    d.getNamaKelas(), d.getNamaKursus(), d.getTanggalDaftar(), d.getStatus(),
                    d.getIdPeserta(), d.getIdKelas()});
            }
        } catch (Exception ex) {
            tampilError("Gagal memuat data pendaftaran", ex);
        }
        lblJumlah.setText("Total: " + model.getRowCount() + " pendaftaran");
    }

    private void simpan() {
        DataPendaftaran d = bacaForm(-1);
        if (d == null) {
            return;
        }
        try {
            dao.insert(d);
            JOptionPane.showMessageDialog(this, "Pendaftaran berhasil disimpan.");
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            tampilError("Gagal menyimpan pendaftaran", ex);
        }
    }

    private void ubah() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }
        DataPendaftaran d = bacaForm(selectedId);
        if (d == null) {
            return;
        }
        d.setId(selectedId);
        try {
            dao.update(d);
            JOptionPane.showMessageDialog(this, "Pendaftaran berhasil diubah.");
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            tampilError("Gagal mengubah pendaftaran", ex);
        }
    }

    private void hapus() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }
        int pilih = JOptionPane.showConfirmDialog(this,
                "Hapus pendaftaran ID " + selectedId + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (pilih != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(selectedId);
            JOptionPane.showMessageDialog(this, "Pendaftaran berhasil dihapus.");
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            if (UiKit.isConstraintError(ex)) {
                JOptionPane.showMessageDialog(this,
                        "Pendaftaran tidak dapat dihapus karena sudah dipakai oleh data Pembayaran.\n"
                        + "Ubah statusnya menjadi BATAL sebagai gantinya.",
                        "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
            } else {
                tampilError("Gagal menghapus pendaftaran", ex);
            }
        }
    }

    private void cetakTerpilih() {
        int row = UiKit.barisModel(tabel);
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih satu baris pendaftaran terlebih dahulu.");
            return;
        }
        ReportService.cetakPendaftaran((Integer) model.getValueAt(row, 0));
    }

    // ================= BANTUAN FORM =================

    /** Membaca & memvalidasi form; excludeId = id yang sedang diubah (-1 bila data baru). */
    private DataPendaftaran bacaForm(int excludeId) {
        ItemPilihan peserta = (ItemPilihan) cmbPeserta.getSelectedItem();
        ItemPilihan kelas = (ItemPilihan) cmbKelas.getSelectedItem();
        if (peserta == null) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada data Peserta. Isi Master Peserta terlebih dahulu.");
            return null;
        }
        if (kelas == null) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada data Kelas. Isi Master Kelas terlebih dahulu.");
            return null;
        }
        try {
            if (dao.sudahTerdaftar(peserta.getId(), kelas.getId(), excludeId)) {
                JOptionPane.showMessageDialog(this,
                        "Peserta tersebut sudah terdaftar pada kelas yang sama.",
                        "Data Ganda", JOptionPane.WARNING_MESSAGE);
                return null;
            }
        } catch (Exception ex) {
            tampilError("Gagal memeriksa data pendaftaran", ex);
            return null;
        }
        DataPendaftaran d = new DataPendaftaran();
        d.setIdPeserta(peserta.getId());
        d.setIdKelas(kelas.getId());
        d.setTanggalDaftar(new java.sql.Date(((Date) spTanggal.getValue()).getTime()));
        d.setStatus((String) cmbStatus.getSelectedItem());
        return d;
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
        pilihItem(cmbPeserta, (Integer) model.getValueAt(row, 7));
        pilihItem(cmbKelas, (Integer) model.getValueAt(row, 8));
        Object tgl = model.getValueAt(row, 5);
        if (tgl instanceof Date) {
            spTanggal.setValue((Date) tgl);
        }
        Object st = model.getValueAt(row, 6);
        if (st != null) {
            cmbStatus.setSelectedItem(st.toString());
        }
        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void resetForm() {
        selectedId = -1;
        tabel.clearSelection();
        if (cmbPeserta.getItemCount() > 0) {
            cmbPeserta.setSelectedIndex(0);
        }
        if (cmbKelas.getItemCount() > 0) {
            cmbKelas.setSelectedIndex(0);
        }
        spTanggal.setValue(new Date());
        cmbStatus.setSelectedIndex(0);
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
        SwingUtilities.invokeLater(() -> new PendaftaranFrame().setVisible(true));
    }
}
