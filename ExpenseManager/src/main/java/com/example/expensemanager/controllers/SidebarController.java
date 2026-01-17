package com.example.expensemanager.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import java.io.IOException;

public class SidebarController {

    private SceneController sceneController = new SceneController();

    @FXML
    void handleDashboard(ActionEvent event) throws IOException {
        sceneController.switchToDashboard(event);
    }

    @FXML
    void handleIncomeExpense(ActionEvent event) throws IOException {
        sceneController.switchToIncomeExpense(event);
    }

    @FXML
    void handlePrediction(ActionEvent event) throws IOException {
        sceneController.switchToPrediction(event);
    }

    @FXML
    void handleAlerts(ActionEvent event) throws IOException {
        sceneController.switchToAlerts(event);
    }

    @FXML
    void handleSettings(ActionEvent event) throws IOException {
        // Add settings page navigation here
    }
}