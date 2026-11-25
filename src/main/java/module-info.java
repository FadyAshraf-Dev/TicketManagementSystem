module org.example.ticketmanagementsystem {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.ticketmanagementsystem to javafx.fxml;
    exports org.example.ticketmanagementsystem;
}