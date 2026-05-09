package com.neha.savesphere.service;

import com.neha.savesphere.dto.BudgetDto;
import com.neha.savesphere.dto.BudgetStatusDto;
import com.neha.savesphere.model.Budget;
import com.neha.savesphere.model.Category;
import com.neha.savesphere.model.User;
import com.neha.savesphere.repository.BudgetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionService transactionService;

    @Transactional
    public Budget save(BudgetDto dto, User user) {
        // Upsert: if budget for same category/month/year exists, update it
        Budget budget = budgetRepository
                .findByUserAndCategoryAndBudgetMonthAndBudgetYear(
                        user, dto.getCategory(), dto.getBudgetMonth(), dto.getBudgetYear())
                .orElse(Budget.builder().user(user).build());

        budget.setCategory(dto.getCategory());
        budget.setLimitAmount(dto.getLimitAmount());
        budget.setBudgetMonth(dto.getBudgetMonth());
        budget.setBudgetYear(dto.getBudgetYear());
        return budgetRepository.save(budget);
    }

    @Transactional
    public void delete(Long id, User user) {
        Budget budget = budgetRepository.findById(id)
                .filter(b -> b.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Budget not found"));
        budgetRepository.delete(budget);
    }

    public List<Budget> getBudgetsForMonth(User user, int month, int year) {
        return budgetRepository.findByUserAndBudgetMonthAndBudgetYear(user, month, year);
    }

    public List<BudgetStatusDto> getBudgetStatuses(User user, int month, int year) {
        List<Budget> budgets = getBudgetsForMonth(user, month, year);
        return budgets.stream().map(b -> {
            BigDecimal spent = transactionService.getCategorySpendForMonth(user, b.getCategory(), month, year);
            BigDecimal remaining = b.getLimitAmount().subtract(spent);
            double pct = b.getLimitAmount().compareTo(BigDecimal.ZERO) == 0 ? 0 :
                    spent.divide(b.getLimitAmount(), 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100)).doubleValue();
            return BudgetStatusDto.builder()
                    .budgetId(b.getId())
                    .category(b.getCategory())
                    .limitAmount(b.getLimitAmount())
                    .spentAmount(spent)
                    .remainingAmount(remaining)
                    .percentageUsed(Math.min(pct, 100.0))
                    .overBudget(spent.compareTo(b.getLimitAmount()) > 0)
                    .build();
        }).collect(Collectors.toList());
    }

    public BudgetDto toDto(Budget b) {
        return BudgetDto.builder()
                .id(b.getId())
                .category(b.getCategory())
                .limitAmount(b.getLimitAmount())
                .budgetMonth(b.getBudgetMonth())
                .budgetYear(b.getBudgetYear())
                .build();
    }

    public Budget findByIdAndUser(Long id, User user) {
        return budgetRepository.findById(id)
                .filter(b -> b.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Budget not found"));
    }
}
