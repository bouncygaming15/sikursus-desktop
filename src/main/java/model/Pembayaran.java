package model;

import java.math.BigDecimal;
import java.sql.Date;

/** Satu baris transaksi pembayaran (beserta nama peserta dan kelas untuk tampilan tabel). */
public class Pembayaran {

    private int id;
    private int idPendaftaran;
    private String namaPeserta;
    private String namaKelas;
    private Date tanggalBayar;
    private BigDecimal nominal;
    private String metode;
    private String status;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdPendaftaran() { return idPendaftaran; }
    public void setIdPendaftaran(int idPendaftaran) { this.idPendaftaran = idPendaftaran; }
    public String getNamaPeserta() { return namaPeserta; }
    public void setNamaPeserta(String namaPeserta) { this.namaPeserta = namaPeserta; }
    public String getNamaKelas() { return namaKelas; }
    public void setNamaKelas(String namaKelas) { this.namaKelas = namaKelas; }
    public Date getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(Date tanggalBayar) { this.tanggalBayar = tanggalBayar; }
    public BigDecimal getNominal() { return nominal; }
    public void setNominal(BigDecimal nominal) { this.nominal = nominal; }
    public String getMetode() { return metode; }
    public void setMetode(String metode) { this.metode = metode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
