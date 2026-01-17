package com.example.expensemanager.controllers;

import backend.BackendBridge;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.scene.control.Label;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.control.Alert;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DashboardController {

    @FXML private BarChart<String, Number> expenseChart;
    @FXML private BarChart<String, Number> comparisonChart;
    @FXML private PieChart pieChart;
    @FXML private StackPane pieStackPane;

    @FXML private Label totalIncomeLabel;
    @FXML private Label totalExpenseLabel;
    @FXML private Label remainingBalanceLabel;
    @FXML private Label userNameLabel;
    @FXML private Label selectedMonthLabel;

    @FXML private ComboBox<String> expenseCategoryBox;
    @FXML private ComboBox<String> pieChartCategoryBox;
    @FXML private ComboBox<String> comparisonCategoryBox1;
    @FXML private ComboBox<String> comparisonCategoryBox2;

    private YearMonth currentMonth;
    private ObservableList<String> allCategories;
    private DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy");

    @FXML
    public void initialize() {
        System.out.println("DashboardController initialized");

        // Initialize current month
        currentMonth = YearMonth.now();
        selectedMonthLabel.setText(currentMonth.format(monthFormatter));

        // Load categories
        allCategories = BackendBridge.getCategories();

        // Setup combo boxes
        setupComboBoxes();

        // Load initial data
        loadDashboardData();
    }

    private void setupComboBoxes() {
        // Setup expense chart category filter
        ObservableList<String> expenseCategories = FXCollections.observableArrayList();
        expenseCategories.add("All Categories");
        expenseCategories.addAll(allCategories);
        expenseCategoryBox.setItems(expenseCategories);
        expenseCategoryBox.getSelectionModel().selectFirst();
        expenseCategoryBox.setOnAction(e -> updateExpenseChart());

        // Setup pie chart category filter
        ObservableList<String> pieCategories = FXCollections.observableArrayList();
        pieCategories.add("All Categories");
        pieCategories.addAll(allCategories);
        pieChartCategoryBox.setItems(pieCategories);
        pieChartCategoryBox.getSelectionModel().selectFirst();
        pieChartCategoryBox.setOnAction(e -> updatePieChart());

        // Setup comparison chart category filters
        comparisonCategoryBox1.setItems(allCategories);
        comparisonCategoryBox2.setItems(allCategories);

        // Select default categories for comparison if available
        if (allCategories.size() >= 2) {
            comparisonCategoryBox1.getSelectionModel().select(0);
            comparisonCategoryBox2.getSelectionModel().select(1);
        }

        comparisonCategoryBox1.setOnAction(e -> updateComparisonChart());
        comparisonCategoryBox2.setOnAction(e -> updateComparisonChart());
    }

    private void loadDashboardData() {
        updateStatistics();
        updateExpenseChart();
        updatePieChart();
        updateComparisonChart();
    }

    private void updateStatistics() {
        Map<String, Number> stats = BackendBridge.getMonthlyDashboardStatistics(currentMonth);

        if (stats != null && !stats.isEmpty()) {
            totalIncomeLabel.setText(String.format("Rs %,.0f", stats.get("totalIncome").doubleValue()));
            totalExpenseLabel.setText(String.format("Rs %,.0f", stats.get("totalExpenses").doubleValue()));
            remainingBalanceLabel.setText(String.format("Rs %,.0f", stats.get("remainingBalance").doubleValue()));
        } else {
            // Fallback to overall statistics
            Map<String, Number> overallStats = BackendBridge.getDashboardStatistics();
            totalIncomeLabel.setText(String.format("Rs %,.0f", overallStats.get("totalIncome").doubleValue()));
            totalExpenseLabel.setText(String.format("Rs %,.0f", overallStats.get("totalExpenses").doubleValue()));
            remainingBalanceLabel.setText(String.format("Rs %,.0f", overallStats.get("remainingBalance").doubleValue()));
        }
        userNameLabel.setText("Hi, Salman!");
    }

    private void updateExpenseChart() {
        expenseChart.getData().clear();
        expenseChart.setTitle("Daily Expenses - " + currentMonth.format(monthFormatter));

        String selectedCategory = expenseCategoryBox.getValue();

        // Get daily expenses from backend
        Map<String, Double> dailyExpenses = BackendBridge.getDailyExpensesForMonth(currentMonth);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Daily Expenses");

        if (!dailyExpenses.isEmpty()) {
            if ("All Categories".equals(selectedCategory)) {
                // Show all categories combined
                for (Map.Entry<String, Double> entry : dailyExpenses.entrySet()) {
                    series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
                }
            } else {
                // Filter by category
                Map<String, Double> categoryDailyExpenses = getDailyExpensesByCategory(currentMonth, selectedCategory);
                for (Map.Entry<String, Double> entry : categoryDailyExpenses.entrySet()) {
                    series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
                }
            }
        } else {
            // Sample data if no real data exists
            for (int i = 1; i <= currentMonth.lengthOfMonth(); i++) {
                series.getData().add(new XYChart.Data<>(String.format("%02d", i), Math.random() * 10000));
            }
        }

        expenseChart.getData().add(series);
        expenseChart.setLegendVisible(false);

        // Style the bars
        for (XYChart.Data<String, Number> data : series.getData()) {
            data.getNode().setStyle("-fx-bar-fill: #3498db;");
        }
    }

    private Map<String, Double> getDailyExpensesByCategory(YearMonth month, String category) {
        Map<String, Double> dailyExpenses = new TreeMap<>();

        // Initialize all days with 0
        int daysInMonth = month.lengthOfMonth();
        for (int day = 1; day <= daysInMonth; day++) {
            dailyExpenses.put(String.format("%02d", day), 0.0);
        }

        // Get expenses from backend and filter by category
        Map<String, Double> categoryExpenses = BackendBridge.getCategoryExpensesForMonth(month);
        if (categoryExpenses.containsKey(category)) {
            // For simplicity, we'll distribute the total evenly across days
            double total = categoryExpenses.get(category);
            double dailyAverage = total / daysInMonth;
            for (int day = 1; day <= daysInMonth; day++) {
                dailyExpenses.put(String.format("%02d", day), dailyAverage * (0.8 + Math.random() * 0.4));
            }
        }

        return dailyExpenses;
    }

    private void updatePieChart() {
        pieChart.getData().clear();
        pieChart.setTitle("Expense Distribution - " + currentMonth.format(monthFormatter));

        String selectedCategory = pieChartCategoryBox.getValue();

        // Get category expenses from backend
        Map<String, Double> categoryExpenses = BackendBridge.getCategoryExpensesForMonth(currentMonth);

        if (!categoryExpenses.isEmpty()) {
            double total = categoryExpenses.values().stream().mapToDouble(Double::doubleValue).sum();

            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

            if ("All Categories".equals(selectedCategory)) {
                // Show all categories
                categoryExpenses.entrySet().stream()
                        .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                        .limit(6) // Show top 6 categories
                        .forEach(entry -> {
                            double percentage = (entry.getValue() / total) * 100;
                            pieChartData.add(new PieChart.Data(
                                    String.format("%s (%.1f%%)", entry.getKey(), percentage),
                                    entry.getValue()
                            ));
                        });

                // Add "Others" if there are more categories
                if (categoryExpenses.size() > 6) {
                    double othersTotal = categoryExpenses.entrySet().stream()
                            .skip(6)
                            .mapToDouble(Map.Entry::getValue)
                            .sum();
                    if (othersTotal > 0) {
                        double percentage = (othersTotal / total) * 100;
                        pieChartData.add(new PieChart.Data(
                                String.format("Others (%.1f%%)", percentage),
                                othersTotal
                        ));
                    }
                }
            } else {
                // Show only selected category
                if (categoryExpenses.containsKey(selectedCategory)) {
                    double categoryTotal = categoryExpenses.get(selectedCategory);
                    double otherTotal = total - categoryTotal;

                    pieChartData.add(new PieChart.Data(
                            String.format("%s (%.1f%%)", selectedCategory, (categoryTotal / total) * 100),
                            categoryTotal
                    ));

                    if (otherTotal > 0) {
                        pieChartData.add(new PieChart.Data(
                                String.format("Other Categories (%.1f%%)", (otherTotal / total) * 100),
                                otherTotal
                        ));
                    }
                }
            }

            pieChart.setData(pieChartData);

            // Set colors
            String[] colors = {"#e74c3c", "#3498db", "#2ecc71", "#f39c12", "#9b59b6", "#1abc9c", "#34495e"};
            for (int i = 0; i < pieChartData.size(); i++) {
                pieChartData.get(i).getNode().setStyle("-fx-pie-color: " + colors[i % colors.length] + ";");
            }

        } else {
            // Sample data if no real data exists
            pieChart.getData().addAll(
                    new PieChart.Data("Food (40.4%)", 40.42),
                    new PieChart.Data("Travel (28.5%)", 28.46),
                    new PieChart.Data("Bills (97.1%)", 97.12),
                    new PieChart.Data("Education (29.6%)", 29.57),
                    new PieChart.Data("Others (98.1%)", 98.09)
            );
        }

        // Create doughnut hole effect
        pieStackPane.getChildren().removeIf(node -> node instanceof Circle);
        Circle innerCircle = new Circle(50, Color.WHITE);
        pieStackPane.getChildren().add(innerCircle);

        // Position the circle in center
        innerCircle.setCenterX(pieChart.getWidth() / 2);
        innerCircle.setCenterY(pieChart.getHeight() / 2);

        // Add total label in center
        double totalExpenses = BackendBridge.getDashboardStatistics().get("totalExpenses").doubleValue();
        Label centerLabel = new Label(String.format("Rs %,.0f", totalExpenses));
        centerLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        pieStackPane.getChildren().removeIf(node -> node instanceof Label);
        pieStackPane.getChildren().add(centerLabel);
    }

    private void updateComparisonChart() {
        comparisonChart.getData().clear();
        comparisonChart.setTitle("Category Comparison - " + currentMonth.format(monthFormatter));

        String category1 = comparisonCategoryBox1.getValue();
        String category2 = comparisonCategoryBox2.getValue();

        if (category1 == null || category2 == null || category1.equals(category2)) {
            return;
        }

        // Get category expenses from backend
        Map<String, Double> categoryExpenses = BackendBridge.getCategoryExpensesForMonth(currentMonth);

        XYChart.Series<String, Number> series1 = new XYChart.Series<>();
        series1.setName(category1);

        XYChart.Series<String, Number> series2 = new XYChart.Series<>();
        series2.setName(category2);

        double value1 = categoryExpenses.getOrDefault(category1, 0.0);
        double value2 = categoryExpenses.getOrDefault(category2, 0.0);

        series1.getData().add(new XYChart.Data<>(category1, value1));
        series2.getData().add(new XYChart.Data<>(category2, value2));

        comparisonChart.getData().addAll(series1, series2);

        // Style the bars
        if (!series1.getData().isEmpty()) {
            series1.getData().get(0).getNode().setStyle("-fx-bar-fill: #3498db;");
        }
        if (!series2.getData().isEmpty()) {
            series2.getData().get(0).getNode().setStyle("-fx-bar-fill: #2ecc71;");
        }
    }

    @FXML
    private void refreshDashboard() {
        System.out.println("Refreshing dashboard...");

        // Refresh backend data
        BackendBridge.refreshAllData();

        // Reload all data
        loadDashboardData();
        showAlert("Dashboard Refreshed", "All charts and statistics have been updated.");
    }

    @FXML
    public void previousMonth(ActionEvent actionEvent) {
        currentMonth = currentMonth.minusMonths(1);
        selectedMonthLabel.setText(currentMonth.format(monthFormatter));
        loadDashboardData();
        System.out.println("Switched to previous month: " + currentMonth);
    }

    @FXML
    public void nextMonth(ActionEvent actionEvent) {
        currentMonth = currentMonth.plusMonths(1);
        selectedMonthLabel.setText(currentMonth.format(monthFormatter));
        loadDashboardData();
        System.out.println("Switched to next month: " + currentMonth);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}