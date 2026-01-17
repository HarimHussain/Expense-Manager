package backend;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Income implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String source;
    private double amount;
    private LocalDate date;
    private String description;
    private LocalDateTime createdAt;

    public Income(String source, double amount, LocalDate date, String description) {
        this.id = java.util.UUID.randomUUID().toString();
        this.source = source;
        this.amount = amount;
        this.date = date != null ? date : LocalDate.now();
        this.description = description;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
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
        return String.format("Income{source='%s', amount=%.2f, date=%s}", source, amount, date);
    }
}