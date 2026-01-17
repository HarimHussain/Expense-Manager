package com.example.expensemanager.controllers;

import backend.BackendBridge;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ResourceBundle;

public class AlertsController implements Initializable {

    // Budget Form Fields
    @FXML private TextField budgetNameField;
    @FXML private TextField budgetAmountField;
    @FXML private ComboBox<String> budgetCategoryBox;

    // Expense Form Fields (for testing alerts)
    @FXML private TextField expenseNameField;
    @FXML private TextField expenseAmountField;
    @FXML private ComboBox<String> expenseCategoryBox;

    // Tables
    @FXML private TableView<Budget> budgetTable;
    @FXML private TableColumn<Budget, String> colBudgetName;
    @FXML private TableColumn<Budget, String> colBudgetAmount;
    @FXML private TableColumn<Budget, String> colBudgetCategory;
    @FXML private TableColumn<Budget, Button> colBudgetDelete;

    @FXML private TableView<AlertEntry> alertsTable;
    @FXML private TableColumn<AlertEntry, String> colAlertType;
    @FXML private TableColumn<AlertEntry, String> colAlertCategory;
    @FXML private TableColumn<AlertEntry, String> colAlertAmount;
    @FXML private TableColumn<AlertEntry, String> colAlertTime;
    @FXML private TableColumn<AlertEntry, Button> colAlertClear;

    // Labels
    @FXML private Label totalBudgetsLabel;
    @FXML private Label activeAlertsLabel;

    // Container for recent alerts
    @FXML private VBox recentAlertsContainer;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Setup category ComboBoxes
        budgetCategoryBox.setItems(BackendBridge.getCategories());
        expenseCategoryBox.setItems(BackendBridge.getCategories());

        // Setup Budget Table
        setupBudgetTable();

        // Setup Alerts Table
        setupAlertsTable();

        // Load data
        loadData();

        // Update labels
        updateLabels();
    }

    private void setupBudgetTable() {
        colBudgetName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colBudgetAmount.setCellValueFactory(new PropertyValueFactory<>("amountFormatted"));
        colBudgetCategory.setCellValueFactory(new PropertyValueFactory<>("category"));

        // Delete button column
        colBudgetDelete.setCellValueFactory(cellData -> {
            Budget budget = cellData.getValue();
            Button deleteBtn = new Button("Delete");
            deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px;");
            deleteBtn.setOnAction(e -> deleteBudget(budget));
            return new javafx.beans.property.SimpleObjectProperty<>(deleteBtn);
        });

        budgetTable.setItems(BackendBridge.getFrontendBudgetModels());
    }

    private void setupAlertsTable() {
        colAlertType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colAlertCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colAlertAmount.setCellValueFactory(new PropertyValueFactory<>("exceededAmountFormatted"));
        colAlertTime.setCellValueFactory(new PropertyValueFactory<>("timeAgo"));

        // Clear button column
        colAlertClear.setCellValueFactory(cellData -> {
            AlertEntry alert = cellData.getValue();
            Button clearBtn = new Button("Clear");
            clearBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 12px;");
            clearBtn.setOnAction(e -> clearAlert(alert));
            return new javafx.beans.property.SimpleObjectProperty<>(clearBtn);
        });

        alertsTable.setItems(BackendBridge.getFrontendAlerts());
    }

    private void loadData() {
        // Load recent alert cards
        createAlertCards();
    }

    private void createAlertCards() {
        recentAlertsContainer.getChildren().clear();

        for (AlertEntry alert : BackendBridge.getFrontendAlerts()) {
            VBox alertCard = createAlertCard(
                    alert.getCategory() + " " + alert.getType(),
                    "You exceeded your " + alert.getCategory() + " budget",
                    String.format("Exceeded by: %s", alert.getExceededAmountFormatted()),
                    alert.getTimeAgo(),
                    "#e74c3c"
            );
            recentAlertsContainer.getChildren().add(alertCard);
        }
    }

    private VBox createAlertCard(String title, String message, String details, String time, String color) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-radius: 8; -fx-border-color: " + color + "; -fx-border-width: 1;");
        card.setEffect(new javafx.scene.effect.DropShadow(3, Color.GRAY));

        // Title
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: " + color + ";");

        // Message
        Label messageLabel = new Label(message);
        messageLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #2c3e50;");
        messageLabel.setWrapText(true);

        // Details
        Label detailsLabel = new Label(details);
        detailsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d; -fx-font-weight: bold;");

        // Time
        HBox footer = new HBox();
        footer.setSpacing(10);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label timeLabel = new Label(time);
        timeLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #95a5a6;");

        footer.getChildren().addAll(spacer, timeLabel);

        card.getChildren().addAll(titleLabel, messageLabel, detailsLabel, footer);
        return card;
    }

    @FXML
    private void saveBudget() {
        String name = budgetNameField.getText().trim();
        String amountText = budgetAmountField.getText().trim();
        String category = budgetCategoryBox.getValue();

        if (name.isEmpty() || amountText.isEmpty() || category == null) {
            showAlert("Error", "Please fill all fields");
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);

            // Check if budget already exists for this category
            backend.Budget existingBudget = BackendBridge.getBudgetByCategory(category);

            if (existingBudget != null) {
                // Update existing budget
                BackendBridge.updateBudget(category, name, amount);
            } else {
                // Add new budget
                BackendBridge.addBudget(name, amount, category);
            }

            // Clear fields
            budgetNameField.clear();
            budgetAmountField.clear();
            budgetCategoryBox.getSelectionModel().clearSelection();

            updateLabels();
            showAlert("Success", "Budget saved successfully!");

            // Refresh all data
            refreshAll();

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid amount");
        }
    }

    @FXML
    private void addExpense() {
        String name = expenseNameField.getText().trim();
        String amountText = expenseAmountField.getText().trim();
        String category = expenseCategoryBox.getValue();

        if (name.isEmpty() || amountText.isEmpty() || category == null) {
            showAlert("Error", "Please fill all expense fields");
            return;
        }

        try {
            double expenseAmount = Double.parseDouble(amountText);

            // Add expense using backend
            BackendBridge.addExpense(name, expenseAmount, java.time.LocalDate.now(), category, "");

            // Refresh all data
            refreshAll();

            // Clear fields
            expenseNameField.clear();
            expenseAmountField.clear();
            expenseCategoryBox.getSelectionModel().clearSelection();

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid amount");
        }
    }

    private void deleteBudget(Budget budget) {
        BackendBridge.deleteBudget(budget.getCategory());
        refreshAll();
        showAlert("Deleted", "Budget deleted successfully!");
    }

    private void clearAlert(AlertEntry alert) {
        BackendBridge.clearAlert(alert.getCategory());
        refreshAll();
        showAlert("Cleared", "Alert cleared!");
    }

    private void updateLabels() {
        totalBudgetsLabel.setText(BackendBridge.getFrontendBudgetModels().size() + " Budgets");
        activeAlertsLabel.setText(BackendBridge.getFrontendAlerts().size() + " Alerts");
    }

    // NEW: Refresh all data
    @FXML
    private void refreshAll() {
        // Refresh backend data
        BackendBridge.refreshAllData();
        BackendBridge.recheckAllBudgets();

        // Refresh tables
        budgetTable.setItems(BackendBridge.getFrontendBudgetModels());
        alertsTable.setItems(BackendBridge.getFrontendAlerts());

        // Refresh alert cards
        createAlertCards();

        // Update labels
        updateLabels();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Data Models (keep these as they are)
    public static class Budget {
        private final String name;
        private final double amount;
        private final String category;

        public Budget(String name, double amount, String category) {
            this.name = name;
            this.amount = amount;
            this.category = category;
        }

        public String getName() { return name; }
        public double getAmount() { return amount; }
        public String getCategory() { return category; }
        public String getAmountFormatted() { return String.format("Rs %,.2f", amount); }
    }

    public static class AlertEntry {
        private final String type;
        private final String category;
        private final double exceededAmount;
        private final LocalDateTime timestamp;

        public AlertEntry(String type, String category, double exceededAmount, LocalDateTime timestamp) {
            this.type = type;
            this.category = category;
            this.exceededAmount = exceededAmount;
            this.timestamp = timestamp;
        }

        public String getType() { return type; }
        public String getCategory() { return category; }
        public double getExceededAmount() { return exceededAmount; }
        public LocalDateTime getTimestamp() { return timestamp; }

        public String getExceededAmountFormatted() {
            return String.format("Rs %,.2f", exceededAmount);
        }

        public String getTimeAgo() {
            long minutes = java.time.temporal.ChronoUnit.MINUTES.between(timestamp, LocalDateTime.now());
            long hours = java.time.temporal.ChronoUnit.HOURS.between(timestamp, LocalDateTime.now());
            long days = java.time.temporal.ChronoUnit.DAYS.between(timestamp, LocalDateTime.now());

            if (minutes < 60) {
                return minutes + " min ago";
            } else if (hours < 24) {
                return hours + " hours ago";
            } else {
                return days + " days ago";
            }
        }
    }
}