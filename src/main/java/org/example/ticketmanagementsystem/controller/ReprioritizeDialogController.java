package org.example.ticketmanagementsystem.controller;

import org.example.ticketmanagementsystem.model.Ticket;
import org.example.ticketmanagementsystem.service.TicketService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for ReprioritizeDialog.fxml. Changes the priority of a ticket
 * already in the urgent (priority) queue via TicketService.reprioritize().
 */
public class ReprioritizeDialogController {

    @FXML private Label ticketIdLabel;
    @FXML private Label currentPriorityLabel;
    @FXML private Spinner<Integer> newPrioritySpinner;
    @FXML private Label validationLabel;

    private TicketService ticketService;
    private Stage dialogStage;
    private Ticket ticket;
    private boolean confirmed = false;

    public void setTicketService(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
        ticketIdLabel.setText(ticket.getId());
        currentPriorityLabel.setText(String.valueOf(ticket.getPriority()));
        newPrioritySpinner.getValueFactory().setValue(ticket.getPriority());
    }

    public boolean wasConfirmed() {
        return confirmed;
    }

    public int getNewPriority() {
        return newPrioritySpinner.getValue();
    }

    @FXML
    public void initialize() {
        newPrioritySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 1));
    }

    @FXML
    private void onConfirm() {
        int newPriority = newPrioritySpinner.getValue();
        try {
            boolean updated = ticketService.reprioritize(ticket.getId(), newPriority);
            if (!updated) {
                showValidationError("Ticket not found in urgent queue (it may have been resolved already).");
                return;
            }
            confirmed = true;
            dialogStage.close();
        } catch (IOException e) {
            showValidationError("Failed to update priority: " + e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        confirmed = false;
        dialogStage.close();
    }

    private void showValidationError(String message) {
        validationLabel.setText(message);
        validationLabel.setManaged(true);
        validationLabel.setVisible(true);
    }
}
