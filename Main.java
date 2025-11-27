import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;

public class Main extends Application {

    private final BookingManager bookingManager = new BookingManager(); 
    private final Notification notification = new Notification();       

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Aplikasi Booking Lapangan"); 

        TextField namaField = new TextField();          
        namaField.setPromptText("Masukkan nama Anda");

        TextField emailField = new TextField();            
        emailField.setPromptText("Masukkan email aktif");

        ComboBox<String> lapanganBox = new ComboBox<>();   
        lapanganBox.getItems().addAll("Futsal", "Voli", "Badminton");
        lapanganBox.setPromptText("Pilih lapangan");

        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Pilih tanggal booking");

        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        ComboBox<String> jamAwalBox = new ComboBox<>();
        ComboBox<String> jamAkhirBox = new ComboBox<>();
        jamAwalBox.setPromptText("Jam mulai");
        jamAkhirBox.setPromptText("Jam selesai");

        for (int i = 15; i <= 20; i++) jamAwalBox.getItems().add(i + ":00");
        for (int i = 16; i <= 21; i++) jamAkhirBox.getItems().add(i + ":00");

        Label hargaLabel = new Label("Harga: -");
        hargaLabel.getStyleClass().add("harga");

        javafx.collections.ObservableList<Booking> bookingList =
                javafx.collections.FXCollections.observableArrayList(bookingManager.getAllBookings());

        TableView<Booking> table = new TableView<>();

        TableColumn<Booking, String> namaCol = new TableColumn<>("Nama");
        namaCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getUser().getNama()));

        TableColumn<Booking, String> lapanganCol = new TableColumn<>("Lapangan");
        lapanganCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getLapangan().getNama()));

        TableColumn<Booking, String> tanggalCol = new TableColumn<>("Tanggal");
        tanggalCol.setCellValueFactory(data -> {
            var formatter = java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy");
            return new javafx.beans.property.SimpleStringProperty(data.getValue().getTanggal().format(formatter));
        });

        TableColumn<Booking, String> jamCol = new TableColumn<>("Jam");
        jamCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getJamAwal() + " - " + data.getValue().getJamAkhir()));

        TableColumn<Booking, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(namaCol, lapanganCol, tanggalCol, jamCol, statusCol);
        table.setItems(bookingList);

        Button bookBtn = new Button("Booking");
        Button cancelBtn = new Button("Batalkan Booking");
        Button lihatJadwalBtn = new Button("Lihat Jadwal Tersedia");

        jamAwalBox.setOnAction(e -> {
            jamAkhirBox.getItems().clear();
            String jamAwal = jamAwalBox.getValue();
            if (jamAwal != null) {
                int start = Integer.parseInt(jamAwal.replace(":00", ""));
                for (int i = start + 1; i <= 21; i++) jamAkhirBox.getItems().add(i + ":00");
            }
        });

        jamAkhirBox.setOnAction(e -> {
            if (jamAwalBox.getValue() != null && jamAkhirBox.getValue() != null) {
                int start = Integer.parseInt(jamAwalBox.getValue().replace(":00", ""));
                int end = Integer.parseInt(jamAkhirBox.getValue().replace(":00", ""));
                if (end > start) {
                    double totalHarga = (end - start) * 40000; 
                    hargaLabel.setText("Harga: Rp " + String.format("%,.0f", totalHarga));
                } else {
                    hargaLabel.setText("Jam akhir harus lebih besar dari jam awal");
                }
            }
        });

        bookBtn.setOnAction(e -> {
            String nama = namaField.getText();
            String email = emailField.getText();
            String lapanganNama = lapanganBox.getValue();
            LocalDate tanggal = datePicker.getValue();
            String jamAwal = jamAwalBox.getValue();
            String jamAkhir = jamAkhirBox.getValue();

            if (nama.isEmpty() || email.isEmpty() || lapanganNama == null || tanggal == null || jamAwal == null || jamAkhir == null) {
                new Alert(Alert.AlertType.WARNING, "Lengkapi semua data sebelum booking!").showAndWait();
                return;
            }
            if (tanggal.isBefore(LocalDate.now())) {
                new Alert(Alert.AlertType.WARNING, "Tanggal tidak boleh sebelum hari ini!").showAndWait();
                return;
            }

            Lapangan lapangan = new Lapangan(lapanganNama);
            User user = new User(nama, email);
            int start = Integer.parseInt(jamAwal.replace(":00", ""));
            int end = Integer.parseInt(jamAkhir.replace(":00", ""));
            double harga = (end - start) * 40000;

            if (!bookingManager.isAvailable(lapangan, tanggal, jamAwal, jamAkhir)) {
                notification.showUnavailableAlert();
                return;
            }

            Stage paymentStage = new Stage();
            VBox paymentBox = new VBox(10);
            paymentBox.setPadding(new Insets(15));

            Label pilihLabel = new Label("Pilih Metode Pembayaran:");
            ComboBox<String> metodeBox = new ComboBox<>();
            metodeBox.getItems().addAll("QRIS", "Transfer Bank");
            metodeBox.setPromptText("Metode pembayaran");

            Button bayarBtn = new Button("Telah Membayar");
            bayarBtn.setDisable(true);
            metodeBox.setOnAction(a -> bayarBtn.setDisable(false)); 

            bayarBtn.setOnAction(a -> {
                notification.showPaymentSuccess();
                Booking booking = user.buatBooking(lapangan, tanggal, jamAwal, jamAkhir, harga);
                bookingManager.addBooking(booking);
                bookingList.add(booking);
                table.refresh();
                notification.showBookingSuccess(user, booking);

                namaField.clear();
                emailField.clear();
                lapanganBox.getSelectionModel().clearSelection();
                datePicker.setValue(null);
                jamAwalBox.getSelectionModel().clearSelection();
                jamAkhirBox.getSelectionModel().clearSelection();
                hargaLabel.setText("Harga: -");

                paymentStage.close();
            });

            HBox pembayaranRow = new HBox(10, metodeBox, bayarBtn);
            paymentBox.getChildren().addAll(pilihLabel, pembayaranRow);

            paymentStage.setScene(new Scene(paymentBox, 300, 130));
            paymentStage.setTitle("Pembayaran");
            paymentStage.show();
        });

        cancelBtn.setOnAction(e -> {
            Booking selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                String nama = namaField.getText();
                if (selected.getUser().getNama().equals(nama)) {
                    bookingManager.cancelBooking(selected.getUser(), selected);
                    bookingList.remove(selected);
                    table.refresh();
                } else {
                    new Alert(Alert.AlertType.WARNING, "Kamu hanya bisa membatalkan booking milikmu sendiri!").showAndWait();
                }
            } else {
                new Alert(Alert.AlertType.WARNING, "Pilih data booking yang ingin dibatalkan!").showAndWait();
            }
        });

        lihatJadwalBtn.setOnAction(e -> {
            LocalDate tanggalDipilih = datePicker.getValue();
            if (tanggalDipilih == null) {
                new Alert(Alert.AlertType.WARNING, "Pilih tanggal terlebih dahulu!").showAndWait();
                return;
            }

            var formatter = java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy");
            StringBuilder hasil = new StringBuilder("Jadwal Tersedia pada " + tanggalDipilih.format(formatter) + ":\n\n");
            String[] daftarLapangan = {"Futsal", "Voli", "Badminton"};

            for (String namaLap : daftarLapangan) {
                Lapangan lap = new Lapangan(namaLap);
                hasil.append(namaLap).append(":\n");
                boolean adaTersedia = false;
                for (int i = 15; i < 21; i++) {
                    String jamAwal = i + ":00";
                    String jamAkhir = (i + 1) + ":00";
                    if (bookingManager.isAvailable(lap, tanggalDipilih, jamAwal, jamAkhir)) {
                        hasil.append("  - ").append(jamAwal).append(" - ").append(jamAkhir).append("\n");
                        adaTersedia = true;
                    }
                }
                if (!adaTersedia) hasil.append("  Semua jam sudah dibooking\n");
                hasil.append("\n");
            }

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Jadwal Tersedia");
            alert.setHeaderText(null);
            alert.setContentText(hasil.toString());
            alert.getDialogPane().setPrefWidth(400);
            alert.showAndWait();
        });

        HBox tombolBox = new HBox(10, bookBtn, cancelBtn, lihatJadwalBtn);
        VBox layout = new VBox(10,
                new Label("Nama:"), namaField,
                new Label("Email:"), emailField,
                new Label("Lapangan:"), lapanganBox,
                new Label("Tanggal:"), datePicker,
                new Label("Jam Awal:"), jamAwalBox,
                new Label("Jam Akhir:"), jamAkhirBox,
                hargaLabel,
                tombolBox,
                new Label("Daftar Booking:"), table
        );
        layout.setPadding(new Insets(15));

        Scene scene = new Scene(layout, 600, 600);

        try {
            java.io.File cssFile = new java.io.File("style.css");
            if (cssFile.exists()) {
                String css = cssFile.toURI().toString();
                scene.getStylesheets().add(css);
                System.out.println("CSS loaded: " + css);
            } else {
                System.out.println("File style.css tidak ditemukan!");
            }
        } catch (Exception ex) {
            System.out.println("Gagal memuat CSS: " + ex.getMessage());
        }

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args); 
    }
}
