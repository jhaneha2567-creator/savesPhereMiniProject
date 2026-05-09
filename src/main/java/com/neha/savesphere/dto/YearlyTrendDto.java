package com.neha.savesphere.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class YearlyTrendDto {
    private int year;
    private BigDecimal income;
    private BigDecimal expense;
    private BigDecimal savings;
}
