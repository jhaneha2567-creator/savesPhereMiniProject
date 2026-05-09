package com.neha.savesphere.model;

public enum Category {
    // Income
    SALARY("Salary", "income", "fa-briefcase"),
    FREELANCE("Freelance", "income", "fa-laptop"),
    INVESTMENT("Investment", "income", "fa-chart-line"),
    BUSINESS("Business", "income", "fa-store"),
    GIFT("Gift", "income", "fa-gift"),
    OTHER_INCOME("Other Income", "income", "fa-plus-circle"),

    // Expense
    FOOD("Food & Dining", "expense", "fa-utensils"),
    TRANSPORT("Transport", "expense", "fa-car"),
    SHOPPING("Shopping", "expense", "fa-shopping-bag"),
    ENTERTAINMENT("Entertainment", "expense", "fa-film"),
    HEALTH("Health & Medical", "expense", "fa-heartbeat"),
    EDUCATION("Education", "expense", "fa-graduation-cap"),
    UTILITIES("Utilities", "expense", "fa-bolt"),
    RENT("Rent & Housing", "expense", "fa-home"),
    INSURANCE("Insurance", "expense", "fa-shield-alt"),
    TRAVEL("Travel", "expense", "fa-plane"),
    PERSONAL("Personal Care", "expense", "fa-user"),
    OTHER_EXPENSE("Other Expense", "expense", "fa-minus-circle");

    private final String displayName;
    private final String type;
    private final String icon;

    Category(String displayName, String type, String icon) {
        this.displayName = displayName;
        this.type = type;
        this.icon = icon;
    }

    public String getDisplayName() { return displayName; }
    public String getType() { return type; }
    public String getIcon() { return icon; }

    public boolean isIncome() { return "income".equals(type); }
    public boolean isExpense() { return "expense".equals(type); }
}
