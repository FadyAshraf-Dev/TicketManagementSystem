package org.example.ticketmanagementsystem;

import org.example.ticketmanagementsystem.controller.MainViewController;
import org.example.ticketmanagementsystem.repository.TicketRepository;
import org.example.ticketmanagementsystem.service.TicketService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        TicketRepository repository = new TicketRepository(
                "data/normal_tickets.json",
                "data/urgent_tickets.json"
        );
        TicketService ticketService = new TicketService(repository);
        ticketService.initialize(); // loads both JSON files into the two queues

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/ticketmanagementsystem/MainView.fxml"));
        Parent root = loader.load();

        MainViewController controller = loader.getController();
        controller.setTicketService(ticketService);

        primaryStage.setTitle("Ticket Management System");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
