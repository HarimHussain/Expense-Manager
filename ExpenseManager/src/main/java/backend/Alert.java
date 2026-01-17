package backend;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Alert implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private AlertType type;
    private String category;
    private double exceededAmount;
    private String message;
    private LocalDateTime timestamp;
    private boolean isRead;

    public enum AlertType {
        BUDGET_EXCEEDED,
        BUDGET_WARNING,
        LOW_BALANCE,
        RECURRING_EXPENSE,
        SAVINGS_GOAL
    }

    public Alert(AlertType type, String category, double exceededAmount, String message) {
        this.id = java.util.UUID.randomUUID().toString();
        this.type = type;
        this.category = category;
        this.exceededAmount = exceededAmount;
        this.message = message;
        this.timestamp = LocalDateTime.now();
        this.isRead = false;
    }

    // Getters and Setters
    public String getId() { return id; }
    public AlertType getType() { return type; }
    public String getCategory() { return category; }
    public double getExceededAmount() { return exceededAmount; }
    public String getMessage() { return message; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public boolean isRead() { return isRead; }
    public void markAsRead() { this.isRead = true; }

    // Helper methods
    public String getExceededAmountFormatted() {
        return String.format("Rs %,.2f", exceededAmount);
    }

    public String getTimeAgo() {
        long minutes = ChronoUnit.MINUTES.between(timestamp, LocalDateTime.now());
        long hours = ChronoUnit.HOURS.between(timestamp, LocalDateTime.now());
        long days = ChronoUnit.DAYS.between(timestamp, LocalDateTime.now());

        if (minutes < 60) {
            return minutes + " min ago";
        } else if (hours < 24) {
            return hours + " hours ago";
        } else {
            return days + " days ago";
        }
    }

    public String getAlertTypeString() {
        switch (type) {
            case BUDGET_EXCEEDED: return "Budget Exceeded";
            case BUDGET_WARNING: return "Budget Warning";
            case LOW_BALANCE: return "Low Balance";
            case RECURRING_EXPENSE: return "Recurring Expense";
            case SAVINGS_GOAL: return "Savings Goal";
            default: return "Alert";
        }
    }

    @Override
    public String toString() {
        return String.format("Alert{type=%s, category='%s', exceeded=%.2f, time=%s}",
                type, category, exceededAmount, timestamp);
    }
}