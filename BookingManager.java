import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingManager {

    private List<Booking> bookings = new ArrayList<>();

    public List<Booking> getAllBookings() {
        return bookings; 
    }

    public void addBooking(Booking booking) {
        bookings.add(booking); 
    }

    public void cancelBooking(User user, Booking booking) {
        bookings.remove(booking); 
    }

    public boolean isAvailable(Lapangan lapangan, LocalDate tanggal, String jamAwal, String jamAkhir) {

        for (Booking b : bookings) {

            if (b.getLapangan().getNama().equals(lapangan.getNama()) && 
                b.getTanggal().equals(tanggal)) {

                int startNew = Integer.parseInt(jamAwal.replace(":00", ""));  
                int endNew = Integer.parseInt(jamAkhir.replace(":00", ""));    
                int startExist = Integer.parseInt(b.getJamAwal().replace(":00", ""));  
                int endExist = Integer.parseInt(b.getJamAkhir().replace(":00", ""));    

                if (startNew < endExist && endNew > startExist) {
                    return false; 
                }
            }
        }
        return true; 
    }
}
