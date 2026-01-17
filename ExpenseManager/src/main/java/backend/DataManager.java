package backend;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class DataManager {
    private List<Budget> budgets;
    private List<Income> incomes;
    private List<Expense> expenses;
    private List<Alert> alerts;
    private List<String> categories;

    private static DataManager instance;

    private DataManager() {
        loadAllData();
    }

    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    // Make loadAllData public so BackendBridge can call it
    public void loadAllData() {
        budgets = FileHandler.loadBudgets();
        incomes = FileHandler.loadIncome();
        expenses = FileHandler.loadExpenses();
        alerts = FileHandler.loadAlerts();
        categories = FileHandler.loadCategories();

        // Initialize default categories if empty
        if (categories.isEmpty()) {
            categories.addAll(Arrays.asList("Food", "Travel", "Bills", "Education", "Others",
                    "Shopping", "Entertainment", "Healthcare", "Housing", "Insurance"));
            FileHandler.saveCategories(categories);
        }
    }

    private void saveAllData() {
        FileHandler.saveBudgets(budgets);
        FileHandler.saveIncome(incomes);
        FileHandler.saveExpenses(expenses);
        FileHandler.saveAlerts(alerts);
        FileHandler.saveCategories(categories);
    }

    // Budget operations
    public void addBudget(Budget budget) {
        budgets.add(budget);
        saveAllData();
    }

    public void updateBudget(String id, Budget updatedBudget) {
        for (int i = 0; i < budgets.size(); i++) {
            if (budgets.get(i).getId().equals(id)) {
                budgets.set(i, updatedBudget);
                saveAllData();
                return;
            }
        }
    }

    public void deleteBudget(String id) {
        budgets.removeIf(b -> b.getId().equals(id));
        saveAllData();
    }

    public List<Budget> getAllBudgets() {
        return new ArrayList<>(budgets);
    }

    public Budget getBudgetByCategory(String category) {
        return budgets.stream()
                .filter(b -> b.getCategory().equalsIgnoreCase(category))
                .findFirst()
                .orElse(null);
    }

    // Income operations
    public void addIncome(Income income) {
        incomes.add(income);
        saveAllData();
    }

    public void updateIncome(String id, Income updatedIncome) {
        for (int i = 0; i < incomes.size(); i++) {
            if (incomes.get(i).getId().equals(id)) {
                incomes.set(i, updatedIncome);
                saveAllData();
                return;
            }
        }
    }

    public void deleteIncome(String id) {
        incomes.removeIf(i -> i.getId().equals(id));
        saveAllData();
    }

    public List<Income> getAllIncome() {
        return new ArrayList<>(incomes);
    }

    public double getTotalIncome() {
        return incomes.stream()
                .mapToDouble(Income::getAmount)
                .sum();
    }

    public double getTotalIncomeForMonth(YearMonth yearMonth) {
        return incomes.stream()
                .filter(i -> {
                    LocalDate date = i.getDate();
                    return YearMonth.from(date).equals(yearMonth);
                })
                .mapToDouble(Income::getAmount)
                .sum();
    }

    // Expense operations
    public void addExpense(Expense expense) {
        expenses.add(expense);
        checkBudgetForExpense(expense);
        saveAllData();
    }

    public void updateExpense(String id, Expense updatedExpense) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId().equals(id)) {
                expenses.set(i, updatedExpense);
                saveAllData();
                return;
            }
        }
    }

    public void deleteExpense(String id) {
        expenses.removeIf(e -> e.getId().equals(id));
        saveAllData();
    }

    public List<Expense> getAllExpenses() {
        return new ArrayList<>(expenses);
    }

    public double getTotalExpenses() {
        return expenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public double getTotalExpensesForMonth(YearMonth yearMonth) {
        return expenses.stream()
                .filter(e -> {
                    LocalDate date = e.getDate();
                    return YearMonth.from(date).equals(yearMonth);
                })
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public double getExpensesByCategory(String category) {
        return expenses.stream()
                .filter(e -> e.getCategory().equalsIgnoreCase(category))
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public Map<String, Double> getExpensesByCategory() {
        Map<String, Double> categoryTotals = new HashMap<>();

        for (Expense expense : expenses) {
            String category = expense.getCategory();
            categoryTotals.put(category,
                    categoryTotals.getOrDefault(category, 0.0) + expense.getAmount());
        }

        return categoryTotals;
    }

    public Map<String, Double> getExpensesByCategoryForMonth(YearMonth month) {
        Map<String, Double> categoryTotals = new HashMap<>();

        for (Expense expense : expenses) {
            if (YearMonth.from(expense.getDate()).equals(month)) {
                String category = expense.getCategory();
                categoryTotals.put(category,
                        categoryTotals.getOrDefault(category, 0.0) + expense.getAmount());
            }
        }

        return categoryTotals;
    }

    // Alert operations - Make this method public
    public void checkBudgetForExpense(Expense expense) {
        Budget budget = getBudgetByCategory(expense.getCategory());

        if (budget != null) {
            // Calculate total spent in this category
            double totalSpent = expenses.stream()
                    .filter(e -> e.getCategory().equals(expense.getCategory()))
                    .mapToDouble(Expense::getAmount)
                    .sum();

            if (totalSpent > budget.getAmount()) {
                double exceededAmount = totalSpent - budget.getAmount();

                String message = String.format(
                        "You exceeded your %s budget after adding '%s' (Rs %,.2f)",
                        expense.getCategory(), expense.getName(), expense.getAmount()
                );

                Alert alert = new Alert(
                        Alert.AlertType.BUDGET_EXCEEDED,
                        expense.getCategory(),
                        exceededAmount,
                        message
                );

                alerts.add(alert);
                saveAllData(); // Save immediately to persist alert
            } else if (totalSpent > budget.getAmount() * 0.8) {
                // Warning when reaching 80% of budget
                String message = String.format(
                        "You've used %.0f%% of your %s budget. Current spending: Rs %,.2f",
                        (totalSpent / budget.getAmount()) * 100,
                        expense.getCategory(),
                        totalSpent
                );

                Alert alert = new Alert(
                        Alert.AlertType.BUDGET_WARNING,
                        expense.getCategory(),
                        0,
                        message
                );

                alerts.add(alert);
                saveAllData(); // Save immediately to persist alert
            }
        }
    }

    // NEW: Recheck all budgets
    public void recheckAllBudgets() {
        // Clear existing alerts
        List<Alert> newAlerts = new ArrayList<>();

        // Check each budget category
        for (Budget budget : budgets) {
            String category = budget.getCategory();
            double totalSpent = expenses.stream()
                    .filter(e -> e.getCategory().equals(category))
                    .mapToDouble(Expense::getAmount)
                    .sum();

            if (totalSpent > budget.getAmount()) {
                double exceededAmount = totalSpent - budget.getAmount();

                String message = String.format(
                        "You exceeded your %s budget. Current spending: Rs %,.2f",
                        category, totalSpent
                );

                Alert alert = new Alert(
                        Alert.AlertType.BUDGET_EXCEEDED,
                        category,
                        exceededAmount,
                        message
                );

                newAlerts.add(alert);
            } else if (totalSpent > budget.getAmount() * 0.8) {
                String message = String.format(
                        "You've used %.0f%% of your %s budget. Current spending: Rs %,.2f",
                        (totalSpent / budget.getAmount()) * 100,
                        category,
                        totalSpent
                );

                Alert alert = new Alert(
                        Alert.AlertType.BUDGET_WARNING,
                        category,
                        0,
                        message
                );

                newAlerts.add(alert);
            }
        }

        // Replace old alerts with new ones
        alerts.clear();
        alerts.addAll(newAlerts);
        saveAllData();
    }

    public List<Alert> getActiveAlerts() {
        return alerts.stream()
                .filter(a -> !a.isRead())
                .sorted((a1, a2) -> a2.getTimestamp().compareTo(a1.getTimestamp()))
                .collect(Collectors.toList());
    }

    public List<Alert> getAllAlerts() {
        return new ArrayList<>(alerts);
    }

    public void markAlertAsRead(String alertId) {
        for (Alert alert : alerts) {
            if (alert.getId().equals(alertId)) {
                alert.markAsRead();
                break;
            }
        }
        saveAllData();
    }

    public void clearAllAlerts() {
        alerts.clear();
        saveAllData();
    }

    // Category operations
    public void addCategory(String category) {
        if (!categories.contains(category)) {
            categories.add(category);
            saveAllData();
        }
    }

    public void removeCategory(String category) {
        categories.remove(category);
        saveAllData();
    }

    public List<String> getAllCategories() {
        return new ArrayList<>(categories);
    }

    // Dashboard data
    public double getRemainingBalance() {
        return getTotalIncome() - getTotalExpenses();
    }

    public double getRemainingBalanceForMonth(YearMonth yearMonth) {
        return getTotalIncomeForMonth(yearMonth) - getTotalExpensesForMonth(yearMonth);
    }

    public Map<String, Double> getMonthlyExpenseTrend() {
        Map<String, Double> monthlyTrend = new TreeMap<>();

        for (Expense expense : expenses) {
            String month = expense.getDate().getMonth().toString() + " " + expense.getDate().getYear();
            monthlyTrend.put(month,
                    monthlyTrend.getOrDefault(month, 0.0) + expense.getAmount());
        }

        return monthlyTrend;
    }

    // Prediction logic
    public Map<String, Double> predictNextMonthExpenses() {
        Map<String, Double> predictions = new HashMap<>();
        Map<String, Double> currentMonthTotals = getExpensesByCategory();
        YearMonth currentMonth = YearMonth.now();
        YearMonth lastMonth = currentMonth.minusMonths(1);

        // Simple prediction: average of last 2 months with 5% increase
        for (String category : categories) {
            double lastMonthCat = expenses.stream()
                    .filter(e -> {
                        LocalDate date = e.getDate();
                        return YearMonth.from(date).equals(lastMonth) &&
                                e.getCategory().equals(category);
                    })
                    .mapToDouble(Expense::getAmount)
                    .sum();

            double currentMonthCat = expenses.stream()
                    .filter(e -> {
                        LocalDate date = e.getDate();
                        return YearMonth.from(date).equals(currentMonth) &&
                                e.getCategory().equals(category);
                    })
                    .mapToDouble(Expense::getAmount)
                    .sum();

            if (lastMonthCat > 0 || currentMonthCat > 0) {
                double avg = (lastMonthCat + currentMonthCat) / 2;
                predictions.put(category, avg * 1.05); // 5% increase
            }
        }

        return predictions;
    }

    public List<String> getRecommendations() {
        List<String> recommendations = new ArrayList<>();
        Map<String, Double> categoryExpenses = getExpensesByCategory();
        Map<String, Double> categoryBudgets = budgets.stream()
                .collect(Collectors.toMap(Budget::getCategory, Budget::getAmount));

        for (String category : categoryExpenses.keySet()) {
            double spent = categoryExpenses.get(category);
            Double budget = categoryBudgets.get(category);

            if (budget != null) {
                double percentage = (spent / budget) * 100;

                if (percentage > 100) {
                    recommendations.add(String.format(
                            "⚠️ %s budget exceeded by %.1f%% (Rs %,.2f over budget)",
                            category, percentage - 100, spent - budget
                    ));
                } else if (percentage > 80) {
                    recommendations.add(String.format(
                            "⚠️ %s budget nearly used up (%.1f%% used)",
                            category, percentage
                    ));
                }
            }
        }

        // Add general recommendations
        double remainingBalance = getRemainingBalance();
        if (remainingBalance < 0) {
            recommendations.add("🚨 Your expenses exceed your income! Consider cutting costs.");
        } else if (remainingBalance < getTotalIncome() * 0.1) {
            recommendations.add("💰 Low savings this month. Try to save at least 10% of income.");
        }

        return recommendations;
    }

    // Backup and restore
    public void backupData() {
        FileHandler.backupData();
    }

    public void resetAllData() {
        budgets.clear();
        incomes.clear();
        expenses.clear();
        alerts.clear();
        saveAllData();
    }
}