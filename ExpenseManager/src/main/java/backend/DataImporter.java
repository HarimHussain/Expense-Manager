// File: backend/DataImporter.java
package backend;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class DataImporter {

    public static void importSampleData() {
        System.out.println("Loading sample data...");

        DataManager dm = DataManager.getInstance();

        // Clear existing data first
        dm.resetAllData();

        // Add default categories
        addDefaultCategories(dm);

        // Add sample budgets
        addSampleBudgets(dm);

        // Add sample income
        addSampleIncome(dm);

        // Add sample expenses based on your January data
        addSampleExpenses(dm);

        System.out.println("Sample data loaded successfully!");
    }

    private static void addDefaultCategories(DataManager dm) {
        String[] categories = {"Food", "Travel", "Bills", "Education", "Others",
                "Shopping", "Entertainment", "Healthcare", "Housing", "Insurance"};

        for (String category : categories) {
            dm.addCategory(category);
        }
    }

    private static void addSampleBudgets(DataManager dm) {
        dm.addBudget(new Budget("Monthly Food Budget", 50000, "Food"));
        dm.addBudget(new Budget("Transportation", 30000, "Travel"));
        dm.addBudget(new Budget("Utility Bills", 20000, "Bills"));
        dm.addBudget(new Budget("Education Expenses", 100000, "Education"));
        dm.addBudget(new Budget("Miscellaneous", 20000, "Others"));
    }

    private static void addSampleIncome(DataManager dm) {
        LocalDate january2026 = LocalDate.of(2026, 1, 1);

        dm.addIncome(new Income("Salary", 300000, january2026, "Monthly Salary"));
        dm.addIncome(new Income("Freelance", 100000, january2026, "Web Development"));
        dm.addIncome(new Income("Bonus", 65021, january2026, "Year End Bonus"));
    }

    private static void addSampleExpenses(DataManager dm) {
        // Based on your January expense data
        LocalDate jan2026 = LocalDate.of(2026, 1, 1);

        // Food expenses (scaled to match your pie chart)
        addExpenses(dm, jan2026, "Food", new double[]{4500, 600, 800, 350, 450, 3200, 2100, 1500, 2800, 3500, 1200, 2800, 300, 2200, 1200, 750, 900, 650, 1100, 450, 2400, 8500, 400, 250, 3500, 8500, 800, 750, 1800, 12500, 9500});

        // Travel expenses
        addExpenses(dm, jan2026, "Travel", new double[]{6500, 850, 4200, 9500, 3200, 4500, 5000, 3000, 25000, 9500, 2000, 4200, 3800});

        // Bills expenses
        addExpenses(dm, jan2026, "Bills", new double[]{2000, 6800, 3800, 12500, 5500, 4500, 8500});

        // Education expenses
        addExpenses(dm, jan2026, "Education", new double[]{75000, 25000, 15000, 8500, 35000, 6500, 12000});

        // Others expenses
        addExpenses(dm, jan2026, "Others", new double[]{18500, 25000, 15000, 4500});

        System.out.println("Added sample expenses for January 2026");
    }

    private static void addExpenses(DataManager dm, LocalDate startDate, String category, double[] amounts) {
        int day = 1;
        for (double amount : amounts) {
            if (day <= 31) { // Ensure we don't exceed days in month
                String name = category + " Expense Day " + day;
                dm.addExpense(new Expense(name, amount, startDate.plusDays(day - 1), category, "Sample data"));
                day++;
            }
        }
    }
}