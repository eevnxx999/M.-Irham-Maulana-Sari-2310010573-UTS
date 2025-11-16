package model;

public class Agenda {

    private int id;
    private String namaAgenda;
    private String deskripsi;
    private String tanggalAgenda;
    private String waktuAgenda;   // gabungan jam + menit
    private String prioritas;
    private String status;

    public Agenda(int id, String namaAgenda, String deskripsi,
                  String tanggalAgenda, String waktuAgenda,
                  String prioritas, String status) {

        this.id = id;
        this.namaAgenda = namaAgenda;
        this.deskripsi = deskripsi;
        this.tanggalAgenda = tanggalAgenda;
        this.waktuAgenda = waktuAgenda;
        this.prioritas = prioritas;
        this.status = status;
    }

    // =======================
    // Getter & Setter
    // =======================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaAgenda() {
        return namaAgenda;
    }

    public void setNamaAgenda(String namaAgenda) {
        this.namaAgenda = namaAgenda;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getTanggalAgenda() {
        return tanggalAgenda;
    }

    public void setTanggalAgenda(String tanggalAgenda) {
        this.tanggalAgenda = tanggalAgenda;
    }

    public String getWaktuAgenda() {
        return waktuAgenda;
    }

    public void setWaktuAgenda(String waktuAgenda) {
        this.waktuAgenda = waktuAgenda;
    }

    public String getPrioritas() {
        return prioritas;
    }

    public void setPrioritas(String prioritas) {
        this.prioritas = prioritas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
