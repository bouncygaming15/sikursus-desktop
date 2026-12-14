package model;

import java.math.BigDecimal;

/** Baris tabel kursus (dengan id_kursus dari database). */
public class DataKursus {

    private int id;
    private String kode;
    private String nama;
    private String level;
    private BigDecimal biaya;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getKode() { return kode; }
    public void setKode(String kode) { this.kode = kode; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public BigDecimal getBiaya() { return biaya; }
    public void setBiaya(BigDecimal biaya) { this.biaya = biaya; }
}
