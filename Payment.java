public class Payment {
    private Booking booking;
    private String metode;
    public Payment(Booking booking, String metode) {
        this.booking = booking;
        this.metode = metode;
    }
    public Booking getBooking() { 
        return booking; 
    }
    public String getMetode() { 
        return metode; 
    }
    public void processPayment() {
        booking.setStatus("Booked"); 
        System.out.println("Pembayaran berhasil dengan metode: " + metode);
    }
}
