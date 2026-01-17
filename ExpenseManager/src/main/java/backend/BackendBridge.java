package backend;

import com.example.expensemanager.controllers.AlertsController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import com.example.expensemanager.models.ExpenseRecord;
import com.example.expensemanager.models.IncomeRecord;
import com.example.expensemanager.controllers.PredictionController.BudgetAnalysis;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class BackendBridge {
    private static DataManager dataManager = DataManager.getInstance();

    // Convert backend models to frontend models
    public static ObservableList<Budget> getFrontendBudgets() {
        ObservableList<Budget> observableList = FXCollections.observableArrayList();
        observableList.addAll(dataManager.getAllBudgets());
        return observableList;
    }

    public static ObservableList<AlertsController.Budget> getFrontendBudgetModels() {
        ObservableList<AlertsController.Budget> observableList =
                FXCollections.observableArrayList();

        for (backend.Budget backendBudget : dataManager.getAllBudgets()) {
            AlertsController.Budget frontendBudget =
                    new AlertsController.Budget(
                            backendBudget.getName(),
                            backendBudget.getAmount(),
                            backendBudget.getCategory()
                    );
            observableList.add(frontendBudget);
        }

        return observableList;
    }

    // Monthly statistics methods
    public static Map<String, Number> getMonthlyDashboardStatistics(YearMonth month) {
        Map<String, Number> stats = new HashMap<>();

        // Calculate monthly totals
        double monthlyIncome = dataManager.getTotalIncomeForMonth(month);
        double monthlyExpenses = dataManager.getTotalExpensesForMonth(month);

        stats.put("totalIncome", monthlyIncome);
        stats.put("totalExpenses", monthlyExpenses);
        stats.put("remainingBalance", monthlyIncome - monthlyExpenses);

        return stats;
    }

    public static Map<String, Double> getDailyExpensesForMonth(YearMonth month) {
        Map<String, Double> dailyExpenses = new TreeMap<>();

        for (Expense expense : dataManager.getAllExpenses()) {
            if (YearMonth.from(expense.getDate()).equals(month)) {
                String day = String.format("%02d", expense.getDate().getDayOfMonth());
                dailyExpenses.put(day,
                        dailyExpenses.getOrDefault(day, 0.0) + expense.getAmount());
            }
        }

        // Fill missing days with 0
        int daysInMonth = month.lengthOfMonth();
        for (int day = 1; day <= daysInMonth; day++) {
            String dayStr = String.format("%02d", day);
            if (!dailyExpenses.containsKey(dayStr)) {
                dailyExpenses.put(dayStr, 0.0);
            }
        }

        return dailyExpenses;
    }

    public static Map<String, Double> getCategoryExpensesForMonth(YearMonth month) {
        Map<String, Double> categoryExpenses = new HashMap<>();

        for (Expense expense : dataManager.getAllExpenses()) {
            if (YearMonth.from(expense.getDate()).equals(month)) {
                String category = expense.getCategory();
                categoryExpenses.put(category,
                        categoryExpenses.getOrDefault(category, 0.0) + expense.getAmount());
            }
        }

        return categoryExpenses;
    }

    public static ObservableList<IncomeRecord> getFrontendIncomeRecords() {
        ObservableList<IncomeRecord> observableList = FXCollections.observableArrayList();

        for (Income income : dataManager.getAllIncome()) {
            IncomeRecord record = new IncomeRecord(
                    income.getSource(),
                    income.getAmountFormatted()
            );
            observableList.add(record);
        }

        return observableList;
    }

    public static ObservableList<ExpenseRecord> getFrontendExpenseRecords() {
        ObservableList<ExpenseRecord> observableList = FXCollections.observableArrayList();

        for (Expense expense : dataManager.getAllExpenses()) {
            ExpenseRecord record = new ExpenseRecord(
                    expense.getName(),
                    expense.getAmountFormatted(),
                    expense.getDateFormatted(),
                    expense.getCategory()
            );
            observableList.add(record);
        }

        return observableList;
    }

    public static ObservableList<AlertsController.AlertEntry> getFrontendAlerts() {
        ObservableList<AlertsController.AlertEntry> observableList = FXCollections.observableArrayList();

        for (Alert alert : dataManager.getActiveAlerts()) {
            AlertsController.AlertEntry entry = new AlertsController.AlertEntry(
                    alert.getAlertTypeString(),
                    alert.getCategory(),
                    alert.getExceededAmount(),
                    alert.getTimestamp()
            );
            observableList.add(entry);
        }

        return observableList;
    }

    public static ObservableList<BudgetAnalysis> getFrontendBudgetAnalysis() {
        ObservableList<BudgetAnalysis> observableList = FXCollections.observableArrayList();

        Map<String, Double> categoryExpenses = dataManager.getExpensesByCategory();
        Map<String, Double> categoryBudgets = dataManager.getAllBudgets().stream()
                .collect(Collectors.toMap(Budget::getCategory, Budget::getAmount));

        for (String category : dataManager.getAllCategories()) {
            double budget = categoryBudgets.getOrDefault(category, 0.0);
            double spent = categoryExpenses.getOrDefault(category, 0.0);
            double overspent = Math.max(0, spent - budget);

            String status;
            if (overspent > 0) {
                status = "Exceeded";
            } else if (spent <= budget * 0.8) {
                status = "Under Budget";
            } else {
                status = "Within Budget";
            }

            BudgetAnalysis analysis = new BudgetAnalysis(
                    category,
                    String.format("Rs %,.2f", budget),
                    String.format("Rs %,.2f", spent),
                    String.format("Rs %,.2f", overspent),
                    status
            );

            observableList.add(analysis);
        }

        // Sort by overspent amount
        observableList.sort((a, b) -> {
            double aOverspent = extractDouble(a.getOverspent());
            double bOverspent = extractDouble(b.getOverspent());
            return Double.compare(bOverspent, aOverspent);
        });

        return observableList;
    }

    private static double extractDouble(String amountStr) {
        try {
            return Double.parseDouble(amountStr.replace("Rs ", "").replace(",", ""));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    // Add new records
    public static void addBudget(String name, double amount, String category) {
        Budget budget = new Budget(name, amount, category);
        dataManager.addBudget(budget);
    }

    public static void addIncome(String source, double amount, LocalDate date, String description) {
        Income income = new Income(source, amount, date, description);
        dataManager.addIncome(income);
    }

    public static void addExpense(String name, double amount, LocalDate date, String category, String description) {
        Expense expense = new Expense(name, amount, date, category, description);
        dataManager.addExpense(expense);
    }

    // Delete records
    public static void deleteBudget(String category) {
        Budget budget = dataManager.getBudgetByCategory(category);
        if (budget != null) {
            dataManager.deleteBudget(budget.getId());
        }
    }

    public static void deleteIncome(String source) {
        List<Income> incomes = dataManager.getAllIncome();
        for (Income income : incomes) {
            if (income.getSource().equals(source)) {
                dataManager.deleteIncome(income.getId());
                break;
            }
        }
    }

    public static void deleteExpense(String name) {
        List<Expense> expenses = dataManager.getAllExpenses();
        for (Expense expense : expenses) {
            if (expense.getName().equals(name)) {
                dataManager.deleteExpense(expense.getId());
                break;
            }
        }
    }

    // NEW: Update methods for existing records
    public static void updateBudget(String category, String newName, double newAmount) {
        Budget budget = dataManager.getBudgetByCategory(category);
        if (budget != null) {
            budget.setName(newName);
            budget.setAmount(newAmount);
            dataManager.updateBudget(budget.getId(), budget);
        }
    }

    public static void updateIncome(String oldSource, String newSource, double newAmount, LocalDate date, String description) {
        List<Income> incomes = dataManager.getAllIncome();
        for (Income income : incomes) {
            if (income.getSource().equals(oldSource)) {
                income.setSource(newSource);
                income.setAmount(newAmount);
                income.setDate(date);
                income.setDescription(description);
                dataManager.updateIncome(income.getId(), income);
                break;
            }
        }
    }

    public static void updateExpense(String oldName, String newName, double newAmount, LocalDate date, String category, String description) {
        List<Expense> expenses = dataManager.getAllExpenses();
        for (Expense expense : expenses) {
            if (expense.getName().equals(oldName)) {
                expense.setName(newName);
                expense.setAmount(newAmount);
                expense.setDate(date);
                expense.setCategory(category);
                expense.setDescription(description);
                dataManager.updateExpense(expense.getId(), expense);

                // Recheck alerts for this expense
                dataManager.checkBudgetForExpense(expense);
                break;
            }
        }
    }

    // NEW: Get single record methods
    public static Budget getBudgetByCategory(String category) {
        return dataManager.getBudgetByCategory(category);
    }

    public static Income getIncomeBySource(String source) {
        return dataManager.getAllIncome().stream()
                .filter(i -> i.getSource().equals(source))
                .findFirst()
                .orElse(null);
    }

    public static Expense getExpenseByName(String name) {
        return dataManager.getAllExpenses().stream()
                .filter(e -> e.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    // NEW: Refresh all data method
    public static void refreshAllData() {
        // Force DataManager to reload data
        dataManager.loadAllData();
    }

    // NEW: Recheck all budgets and alerts
    public static void recheckAllBudgets() {
        dataManager.recheckAllBudgets();
    }

    // Dashboard statistics
    public static Map<String, Number> getDashboardStatistics() {
        Map<String, Number> stats = new HashMap<>();

        stats.put("totalIncome", dataManager.getTotalIncome());
        stats.put("totalExpenses", dataManager.getTotalExpenses());
        stats.put("remainingBalance", dataManager.getRemainingBalance());
        stats.put("totalBudgets", dataManager.getAllBudgets().size());
        stats.put("activeAlerts", dataManager.getActiveAlerts().size());

        return stats;
    }

    // Prediction data
    public static Map<String, Double> getPredictionData() {
        return dataManager.predictNextMonthExpenses();
    }

    public static List<String> getRecommendations() {
        return dataManager.getRecommendations();
    }

    // Chart data
    public static Map<String, Double> getMonthlyExpenseTrend() {
        return dataManager.getMonthlyExpenseTrend();
    }

    public static Map<String, Double> getExpenseDistribution() {
        return dataManager.getExpensesByCategory();
    }

    // Clear alerts
    public static void clearAlert(String category) {
        List<Alert> alerts = dataManager.getAllAlerts();
        for (Alert alert : alerts) {
            if (alert.getCategory().equals(category)) {
                dataManager.markAlertAsRead(alert.getId());
                break;
            }
        }
    }

    // Get categories
    public static ObservableList<String> getCategories() {
        ObservableList<String> observableList = FXCollections.observableArrayList();
        observableList.addAll(dataManager.getAllCategories());
        return observableList;
    }

    // Add new category
    public static void addCategory(String category) {
        dataManager.addCategory(category);
    }
}