package com.neha.savesphere.service;

import com.neha.savesphere.dto.UserSettingsDto;
import com.neha.savesphere.model.User;
import com.neha.savesphere.model.UserSettings;
import com.neha.savesphere.repository.UserSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserSettingsService {

    private final UserSettingsRepository settingsRepository;

    public UserSettings getOrCreate(User user) {
        return settingsRepository.findByUser(user).orElseGet(() -> {
            UserSettings s = UserSettings.builder().user(user).build();
            return settingsRepository.save(s);
        });
    }

    @Transactional
    public UserSettings save(User user, UserSettingsDto dto) {
        UserSettings s = getOrCreate(user);
        s.setCurrencySymbol(dto.getCurrencySymbol());
        s.setCurrencyCode(dto.getCurrencyCode());
        s.setFiscalYearStartMonth(dto.getFiscalYearStartMonth());
        s.setDarkMode(dto.isDarkMode());
        s.setEmailAlerts(dto.isEmailAlerts());
        s.setBudgetAlerts(dto.isBudgetAlerts());
        return settingsRepository.save(s);
    }

    public UserSettingsDto toDto(UserSettings s) {
        return UserSettingsDto.builder()
                .currencySymbol(s.getCurrencySymbol())
                .currencyCode(s.getCurrencyCode())
                .fiscalYearStartMonth(s.getFiscalYearStartMonth())
                .darkMode(s.isDarkMode())
                .emailAlerts(s.isEmailAlerts())
                .budgetAlerts(s.isBudgetAlerts())
                .build();
    }
}
