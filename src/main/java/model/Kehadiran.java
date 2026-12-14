package model;

import java.sql.Date;

/** Satu catatan kehadiran peserta pada satu pertemuan kelas. */
public class Kehadiran {

    private int id;
    private int idPendaftaran;
    private int pertemuan;
    private Date tanggal;
    private String status;
    private String keterangan;

    // Hanya terisi saat dibaca dari JOIN (untuk ditampilkan di tabel)
    private String nim;
    private String namaPeserta;
    private String namaKelas;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdPendaftaran() { return idPendaftaran; }
    public void setIdPendaftaran(int idPendaftaran) { this.idPendaftaran = idPendaftaran; }
    public int getPertemuan() { return pertemuan; }
    public void setPertemuan(int pertemuan) { this.pertemuan = pertemuan; }
    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }
    public String getNamaPeserta() { return namaPeserta; }
    public void setNamaPeserta(String namaPeserta) { this.namaPeserta = namaPeserta; }
    public String getNamaKelas() { return namaKelas; }
    public void setNamaKelas(String namaKelas) { this.namaKelas = namaKelas; }
}
