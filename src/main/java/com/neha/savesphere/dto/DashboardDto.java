package com.neha.savesphere.dto;

import com.neha.savesphere.model.SavingsGoal;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardDto {

    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal totalSavings;
    private BigDecimal monthlyIncome;
    private BigDecimal monthlyExpense;
    private BigDecimal monthlySavings;
    private double savingsRate;

    private List<TransactionDto> recentTransactions;
    private List<BudgetStatusDto> budgetStatuses;

    // Chart data
    private Map<String, BigDecimal> expenseByCategory;
    private Map<String, BigDecimal> incomeByCategory;
    private List<MonthlyTrendDto> monthlyTrends;
    private List<YearlyTrendDto> yearlyTrends;

    // Forecasting
    private BigDecimal forecastedExpense;
    private BigDecimal forecastedIncome;

    // Alerts
    private List<String> alerts;

    // Goals
    private List<SavingsGoal> activeGoals;

    // Recurring
    private List<RecurringTransactionDto> upcomingRecurring;

    private int currentMonth;
    private int currentYear;
    private String currentMonthName;

    // Net worth
    private BigDecimal netWorth;
}
