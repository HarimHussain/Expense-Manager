package com.example.expensemanager.controllers;

import backend.BackendBridge;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

public class PredictionController implements Initializable {

    @FXML private Label predictionSummaryLabel;
    @FXML private Label exceededCountLabel;
    @FXML private Label totalOverspentLabel;
    @FXML private Label mostOverspentLabel;

    @FXML private TableView<BudgetAnalysis> lastMonthTable;
    @FXML private TableColumn<BudgetAnalysis, String> colCategory;
    @FXML private TableColumn<BudgetAnalysis, String> colBudget;
    @FXML private TableColumn<BudgetAnalysis, String> colSpent;
    @FXML private TableColumn<BudgetAnalysis, String> colOverspent;
    @FXML private TableColumn<BudgetAnalysis, String> colStatus;

    @FXML private BarChart<String, Number> predictionChart;

    @FXML private VBox recommendationsContainer;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTables();
        loadLastMonthAnalysis();
        setupPredictionChart();
        setupRecommendations();
        updateSummary();
        styleTables();
    }

    private void setupTables() {
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colBudget.setCellValueFactory(new PropertyValueFactory<>("budget"));
        colSpent.setCellValueFactory(new PropertyValueFactory<>("spent"));
        colOverspent.setCellValueFactory(new PropertyValueFactory<>("overspent"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        lastMonthTable.setItems(BackendBridge.getFrontendBudgetAnalysis());
    }

    private void styleTables() {
        lastMonthTable.setStyle("-fx-font-size: 13px;");

        // Add row factory for conditional styling
        lastMonthTable.setRowFactory(tv -> new TableRow<BudgetAnalysis>() {
            @Override
            protected void updateItem(BudgetAnalysis item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else {
                    // Use final variable for status
                    final String status = item.getStatus();
                    switch (status) {
                        case "Exceeded":
                            setStyle("-fx-background-color: #ffebee;");
                            break;
                        case "Under Budget":
                            setStyle("-fx-background-color: #e8f5e8;");
                            break;
                        case "Within Budget":
                            setStyle("-fx-background-color: #e3f2fd;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });
    }

    private void loadLastMonthAnalysis() {
        // Table is automatically populated by BackendBridge.getFrontendBudgetAnalysis()
    }

    private void setupPredictionChart() {
        predictionChart.getData().clear();

        // Get prediction data from backend
        Map<String, Double> predictedSpending = BackendBridge.getPredictionData();
        ObservableList<BudgetAnalysis> budgetAnalysis = BackendBridge.getFrontendBudgetAnalysis();

        if (!predictedSpending.isEmpty() && !budgetAnalysis.isEmpty()) {
            XYChart.Series<String, Number> budgetSeries = new XYChart.Series<>();
            budgetSeries.setName("Current Budget");

            XYChart.Series<String, Number> predictedSeries = new XYChart.Series<>();
            predictedSeries.setName("Predicted Spending");

            // Show top 4 categories with budgets
            List<BudgetAnalysis> categoriesWithBudget = budgetAnalysis.stream()
                    .filter(ba -> !ba.getBudget().equals("Rs 0.00"))
                    .limit(4)
                    .collect(Collectors.toList());

            for (BudgetAnalysis analysis : categoriesWithBudget) {
                String category = analysis.getCategory();
                double budget = Double.parseDouble(analysis.getBudget().replace("Rs ", "").replace(",", ""));
                // Use getOrDefault with a default value
                double predictedValue = predictedSpending.getOrDefault(category, budget * 1.1); // 10% increase if no prediction

                budgetSeries.getData().add(new XYChart.Data<>(category, budget));
                predictedSeries.getData().add(new XYChart.Data<>(category, predictedValue));
            }

            predictionChart.getData().addAll(budgetSeries, predictedSeries);
        } else {
            // Sample data if no real data exists
            XYChart.Series<String, Number> budgetSeries = new XYChart.Series<>();
            budgetSeries.setName("Current Budget");

            XYChart.Series<String, Number> predictedSeries = new XYChart.Series<>();
            predictedSeries.setName("Predicted Spending");

            String[] sampleCategories = {"Food & Dining", "Bills & Utilities", "Education", "Transportation"};

            for (String category : sampleCategories) {
                double budget = Math.random() * 20000 + 5000;
                double predicted = budget * (1 + Math.random() * 0.3); // 0-30% increase

                budgetSeries.getData().add(new XYChart.Data<>(category, budget));
                predictedSeries.getData().add(new XYChart.Data<>(category, predicted));
            }

            predictionChart.getData().addAll(budgetSeries, predictedSeries);
        }

        predictionChart.setAnimated(true);
        predictionChart.setStyle("-fx-font-size: 12px;");
    }

    private void setupRecommendations() {
        recommendationsContainer.getChildren().clear();

        // Get recommendations from backend
        List<String> recommendations = BackendBridge.getRecommendations();

        if (!recommendations.isEmpty()) {
            // Warning header
            HBox warningHeader = new HBox(10);
            warningHeader.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            Label warningIcon = new Label("⚠️");
            warningIcon.setStyle("-fx-font-size: 20px;");

            Label warningText = new Label("Areas Needing Attention This Month:");
            warningText.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #e74c3c;");

            warningHeader.getChildren().addAll(warningIcon, warningText);
            recommendationsContainer.getChildren().add(warningHeader);

            // Add recommendations
            for (String recommendation : recommendations) {
                VBox recCard = new VBox(8);
                recCard.setStyle("-fx-background-color: #fef5e7; -fx-padding: 12; -fx-background-radius: 8; -fx-border-color: #ffb74d; -fx-border-width: 1; -fx-border-radius: 8;");

                // Recommendation text - use final variable
                final String recommendationText = recommendation;
                Label recommendationLabel = new Label(recommendationText);
                recommendationLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #5d4037; -fx-wrap-text: true;");
                recommendationLabel.setMaxWidth(750);

                recCard.getChildren().add(recommendationLabel);
                recommendationsContainer.getChildren().add(recCard);
            }
        } else {
            // No exceeded budgets message
            VBox successCard = new VBox(10);
            successCard.setStyle("-fx-background-color: #e8f5e8; -fx-padding: 20; -fx-background-radius: 8; -fx-alignment: CENTER;");

            Label successIcon = new Label("✅");
            successIcon.setStyle("-fx-font-size: 24px;");

            Label successText = new Label("Excellent! All budgets were managed well.");
            successText.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

            Label subText = new Label("Keep up the good work and continue tracking your expenses.");
            subText.setStyle("-fx-font-size: 13px; -fx-text-fill: #2c3e50;");

            successCard.getChildren().addAll(successIcon, successText, subText);
            recommendationsContainer.getChildren().add(successCard);
        }
    }

    private void updateSummary() {
        ObservableList<BudgetAnalysis> budgetAnalysis = BackendBridge.getFrontendBudgetAnalysis();

        // Count exceeded budgets
        long exceededCount = budgetAnalysis.stream()
                .filter(ba -> ba.getStatus().equals("Exceeded"))
                .count();
        exceededCountLabel.setText(String.valueOf(exceededCount));

        // Calculate total overspent
        double totalOverspent = budgetAnalysis.stream()
                .filter(ba -> ba.getStatus().equals("Exceeded"))
                .mapToDouble(ba -> {
                    try {
                        return Double.parseDouble(ba.getOverspent().replace("Rs ", "").replace(",", ""));
                    } catch (NumberFormatException e) {
                        return 0.0;
                    }
                })
                .sum();
        totalOverspentLabel.setText(String.format("Rs %,.0f", totalOverspent));

        // Find most overspent category
        Optional<BudgetAnalysis> mostOverspent = budgetAnalysis.stream()
                .filter(ba -> ba.getStatus().equals("Exceeded"))
                .max(Comparator.comparingDouble(ba -> {
                    try {
                        return Double.parseDouble(ba.getOverspent().replace("Rs ", "").replace(",", ""));
                    } catch (NumberFormatException e) {
                        return 0.0;
                    }
                }));

        mostOverspent.ifPresentOrElse(
                ba -> mostOverspentLabel.setText(ba.getCategory()),
                () -> mostOverspentLabel.setText("None")
        );

        // Update summary message
        if (exceededCount > 0) {
            predictionSummaryLabel.setText(String.format(
                    "⚠️ You exceeded %d budget%s by a total of Rs %,.0f. " +
                            "You're likely to face similar challenges this month if spending patterns continue.",
                    exceededCount, exceededCount > 1 ? "s" : "", totalOverspent
            ));
        } else {
            predictionSummaryLabel.setText("✅ Great job managing your budgets! Continue tracking expenses to maintain good financial habits.");
        }
    }

    @FXML
    private void refreshPredictions() {
        // Refresh backend data
        BackendBridge.refreshAllData();
        BackendBridge.recheckAllBudgets();

        loadLastMonthAnalysis();
        setupPredictionChart();
        setupRecommendations();
        updateSummary();
    }

    // Data Model (keep as is)
    public static class BudgetAnalysis {
        private final String category;
        private final String budget;
        private final String spent;
        private final String overspent;
        private final String status;

        public BudgetAnalysis(String category, String budget, String spent, String overspent, String status) {
            this.category = category;
            this.budget = budget;
            this.spent = spent;
            this.overspent = overspent;
            this.status = status;
        }

        public String getCategory() { return category; }
        public String getBudget() { return budget; }
        public String getSpent() { return spent; }
        public String getOverspent() { return overspent; }
        public String getStatus() { return status; }
    }
}