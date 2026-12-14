package model;

/** Baris tabel instruktur (dengan id_instruktur dari database). */
public class DataInstruktur {

    private int id;
    private String nama;
    private String noHp;
    private String keahlian;
    private String email;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }
    public String getKeahlian() { return keahlian; }
    public void setKeahlian(String keahlian) { this.keahlian = keahlian; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
