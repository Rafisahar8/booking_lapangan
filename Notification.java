import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import java.time.format.DateTimeFormatter;

public class Notification {

    public void showUnavailableAlert() {
        Alert alert = new Alert(AlertType.WARNING);

        alert.setTitle("Lapangan Tidak Tersedia");

        alert.setHeaderText(null);

        alert.setContentText("Lapangan yang dipilih sudah dibooking!");

        alert.showAndWait();
    }

    public void showPaymentSuccess() {
        Alert alert = new Alert(AlertType.INFORMATION);

        alert.setTitle("Pembayaran Berhasil");

        alert.setHeaderText(null);

        alert.setContentText("Pembayaran berhasil dengan metode yang dipilih!");

        alert.showAndWait();
    }

    public void showBookingSuccess(User user, Booking booking) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        String tanggalFormatted = booking.getTanggal().format(formatter);

        Alert alert = new Alert(AlertType.INFORMATION);

        alert.setTitle("Booking Berhasil");

        alert.setHeaderText(null);

        alert.setContentText(
            "Hai " + user.getNama() + ", booking kamu berhasil!\n" +
            "Lapangan: " + booking.getLapangan().getNama() +
            "\nTanggal: " + tanggalFormatted +
            "\nJam: " + booking.getJamAwal() + " - " + booking.getJamAkhir()
        );

        alert.showAndWait();
    }
}
