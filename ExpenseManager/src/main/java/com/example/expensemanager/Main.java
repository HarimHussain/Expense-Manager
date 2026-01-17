package com.example.expensemanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        try {
            System.out.println("Starting Expense Manager Application...");

            // Check if data directory exists and import data if needed
            java.io.File dataDir = new java.io.File("data");
            if (!dataDir.exists() || dataDir.listFiles() == null || dataDir.listFiles().length == 0) {
                System.out.println("No data found. Importing sample data...");
                backend.DataImporter.importSampleData();
            } else {
                System.out.println("Existing data found. Skipping import.");
            }

            // Load the Dashboard
            FXMLLoader loader = new FXMLLoader(getClass().getResource("dashboard.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 1400, 900);

            // Apply CSS
            try {
                String css = getClass().getResource("style.css").toExternalForm();
                scene.getStylesheets().add(css);
                System.out.println("CSS loaded successfully");
            } catch (Exception e) {
                System.out.println("CSS not loaded: " + e.getMessage());
            }

            stage.setTitle("Expense Manager - Dashboard");
            stage.setScene(scene);
            stage.show();

            System.out.println("Application started successfully!");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to start application: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}