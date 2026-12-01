package org.example.ticketmanagementsystem.controller;

import org.example.ticketmanagementsystem.model.Ticket;
import org.example.ticketmanagementsystem.service.TicketService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

/**
 * Controller for MainView.fxml — the dashboard showing both queues side by side.
 * Only talks to TicketService; has no knowledge of the queue internals, Gson,
 * or file paths.
 */
public class MainViewController {

    @FXML private TableView<Ticket> normalTable;
    @FXML private TableColumn<Ticket, String> normalIdCol;
    @FXML private TableColumn<Ticket, String> normalNameCol;
    @FXML private TableColumn<Ticket, String> normalDescCol;
    @FXML private TableColumn<Ticket, Integer> normalPriorityCol;
    @FXML private TableColumn<Ticket, String> normalCreatedCol;
    @FXML private TableColumn<Ticket, String> normalStatusCol;

    @FXML private TableView<Ticket> urgentTable;
    @FXML private TableColumn<Ticket, String> urgentIdCol;
    @FXML private TableColumn<Ticket, String> urgentNameCol;
    @FXML private TableColumn<Ticket, String> urgentDescCol;
    @FXML private TableColumn<Ticket, Integer> urgentPriorityCol;
    @FXML private TableColumn<Ticket, String> urgentCreatedCol;
    @FXML private TableColumn<Ticket, String> urgentStatusCol;

    @FXML private Label statusLabel;

    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("MM/dd HH:mm:ss");

    // Set by the Application class right after loading this controller.
    private TicketService ticketService;

    public void setTicketService(TicketService ticketService) {
        this.ticketService = ticketService;
        refreshTables();
    }

    @FXML
    public void initialize() {
        normalIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        normalNameCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        normalDescCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        normalPriorityCol.setCellValueFactory(new PropertyValueFactory<>("priority"));
        normalStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        normalCreatedCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getCreatedAt().format(DISPLAY_FORMAT)));

        urgentIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        urgentNameCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        urgentDescCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        urgentPriorityCol.setCellValueFactory(new PropertyValueFactory<>("priority"));
        urgentStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        urgentCreatedCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getCreatedAt().format(DISPLAY_FORMAT)));
    }

    @FXML
    private void onNewTicket() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/ticketmanagementsystem/NewTicketDialog.fxml"));
            Parent root = loader.load();

            NewTicketDialogController controller = loader.getController();
            controller.setTicketService(ticketService);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("New Ticket");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root));
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();

            if (controller.wasSubmitted()) {
                refreshTables();
                setStatus("Submitted new ticket: " + controller.getLastCreatedTicket().getId()
                        + " (priority " + controller.getLastCreatedTicket().getPriority() + ")");
            }
        } catch (IOException e) {
            showError("Failed to open New Ticket dialog", e);
        }
    }

    @FXML
    private void onResolveNext() {
        try {
            Ticket resolved = ticketService.resolveNext();
            refreshTables();
            setStatus("Resolved ticket " + resolved.getId() + " (\"" + resolved.getDescription() + "\")");
        } catch (IllegalStateException e) {
            setStatus(e.getMessage());
        } catch (IOException e) {
            showError("Failed to resolve next ticket", e);
        }
    }

    @FXML
    private void onReprioritize() {
        // Check whichever table has a selection — normal and urgent are both
        // valid sources now that reprioritize() can move a ticket between
        // queues in either direction.
        Ticket selected = urgentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            selected = normalTable.getSelectionModel().getSelectedItem();
        }
        if (selected == null) {
            setStatus("Select a ticket in either table first.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/ticketmanagementsystem/ReprioritizeDialog.fxml"));
            Parent root = loader.load();

            ReprioritizeDialogController controller = loader.getController();
            controller.setTicketService(ticketService);
            controller.setTicket(selected);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Re-prioritize Ticket");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root));
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();

            if (controller.wasConfirmed()) {
                refreshTables();
                setStatus("Updated priority of ticket " + selected.getId() + " to " + controller.getNewPriority());
            }
        } catch (IOException e) {
            showError("Failed to open Re-prioritize dialog", e);
        }
    }

    @FXML
    private void onRefresh() {
        refreshTables();
        setStatus("Refreshed.");
    }

    private void refreshTables() {
        if (ticketService == null) return;
        ObservableList<Ticket> normal = FXCollections.observableArrayList(ticketService.viewNormalQueue());
        ObservableList<Ticket> urgent = FXCollections.observableArrayList(ticketService.viewUrgentQueueSorted());
        normalTable.setItems(normal);
        urgentTable.setItems(urgent);
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(String context, Exception e) {
        setStatus(context + ": " + e.getMessage());
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(context);
        alert.setContentText(e.getMessage());
        alert.showAndWait();
    }
}
