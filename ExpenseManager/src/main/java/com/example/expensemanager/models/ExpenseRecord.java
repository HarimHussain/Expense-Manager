package com.example.expensemanager.models;

public class ExpenseRecord {
    private final String name;
    private final String amount;
    private final String date;
    private final String category;

    public ExpenseRecord(String name, String amount, String date, String category) {
        this.name = name;
        this.amount = amount;
        this.date = date;
        this.category = category;
    }
    public String getName() { return name; }
    public String getAmount() { return amount; }
    public String getDate() { return date; }
    public String getCategory() { return category; }
}