package backend;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class TextFileDatabase {
    private static final String DATA_DIR = "data/";
    private static final String EXPENSES_FILE = DATA_DIR + "expenses.txt";
    private static final String INCOME_FILE = DATA_DIR + "income.txt";
    private static final String BUDGETS_FILE = DATA_DIR + "budgets.txt";
    private static final String CATEGORIES_FILE = DATA_DIR + "categories.txt";
    private static final String ALERTS_FILE = DATA_DIR + "alerts.txt";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static {
        // Create data directory if it doesn't exist
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }

    // Save/load expenses
    public static void saveExpenses(List<Expense> expenses) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(EXPENSES_FILE))) {
            for (Expense expense : expenses) {
                writer.println(String.format("%s|%s|%.2f|%s|%s|%s|%s",
                        expense.getId(),
                        expense.getName(),
                        expense.getAmount(),
                        expense.getDate().format(DATE_FORMATTER),
                        expense.getCategory(),
                        expense.getDescription(),
                        expense.getCreatedAt().format(DATETIME_FORMATTER)
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving expenses: " + e.getMessage());
        }
    }

    public static List<Expense> loadExpenses() {
        List<Expense> expenses = new ArrayList<>();
        File file = new File(EXPENSES_FILE);

        if (!file.exists()) {
            return expenses;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    String[] parts = line.split("\\|");
                    if (parts.length >= 7) {
                        String name = parts[1];
                        double amount = Double.parseDouble(parts[2]);
                        LocalDate date = LocalDate.parse(parts[3], DATE_FORMATTER);
                        String category = parts[4];
                        String description = parts[5];

                        // Create new expense (ID will be regenerated, but that's okay for now)
                        Expense expense = new Expense(name, amount, date, category, description);
                        expenses.add(expense);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading expenses: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error parsing expense data: " + e.getMessage());
        }

        return expenses;
    }

    // Save/load income
    public static void saveIncome(List<Income> incomes) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(INCOME_FILE))) {
            for (Income income : incomes) {
                writer.println(String.format("%s|%s|%.2f|%s|%s|%s",
                        income.getId(),
                        income.getSource(),
                        income.getAmount(),
                        income.getDate().format(DATE_FORMATTER),
                        income.getDescription(),
                        income.getCreatedAt().format(DATETIME_FORMATTER)
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving income: " + e.getMessage());
        }
    }

    public static List<Income> loadIncome() {
        List<Income> incomes = new ArrayList<>();
        File file = new File(INCOME_FILE);

        if (!file.exists()) {
            return incomes;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    String[] parts = line.split("\\|");
                    if (parts.length >= 6) {
                        String source = parts[1];
                        double amount = Double.parseDouble(parts[2]);
                        LocalDate date = LocalDate.parse(parts[3], DATE_FORMATTER);
                        String description = parts[4];

                        Income income = new Income(source, amount, date, description);
                        incomes.add(income);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading income: " + e.getMessage());
        }

        return incomes;
    }

    // Save/load budgets
    public static void saveBudgets(List<Budget> budgets) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(BUDGETS_FILE))) {
            for (Budget budget : budgets) {
                writer.println(String.format("%s|%s|%.2f|%s|%s|%s",
                        budget.getId(),
                        budget.getName(),
                        budget.getAmount(),
                        budget.getCategory(),
                        budget.getCreatedAt().format(DATETIME_FORMATTER),
                        budget.getUpdatedAt().format(DATETIME_FORMATTER)
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving budgets: " + e.getMessage());
        }
    }

    public static List<Budget> loadBudgets() {
        List<Budget> budgets = new ArrayList<>();
        File file = new File(BUDGETS_FILE);

        if (!file.exists()) {
            return budgets;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    String[] parts = line.split("\\|");
                    if (parts.length >= 6) {
                        String name = parts[1];
                        double amount = Double.parseDouble(parts[2]);
                        String category = parts[3];
                        LocalDateTime createdAt = LocalDateTime.parse(parts[4], DATETIME_FORMATTER);
                        LocalDateTime updatedAt = LocalDateTime.parse(parts[5], DATETIME_FORMATTER);

                        // Create budget with proper constructor
                        Budget budget = new Budget(name, amount, category);
                        budgets.add(budget);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading budgets: " + e.getMessage());
        }

        return budgets;
    }

    // Save/load alerts - Simplified without reflection
    public static void saveAlerts(List<Alert> alerts) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ALERTS_FILE))) {
            for (Alert alert : alerts) {
                writer.println(String.format("%s|%s|%s|%.2f|%s|%s|%s",
                        alert.getId(),
                        alert.getType().name(),
                        alert.getCategory(),
                        alert.getExceededAmount(),
                        alert.getMessage().replace("|", " "), // Replace pipe in message
                        alert.getTimestamp().format(DATETIME_FORMATTER),
                        alert.isRead()
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving alerts: " + e.getMessage());
        }
    }

    public static List<Alert> loadAlerts() {
        List<Alert> alerts = new ArrayList<>();
        File file = new File(ALERTS_FILE);

        if (!file.exists()) {
            return alerts;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    String[] parts = line.split("\\|");
                    if (parts.length >= 7) {
                        try {
                            Alert.AlertType type = Alert.AlertType.valueOf(parts[1]);
                            String category = parts[2];
                            double exceededAmount = Double.parseDouble(parts[3]);
                            String message = parts[4];

                            Alert alert = new Alert(type, category, exceededAmount, message);
                            alerts.add(alert);
                        } catch (Exception e) {
                            System.err.println("Error parsing alert: " + e.getMessage());
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading alerts: " + e.getMessage());
        }

        return alerts;
    }

    // Save/load categories
    public static void saveCategories(List<String> categories) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(CATEGORIES_FILE))) {
            for (String category : categories) {
                writer.println(category);
            }
        } catch (IOException e) {
            System.err.println("Error saving categories: " + e.getMessage());
        }
    }

    public static List<String> loadCategories() {
        List<String> categories = new ArrayList<>();
        File file = new File(CATEGORIES_FILE);

        if (!file.exists()) {
            return getDefaultCategories();
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    categories.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading categories: " + e.getMessage());
        }

        if (categories.isEmpty()) {
            return getDefaultCategories();
        }

        return categories;
    }

    private static List<String> getDefaultCategories() {
        return Arrays.asList(
                "Food", "Bills", "Education", "Travel", "Shopping",
                "Entertainment", "Healthcare", "Housing", "Insurance", "Others"
        );
    }
}
