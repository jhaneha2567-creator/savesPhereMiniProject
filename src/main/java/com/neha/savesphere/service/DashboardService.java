package com.neha.savesphere.service;

import com.neha.savesphere.dto.*;
import com.neha.savesphere.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TransactionService transactionService;
    private final BudgetService budgetService;
    private final SavingsGoalService goalService;
    private final RecurringTransactionService recurringService;

    public DashboardDto buildDashboard(User user) {
        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        int year = now.getYear();

        BigDecimal totalIncome = transactionService.getTotalByType(user, TransactionType.INCOME);
        BigDecimal totalExpense = transactionService.getTotalByType(user, TransactionType.EXPENSE);
        BigDecimal totalSavings = totalIncome.subtract(totalExpense);

        BigDecimal monthlyIncome = transactionService.getMonthlyTotalByType(user, TransactionType.INCOME, month, year);
        BigDecimal monthlyExpense = transactionService.getMonthlyTotalByType(user, TransactionType.EXPENSE, month, year);
        BigDecimal monthlySavings = monthlyIncome.subtract(monthlyExpense);

        double savingsRate = monthlyIncome.compareTo(BigDecimal.ZERO) == 0 ? 0 :
                monthlySavings.divide(monthlyIncome, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).doubleValue();

        Map<String, BigDecimal> expenseByCategory = new LinkedHashMap<>();
        transactionService.getExpenseByCategoryForMonth(user, month, year)
                .forEach(row -> expenseByCategory.put(((Category) row[0]).getDisplayName(), (BigDecimal) row[1]));

        Map<String, BigDecimal> incomeByCategory = new LinkedHashMap<>();
        transactionService.getIncomeByCategoryForMonth(user, month, year)
                .forEach(row -> incomeByCategory.put(((Category) row[0]).getDisplayName(), (BigDecimal) row[1]));

        List<MonthlyTrendDto> trends = buildMonthlyTrends(user, 6);
        List<YearlyTrendDto> yearlyTrends = buildYearlyTrends(user);

        // Forecasting: simple moving average of last 3 months
        BigDecimal forecastedExpense = forecastNextMonth(user, TransactionType.EXPENSE, now);
        BigDecimal forecastedIncome = forecastNextMonth(user, TransactionType.INCOME, now);

        // Alerts
        List<String> alerts = buildAlerts(user, month, year, monthlyExpense);

        List<TransactionDto> recent = transactionService.getRecentTransactions(user, 5)
                .stream().map(transactionService::toDto).collect(Collectors.toList());

        List<BudgetStatusDto> budgetStatuses = budgetService.getBudgetStatuses(user, month, year);
        List<SavingsGoal> activeGoals = goalService.getActiveGoals(user);

        List<RecurringTransactionDto> upcoming = recurringService.getActive(user).stream()
                .limit(5).map(recurringService::toDto).collect(Collectors.toList());

        String monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);

        return DashboardDto.builder()
                .totalIncome(totalIncome).totalExpense(totalExpense).totalSavings(totalSavings)
                .monthlyIncome(monthlyIncome).monthlyExpense(monthlyExpense).monthlySavings(monthlySavings)
                .savingsRate(Math.max(savingsRate, 0))
                .expenseByCategory(expenseByCategory).incomeByCategory(incomeByCategory)
                .monthlyTrends(trends).yearlyTrends(yearlyTrends)
                .forecastedExpense(forecastedExpense).forecastedIncome(forecastedIncome)
                .alerts(alerts).activeGoals(activeGoals).upcomingRecurring(upcoming)
                .recentTransactions(recent).budgetStatuses(budgetStatuses)
                .currentMonth(month).currentYear(year).currentMonthName(monthName)
                .netWorth(totalSavings)
                .build();
    }

    private List<MonthlyTrendDto> buildMonthlyTrends(User user, int months) {
        Map<String, BigDecimal> incomeMap = new LinkedHashMap<>();
        Map<String, BigDecimal> expenseMap = new LinkedHashMap<>();
        transactionService.getMonthlyTrends(user, TransactionType.INCOME)
                .forEach(row -> incomeMap.put(row[1] + "-" + String.format("%02d", row[0]), (BigDecimal) row[2]));
        transactionService.getMonthlyTrends(user, TransactionType.EXPENSE)
                .forEach(row -> expenseMap.put(row[1] + "-" + String.format("%02d", row[0]), (BigDecimal) row[2]));

        List<MonthlyTrendDto> trends = new ArrayList<>();
        LocalDate cursor = LocalDate.now().withDayOfMonth(1);
        for (int i = months - 1; i >= 0; i--) {
            LocalDate d = cursor.minusMonths(i);
            String key = d.getYear() + "-" + String.format("%02d", d.getMonthValue());
            String label = Month.of(d.getMonthValue()).getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + d.getYear();
            BigDecimal inc = incomeMap.getOrDefault(key, BigDecimal.ZERO);
            BigDecimal exp = expenseMap.getOrDefault(key, BigDecimal.ZERO);
            trends.add(MonthlyTrendDto.builder().monthLabel(label).income(inc).expense(exp).savings(inc.subtract(exp)).build());
        }
        return trends;
    }

    private List<YearlyTrendDto> buildYearlyTrends(User user) {
        return transactionService.getYearlyTotals(user).stream().map(row -> {
            BigDecimal inc = (BigDecimal) row[1];
            BigDecimal exp = (BigDecimal) row[2];
            return YearlyTrendDto.builder()
                    .year(((Number) row[0]).intValue())
                    .income(inc).expense(exp).savings(inc.subtract(exp)).build();
        }).collect(Collectors.toList());
    }

    private BigDecimal forecastNextMonth(User user, TransactionType type, LocalDate now) {
        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;
        for (int i = 1; i <= 3; i++) {
            LocalDate d = now.minusMonths(i);
            BigDecimal val = transactionService.getMonthlyTotalByType(user, type, d.getMonthValue(), d.getYear());
            if (val.compareTo(BigDecimal.ZERO) > 0) { sum = sum.add(val); count++; }
        }
        return count == 0 ? BigDecimal.ZERO : sum.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    private List<String> buildAlerts(User user, int month, int year, BigDecimal monthlyExpense) {
        List<String> alerts = new ArrayList<>();
        // Budget overspend alerts
        budgetService.getBudgetStatuses(user, month, year).forEach(b -> {
            if (b.isOverBudget()) {
                alerts.add("⚠️ Over budget on " + b.getCategory().getDisplayName() +
                        " by ₹" + b.getSpentAmount().subtract(b.getLimitAmount()).toPlainString());
            } else if (b.getPercentageUsed() >= 80) {
                alerts.add("🔔 " + b.getCategory().getDisplayName() + " budget is " +
                        String.format("%.0f", b.getPercentageUsed()) + "% used");
            }
        });
        // Spike detection: current month vs avg of last 3 months
        LocalDate now = LocalDate.now();
        BigDecimal avg = BigDecimal.ZERO;
        int cnt = 0;
        for (int i = 1; i <= 3; i++) {
            LocalDate d = now.minusMonths(i);
            BigDecimal v = transactionService.getMonthlyTotalByType(user, TransactionType.EXPENSE, d.getMonthValue(), d.getYear());
            if (v.compareTo(BigDecimal.ZERO) > 0) { avg = avg.add(v); cnt++; }
        }
        if (cnt > 0) {
            avg = avg.divide(BigDecimal.valueOf(cnt), 2, RoundingMode.HALF_UP);
            if (avg.compareTo(BigDecimal.ZERO) > 0 && monthlyExpense.compareTo(avg.multiply(BigDecimal.valueOf(1.3))) > 0) {
                alerts.add("📈 Unusual spending detected — this month is 30%+ above your average");
            }
        }
        return alerts;
    }
}
