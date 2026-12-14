package model;

/** Baris tabel kelas, beserta nama kursus & instruktur hasil JOIN. */
public class DataKelas {

    private int id;
    private String namaKelas;
    private int idKursus;
    private int idInstruktur;
    private String namaKursus;
    private String namaInstruktur;
    private java.sql.Date tanggalMulai;
    private int kapasitas = 20;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNamaKelas() { return namaKelas; }
    public void setNamaKelas(String namaKelas) { this.namaKelas = namaKelas; }
    public int getIdKursus() { return idKursus; }
    public void setIdKursus(int idKursus) { this.idKursus = idKursus; }
    public int getIdInstruktur() { return idInstruktur; }
    public void setIdInstruktur(int idInstruktur) { this.idInstruktur = idInstruktur; }
    public String getNamaKursus() { return namaKursus; }
    public void setNamaKursus(String namaKursus) { this.namaKursus = namaKursus; }
    public String getNamaInstruktur() { return namaInstruktur; }
    public void setNamaInstruktur(String namaInstruktur) { this.namaInstruktur = namaInstruktur; }
    public java.sql.Date getTanggalMulai() { return tanggalMulai; }
    public void setTanggalMulai(java.sql.Date tanggalMulai) { this.tanggalMulai = tanggalMulai; }
    public int getKapasitas() { return kapasitas; }
    public void setKapasitas(int kapasitas) { this.kapasitas = kapasitas; }
}
