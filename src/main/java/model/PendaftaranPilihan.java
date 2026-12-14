package model;

/** Item JComboBox: satu pendaftaran (peserta + kelas). toString() = teks yang tampil. */
public class PendaftaranPilihan {

    private final int id;
    private final String nim;
    private final String nama;
    private final String kelas;

    public PendaftaranPilihan(int id, String nim, String nama, String kelas) {
        this.id = id;
        this.nim = nim;
        this.nama = nama;
        this.kelas = kelas;
    }

    public int getId() { return id; }

    @Override
    public String toString() {
        return nim + " - " + nama + " | " + kelas;
    }
}
