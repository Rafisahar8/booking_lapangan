import java.time.LocalDate;

public class Booking {
    private User user;            
    private Lapangan lapangan;    
    private LocalDate tanggal;    
    private String jamAwal;       
    private String jamAkhir;      
    private double harga;         
    private String status;        

    public Booking(User user, Lapangan lapangan, LocalDate tanggal, String jamAwal, String jamAkhir, double harga) {
        this.user = user;               
        this.lapangan = lapangan;       
        this.tanggal = tanggal;         
        this.jamAwal = jamAwal;         
        this.jamAkhir = jamAkhir;       
        this.harga = harga;             
        this.status = "Booked";         
    }

    public User getUser() { 
        return user;                    
    }

    public Lapangan getLapangan() { 
        return lapangan;                
    }

    public LocalDate getTanggal() { 
        return tanggal;                 
    }

    public String getJamAwal() { 
        return jamAwal;                 
    }

    public String getJamAkhir() { 
        return jamAkhir;                
    }

    public double getHarga() { 
        return harga;                   
    }

    public String getStatus() { 
        return status;                  
    }

    public void setStatus(String status) {
        this.status = status;           
    }

    public void cancel() {
        this.status = "Booking Dibatalkan"; 
    }
}
