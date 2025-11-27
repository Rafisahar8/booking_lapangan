public class User {
    private String nama;
    private String email;
    public User(String nama, String email) {
        this.nama = nama;
        this.email = email;
    }
    public String getNama() {
        return nama;
    }
    public String getEmail() {
        return email;
    }
    public Booking buatBooking(Lapangan lapangan, java.time.LocalDate tanggal, String jamAwal, String jamAkhir, double harga) {
        return new Booking(this, lapangan, tanggal, jamAwal, jamAkhir, harga);
    }
}