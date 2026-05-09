package com.neha.savesphere.dto;

import com.neha.savesphere.model.Category;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BudgetStatusDto {

    private Long budgetId;
    private Category category;
    private BigDecimal limitAmount;
    private BigDecimal spentAmount;
    private BigDecimal remainingAmount;
    private double percentageUsed;
    private boolean overBudget;

    public String getStatusClass() {
        if (percentageUsed >= 100) return "danger";
        if (percentageUsed >= 80) return "warning";
        return "success";
    }
}
