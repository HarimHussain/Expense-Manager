package backend;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Budget implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private double amount;
    private String category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Budget(String name, double amount, String category) {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.amount = amount;
        this.category = category;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Budget(String id, String name, double amount, String category,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.amount = amount;
        this.category = category;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) {
        this.name = name;
        this.updatedAt = LocalDateTime.now();
    }
    public double getAmount() { return amount; }
    public void setAmount(double amount) {
        this.amount = amount;
        this.updatedAt = LocalDateTime.now();
    }
    public String getCategory() { return category; }
    public void setCategory(String category) {
        this.category = category;
        this.updatedAt = LocalDateTime.now();
    }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // Helper methods
    public String getAmountFormatted() {
        return String.format("Rs %,.2f", amount);
    }

    @Override
    public String toString() {
        return String.format("Budget{name='%s', amount=%.2f, category='%s'}", name, amount, category);
    }
}