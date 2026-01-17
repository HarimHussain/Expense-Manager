package com.example.expensemanager.controllers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import java.io.IOException;

public class SceneController {

    public void switchToDashboard(ActionEvent event) throws IOException {
        switchScene(event, "/com/example/expensemanager/dashboard.fxml");
    }

    public void switchToIncomeExpense(ActionEvent event) throws IOException {
        switchScene(event, "/com/example/expensemanager/income_expense.fxml");
    }

    public void switchToPrediction(ActionEvent event) throws IOException {
        switchScene(event, "/com/example/expensemanager/prediction.fxml");
    }

    public void switchToAlerts(ActionEvent event) throws IOException {
        switchScene(event, "/com/example/expensemanager/alerts.fxml");
    }

    private void switchScene(ActionEvent event, String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene currentScene = stage.getScene();

        // Create new scene with the same dimensions
        Scene newScene = new Scene(root, currentScene.getWidth(), currentScene.getHeight());

        // Apply CSS from current scene to new scene
        if (!currentScene.getStylesheets().isEmpty()) {
            newScene.getStylesheets().addAll(currentScene.getStylesheets());
        } else {
            // Fallback: load CSS from resources
            String css = getClass().getResource("/com/example/expensemanager/style.css").toExternalForm();
            newScene.getStylesheets().add(css);
        }

        stage.setScene(newScene);
        stage.show();
    }
}