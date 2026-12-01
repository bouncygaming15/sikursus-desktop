package view;

import dao.ProfilDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.Profil;
import javax.swing.JCheckBox;

/**
 * Halaman "Profil Saya". Data diambil dari user yang sedang login (idUser),
 * bukan dipilih dari tabel.
 */
public class ProfilFrame extends JFrame {

    private static final String FOLDER_FOTO = "foto_profil";

    private final ProfilDAO dao = new ProfilDAO();
    private final int idUser;
    private Profil profil;
    private String fotoPath; // path foto yang akan disimpan

    // info akun (read only)
    private final JLabel lblUsername = new JLabel();
    private final JLabel lblRole = new JLabel();
    private final JLabel lblStatus = new JLabel();

    // foto
    private final JLabel lblFoto = new JLabel("Belum ada foto", SwingConstants.CENTER);
    private final JButton btnPilihFoto = new JButton("Pilih Foto");

    // form profil
    private final JTextField txtNama = new JTextField(22);
    private final JTextField txtEmail = new JTextField(22);
    private final JTextField txtNoHp = new JTextField(22);
    private final JButton btnSimpanProfil = new JButton("Simpan Perubahan");

    // form password
    private final JPasswordField txtLama = new JPasswordField(22);
    private final JPasswordField txtBaru = new JPasswordField(22);
    private final JPasswordField txtKonfirmasi = new JPasswordField(22);
    private final JCheckBox chkTampil = new JCheckBox("Tampilkan password");
    private final JButton btnGantiPassword = new JButton("Ganti Password");

    public ProfilFrame(int idUser) {
        this.idUser = idUser;

        setTitle("Profil Saya - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(720, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel atas = new JPanel(new BorderLayout(12, 0));
        atas.add(buatPanelFoto(), BorderLayout.WEST);
        atas.add(buatPanelProfil(), BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);
        add(buatPanelPassword(), BorderLayout.CENTER);

        btnPilihFoto.addActionListener(e -> pilihFoto());
        btnSimpanProfil.addActionListener(e -> simpanProfil());
        btnGantiPassword.addActionListener(e -> gantiPassword());
        chkTampil.addActionListener(e -> tampilkanPassword(chkTampil.isSelected()));

        muatProfil();
    }

    // ================= TAMPILAN =================

    private JPanel buatPanelFoto() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createTitledBorder("Foto Profil"));
        lblFoto.setPreferredSize(new Dimension(150, 150));
        lblFoto.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        p.add(lblFoto, BorderLayout.CENTER);
        p.add(btnPilihFoto, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buatPanelProfil() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Data Profil"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        baris(p, g, 0, "Username", lblUsername);
        baris(p, g, 1, "Role", lblRole);
        baris(p, g, 2, "Status Akun", lblStatus);
        baris(p, g, 3, "Nama Lengkap", txtNama);
        baris(p, g, 4, "Email", txtEmail);
        baris(p, g, 5, "No. HP", txtNoHp);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tombol.add(btnSimpanProfil);
        g.gridx = 1; g.gridy = 6; g.weightx = 1;
        p.add(tombol, g);
        return p;
    }

        private JPanel buatPanelPassword() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Ganti Password"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.NORTHWEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        baris(p, g, 0, "Password Lama", txtLama);
        baris(p, g, 1, "Password Baru", txtBaru);
        baris(p, g, 2, "Konfirmasi Password Baru", txtKonfirmasi);

        // checkbox tampilkan password
        g.gridx = 1; g.gridy = 3; g.weightx = 1; g.weighty = 0;
        p.add(chkTampil, g);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tombol.add(btnGantiPassword);
        g.gridx = 1; g.gridy = 4; g.weightx = 1; g.weighty = 1;
        p.add(tombol, g);
        return p;
    }

    private void baris(JPanel p, GridBagConstraints g, int y, String label,
            java.awt.Component isi) {
        g.gridx = 0; g.gridy = y; g.weightx = 0; g.weighty = 0;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        p.add(isi, g);
    }

    // ================= DATA =================

    private void muatProfil() {
        try {
            profil = dao.cariById(idUser);
            if (profil == null) {
                JOptionPane.showMessageDialog(this, "Data user tidak ditemukan.");
                dispose();
                return;
            }
            lblUsername.setText(profil.getUsername());
            lblRole.setText(profil.getRole());
            lblStatus.setText(profil.isAktif() ? "AKTIF" : "NON-AKTIF");
            txtNama.setText(nvl(profil.getNamaLengkap()));
            txtEmail.setText(nvl(profil.getEmail()));
            txtNoHp.setText(nvl(profil.getNoHp()));
            fotoPath = profil.getFoto();
            tampilkanFoto(fotoPath);
        } catch (Exception ex) {
            tampilError("Gagal memuat profil", ex);
        }
    }

    private void simpanProfil() {
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String hp = txtNoHp.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama lengkap wajib diisi.");
            return;
        }
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            JOptionPane.showMessageDialog(this, "Format email tidak valid.");
            return;
        }
        if (!hp.isEmpty() && !hp.matches("^[0-9]{8,15}$")) {
            JOptionPane.showMessageDialog(this,
                    "No. HP harus berupa angka 8-15 digit.");
            return;
        }

        profil.setNamaLengkap(nama);
        profil.setEmail(email.isEmpty() ? null : email);
        profil.setNoHp(hp.isEmpty() ? null : hp);
        profil.setFoto(fotoPath);

        try {
            if (dao.updateProfil(profil)) {
                JOptionPane.showMessageDialog(this, "Profil berhasil diperbarui.");
                muatProfil(); // tampilkan ulang dari database
            } else {
                JOptionPane.showMessageDialog(this, "Profil tidak berubah.");
            }
        } catch (Exception ex) {
            tampilError("Gagal menyimpan profil", ex);
        }
    }

    private void gantiPassword() {
        String lama = new String(txtLama.getPassword());
        String baru = new String(txtBaru.getPassword());
        String konf = new String(txtKonfirmasi.getPassword());

        try {
            String pesan = dao.gantiPassword(idUser, lama, baru, konf);
            if (pesan != null) {
                JOptionPane.showMessageDialog(this, pesan, "Ganti Password",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            txtLama.setText("");
            txtBaru.setText("");
            txtKonfirmasi.setText("");
            JOptionPane.showMessageDialog(this,
                    "Password berhasil diganti.\nGunakan password baru saat login berikutnya.");
        } catch (Exception ex) {
            tampilError("Gagal mengganti password", ex);
        }
        
    }
        private void tampilkanPassword(boolean tampil) {
        char sembunyi = '\u2022'; // karakter bulat
        char echo = tampil ? (char) 0 : sembunyi;
        txtLama.setEchoChar(echo);
        txtBaru.setEchoChar(echo);
        txtKonfirmasi.setEchoChar(echo);
    }

    // ================= FOTO =================

    private void pilihFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter(
                "Gambar (jpg, jpeg, png)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File sumber = fc.getSelectedFile();
        if (sumber.length() > 2L * 1024 * 1024) {
            JOptionPane.showMessageDialog(this, "Ukuran foto maksimal 2 MB.");
            return;
        }
        try {
            String nama = sumber.getName().toLowerCase();
            String ext = nama.substring(nama.lastIndexOf('.'));
            Path folder = new File(FOLDER_FOTO).toPath();
            Files.createDirectories(folder);
            Path tujuan = folder.resolve("user_" + idUser + ext);
            Files.copy(sumber.toPath(), tujuan, StandardCopyOption.REPLACE_EXISTING);

            fotoPath = FOLDER_FOTO + "/user_" + idUser + ext;
            tampilkanFoto(fotoPath);
            JOptionPane.showMessageDialog(this,
                    "Foto dipilih. Klik \"Simpan Perubahan\" untuk menyimpan.");
        } catch (Exception ex) {
            tampilError("Gagal memuat foto", ex);
        }
    }

    private void tampilkanFoto(String path) {
        if (path == null || path.isEmpty() || !new File(path).exists()) {
            lblFoto.setIcon(null);
            lblFoto.setText("Belum ada foto");
            return;
        }
        // baca ulang dari file agar tidak memakai cache
        ImageIcon asli = new ImageIcon(new ImageIcon(path).getImage());
        Image kecil = asli.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
        lblFoto.setText("");
        lblFoto.setIcon(new ImageIcon(kecil));
    }

    // ================= BANTUAN =================

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    private void tampilError(String pesan, Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, pesan + ":\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
        // Uji mandiri (boleh dihapus nanti)
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(
            () -> new ProfilFrame(2).setVisible(true)); // 2 = id_user operator
    }
}