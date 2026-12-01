module org.example.ticketmanagementsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    // Gson needs reflective access to Ticket's private fields to (de)serialize it.
    opens org.example.ticketmanagementsystem.model to com.google.gson;

    // JavaFX's FXMLLoader needs reflective access to instantiate your controllers
    // and inject @FXML fields.
    opens org.example.ticketmanagementsystem.controller to javafx.fxml;

    // Needed so the FXML loader can find/launch the Application class and
    // so launching via -m works at all.
    opens org.example.ticketmanagementsystem to javafx.graphics, javafx.fxml;

    exports org.example.ticketmanagementsystem;
    exports org.example.ticketmanagementsystem.model;
    exports org.example.ticketmanagementsystem.controller;
}