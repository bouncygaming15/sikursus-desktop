package model;

import java.sql.Date;

/** Baris transaksi pendaftaran (hasil JOIN peserta, kelas, kursus, instruktur). */
public class DataPendaftaran {

    private int id;
    private int idPeserta;
    private int idKelas;
    private String nim;
    private String namaPeserta;
    private String namaKelas;
    private String namaKursus;
    private String namaInstruktur;
    private Date tanggalDaftar;
    private String status;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdPeserta() { return idPeserta; }
    public void setIdPeserta(int idPeserta) { this.idPeserta = idPeserta; }
    public int getIdKelas() { return idKelas; }
    public void setIdKelas(int idKelas) { this.idKelas = idKelas; }
    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }
    public String getNamaPeserta() { return namaPeserta; }
    public void setNamaPeserta(String namaPeserta) { this.namaPeserta = namaPeserta; }
    public String getNamaKelas() { return namaKelas; }
    public void setNamaKelas(String namaKelas) { this.namaKelas = namaKelas; }
    public String getNamaKursus() { return namaKursus; }
    public void setNamaKursus(String namaKursus) { this.namaKursus = namaKursus; }
    public String getNamaInstruktur() { return namaInstruktur; }
    public void setNamaInstruktur(String namaInstruktur) { this.namaInstruktur = namaInstruktur; }
    public Date getTanggalDaftar() { return tanggalDaftar; }
    public void setTanggalDaftar(Date tanggalDaftar) { this.tanggalDaftar = tanggalDaftar; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
