package backend;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Expense implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private double amount;
    private LocalDate date;
    private String category;
    private String description;
    private LocalDateTime createdAt;

    public Expense(String name, double amount, LocalDate date, String category, String description) {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.amount = amount;
        this.date = date != null ? date : LocalDate.now();
        this.category = category;
        this.description = description;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Helper methods
    public String getAmountFormatted() {
        return String.format("Rs %,.2f", amount);
    }

    public String getDateFormatted() {
        return date.toString();
    }

    @Override
    public String toString() {
        return String.format("Expense{name='%s', amount=%.2f, date=%s, category='%s'}",
                name, amount, date, category);
    }
}