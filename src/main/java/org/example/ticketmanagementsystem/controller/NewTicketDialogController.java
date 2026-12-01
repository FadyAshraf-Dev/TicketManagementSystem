package org.example.ticketmanagementsystem.controller;

import org.example.ticketmanagementsystem.model.Ticket;
import org.example.ticketmanagementsystem.service.TicketService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for NewTicketDialog.fxml. Validates input, calls
 * TicketService.submitTicket(), and reports the result back to MainViewController.
 */
public class NewTicketDialogController {

    @FXML private TextField customerNameField;
    @FXML private TextArea descriptionField;
    @FXML private Spinner<Integer> prioritySpinner;
    @FXML private Label validationLabel;

    private TicketService ticketService;
    private Stage dialogStage;
    private boolean submitted = false;
    private Ticket lastCreatedTicket;

    public void setTicketService(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public boolean wasSubmitted() {
        return submitted;
    }

    public Ticket getLastCreatedTicket() {
        return lastCreatedTicket;
    }

    @FXML
    public void initialize() {
        prioritySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 1));
    }

    @FXML
    private void onSubmit() {
        String name = customerNameField.getText() == null ? "" : customerNameField.getText().trim();
        String description = descriptionField.getText() == null ? "" : descriptionField.getText().trim();
        int priority = prioritySpinner.getValue();

        if (name.isEmpty()) {
            showValidationError("Customer name is required.");
            return;
        }
        if (description.isEmpty()) {
            showValidationError("Description is required.");
            return;
        }

        try {
            lastCreatedTicket = ticketService.submitTicket(name, description, priority);
            submitted = true;
            dialogStage.close();
        } catch (IOException e) {
            showValidationError("Failed to save ticket: " + e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        submitted = false;
        dialogStage.close();
    }

    private void showValidationError(String message) {
        validationLabel.setText(message);
        validationLabel.setManaged(true);
        validationLabel.setVisible(true);
    }
}
