package view;

import dao.InstrukturDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import model.DataInstruktur;
import report.LaporanService;
import util.UiKit;

/** Master Instruktur: CRUD + pencarian. SQL ada di InstrukturDAO. */
public class InstrukturFrame extends JFrame {

    private final InstrukturDAO dao = new InstrukturDAO();

    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtKeahlian = new JTextField();
    private final JTextField txtEmail = new JTextField();

    private final JButton btnSimpan = UiKit.buatTombol("Simpan", UiKit.BIRU_MUDA);
    private final JButton btnUbah = UiKit.buatTombol("Ubah", UiKit.BIRU);
    private final JButton btnHapus = UiKit.buatTombol("Hapus", UiKit.MERAH);
    private final JButton btnReset = UiKit.buatTombol("Reset", UiKit.ABU);
    private final JButton btnCetakSemua = UiKit.buatTombol("Cetak Semua", UiKit.HIJAU);

    private final JTextField txtCari = new JTextField(18);
    private final JButton btnCari = UiKit.buatTombol("Cari", UiKit.BIRU);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama", "No. HP", "Keahlian", "Email"}, 0) {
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
                default:
                    return String.class;
            }
        }
    };
    private final JTable tabel = new JTable(model);

    private int selectedId = -1;

    public InstrukturFrame() {
        setTitle("Master Instruktur - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(UiKit.buatHeader("Master Instruktur"), BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        isi.add(buatPanelForm(), BorderLayout.NORTH);
        isi.add(buatPanelData(), BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        pasangEvent();
        resetForm();
        muatTabel();
    }

    private JPanel buatPanelForm() {
        JPanel panel = UiKit.buatPanelForm("Form Instruktur");
        GridBagConstraints g = UiKit.buatConstraints();
        UiKit.tambahBaris(panel, g, 0, "Nama", txtNama);
        UiKit.tambahBaris(panel, g, 1, "No. HP", txtNoHp);
        UiKit.tambahBaris(panel, g, 2, "Keahlian", txtKeahlian);
        UiKit.tambahBaris(panel, g, 3, "Email", txtEmail);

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
        panel.setBorder(BorderFactory.createTitledBorder("Data Instruktur"));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filter.add(new JLabel("Cari (nama / no. HP / keahlian / email)"));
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

        int[] lebar = {50, 200, 130, 200, 220};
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
        btnCetakSemua.addActionListener(e -> LaporanService.cetakSemuaInstruktur());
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
            List<DataInstruktur> list = dao.findAll(txtCari.getText());
            for (DataInstruktur i : list) {
                model.addRow(new Object[]{i.getId(), i.getNama(),
                    i.getNoHp() == null ? "" : i.getNoHp(), i.getKeahlian(),
                    i.getEmail() == null ? "" : i.getEmail()});
            }
        } catch (Exception ex) {
            tampilError("Gagal memuat data instruktur", ex);
        }
    }

    private void simpan() {
        DataInstruktur i = bacaForm();
        if (i == null) {
            return;
        }
        try {
            dao.insert(i);
            JOptionPane.showMessageDialog(this, "Data instruktur berhasil disimpan.");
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
        DataInstruktur i = bacaForm();
        if (i == null) {
            return;
        }
        i.setId(selectedId);
        try {
            dao.update(i);
            JOptionPane.showMessageDialog(this, "Data instruktur berhasil diubah.");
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
                "Hapus instruktur ID " + selectedId + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (pilih != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(selectedId);
            JOptionPane.showMessageDialog(this, "Data instruktur berhasil dihapus.");
            muatTabel();
            resetForm();
        } catch (Exception ex) {
            if (UiKit.isConstraintError(ex)) {
                JOptionPane.showMessageDialog(this,
                        "Instruktur tidak dapat dihapus karena masih mengajar di Kelas.",
                        "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
            } else {
                tampilError("Gagal menghapus data", ex);
            }
        }
    }

    // ================= BANTUAN FORM =================

    private DataInstruktur bacaForm() {
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String keahlian = txtKeahlian.getText().trim();
        String email = txtEmail.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama instruktur wajib diisi.");
            return null;
        }
        if (keahlian.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keahlian wajib diisi.");
            return null;
        }
        if (!noHp.isEmpty() && !noHp.matches("[0-9+\\- ]{8,15}")) {
            JOptionPane.showMessageDialog(this,
                    "No. HP hanya boleh berisi angka (8-15 karakter), contoh 081234567890.");
            return null;
        }
        if (!email.isEmpty() && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            JOptionPane.showMessageDialog(this, "Format email tidak valid, contoh nama@example.com.");
            return null;
        }
        DataInstruktur i = new DataInstruktur();
        i.setNama(nama);
        i.setEmail(email.isEmpty() ? null : email);
        i.setNoHp(noHp.isEmpty() ? null : noHp);
        i.setKeahlian(keahlian);
        return i;
    }

    private void isiFormDariTabel() {
        int row = UiKit.barisModel(tabel);
        if (row == -1) {
            return;
        }
        selectedId = (Integer) model.getValueAt(row, 0);
        txtNama.setText(model.getValueAt(row, 1).toString());
        txtNoHp.setText(model.getValueAt(row, 2).toString());
        txtKeahlian.setText(model.getValueAt(row, 3).toString());
        txtEmail.setText(model.getValueAt(row, 4).toString());
        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void resetForm() {
        selectedId = -1;
        tabel.clearSelection();
        txtNama.setText("");
        txtNoHp.setText("");
        txtKeahlian.setText("");
        txtEmail.setText("");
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
        SwingUtilities.invokeLater(() -> new InstrukturFrame().setVisible(true));
    }
}
