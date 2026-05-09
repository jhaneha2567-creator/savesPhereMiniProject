package com.neha.savesphere.dto;

import com.neha.savesphere.model.Category;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BudgetDto {

    private Long id;

    @NotNull(message = "Category is required")
    private Category category;

    @NotNull(message = "Budget limit is required")
    @DecimalMin(value = "0.01", message = "Budget must be greater than 0")
    private BigDecimal limitAmount;

    @NotNull(message = "Month is required")
    @Min(1) @Max(12)
    private Integer budgetMonth;

    @NotNull(message = "Year is required")
    @Min(2000)
    private Integer budgetYear;
}
