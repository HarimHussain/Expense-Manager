package backend;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    private static final String DATA_DIR = "data/";
    private static final String BUDGETS_FILE = DATA_DIR + "budgets.txt";
    private static final String INCOME_FILE = DATA_DIR + "income.txt";
    private static final String EXPENSES_FILE = DATA_DIR + "expenses.txt";
    private static final String ALERTS_FILE = DATA_DIR + "alerts.txt";
    private static final String CATEGORIES_FILE = DATA_DIR + "categories.txt";
    private static final String IMPORT_FILE = "Jan Expense.txt";

    static {
        // Create data directory if it doesn't exist
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        // Check if data files don't exist and import file exists
        File expensesFile = new File(EXPENSES_FILE);
        if (!expensesFile.exists()) {
            importFromTextFile();
        }
    }

    private static void importFromTextFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(IMPORT_FILE))) {
            List<Expense> expenses = new ArrayList<>();
            String line;

            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    String[] parts = line.split(",");
                    if (parts.length >= 4) {
                        String name = parts[0].trim();
                        double amount = Double.parseDouble(parts[1].trim());
                        LocalDate date = LocalDate.parse(parts[2].trim(), dateFormatter);
                        String category = parts[3].trim();
                        String description = parts.length > 4 ? parts[4].trim() : "";

                        Expense expense = new Expense(name, amount, date, category, description);
                        expenses.add(expense);
                    }
                }
            }

            // Save the imported expenses
            if (!expenses.isEmpty()) {
                TextFileDatabase.saveExpenses(expenses);
                System.out.println("Imported " + expenses.size() + " expenses from text file.");
            }

        } catch (IOException e) {
            System.err.println("Error importing from text file: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error parsing data: " + e.getMessage());
        }
    }

    // Save/load methods remain the same...
    public static void saveBudgets(List<Budget> budgets) {
        TextFileDatabase.saveBudgets(budgets);
    }

    public static List<Budget> loadBudgets() {
        return TextFileDatabase.loadBudgets();
    }

    public static void saveIncome(List<Income> incomes) {
        TextFileDatabase.saveIncome(incomes);
    }

    public static List<Income> loadIncome() {
        return TextFileDatabase.loadIncome();
    }

    public static void saveExpenses(List<Expense> expenses) {
        TextFileDatabase.saveExpenses(expenses);
    }

    public static List<Expense> loadExpenses() {
        return TextFileDatabase.loadExpenses();
    }

    public static void saveAlerts(List<Alert> alerts) {
        TextFileDatabase.saveAlerts(alerts);
    }

    public static List<Alert> loadAlerts() {
        return TextFileDatabase.loadAlerts();
    }

    public static void saveCategories(List<String> categories) {
        TextFileDatabase.saveCategories(categories);
    }

    public static List<String> loadCategories() {
        return TextFileDatabase.loadCategories();
    }

    // Backup method
    public static void backupData() {
        String backupDir = "backup/" + System.currentTimeMillis() + "/";
        new File(backupDir).mkdirs();

        copyFile(BUDGETS_FILE, backupDir + "budgets.txt");
        copyFile(INCOME_FILE, backupDir + "income.txt");
        copyFile(EXPENSES_FILE, backupDir + "expenses.txt");
        copyFile(ALERTS_FILE, backupDir + "alerts.txt");
        copyFile(CATEGORIES_FILE, backupDir + "categories.txt");
    }

    private static void copyFile(String sourcePath, String destPath) {
        try (InputStream in = new FileInputStream(sourcePath);
             OutputStream out = new FileOutputStream(destPath)) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
        } catch (IOException e) {
            // Ignore if file doesn't exist
        }
    }
}
