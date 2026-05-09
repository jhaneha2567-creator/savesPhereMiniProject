package com.neha.savesphere.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserSettingsDto {
    private String currencySymbol;
    private String currencyCode;
    private int fiscalYearStartMonth;
    private boolean darkMode;
    private boolean emailAlerts;
    private boolean budgetAlerts;
}
