package com.example.expensemanager.models;

public class IncomeRecord {
    private final String source;
    private final String amount;

    public IncomeRecord(String source, String amount) {
        this.source = source;
        this.amount = amount;
    }
    public String getSource() { return source; }
    public String getAmount() { return amount; }
}