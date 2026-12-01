package model;

/** Data profil user yang sedang login (tabel users). */
public class Profil {

    private int idUser;
    private String username;
    private String role;
    private boolean aktif;
    private String namaLengkap;
    private String email;
    private String noHp;
    private String foto; // path relatif file foto, boleh null

    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
}