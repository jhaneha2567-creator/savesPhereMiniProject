package com.neha.savesphere.config;

import com.neha.savesphere.dto.RegisterDto;
import com.neha.savesphere.model.*;
import com.neha.savesphere.repository.BudgetRepository;
import com.neha.savesphere.repository.TransactionRepository;
import com.neha.savesphere.repository.UserRepository;
import com.neha.savesphere.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserService userService;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;

    @Override
    public void run(String... args) {
        if (userRepository.existsByUsername("demo")) {
            return; // already seeded
        }

        log.info("Seeding demo data...");

        // Create demo user
        RegisterDto dto = new RegisterDto();
        dto.setFullName("Demo User");
        dto.setUsername("demo");
        dto.setEmail("demo@savesphere.com");
        dto.setPassword("demo123");
        dto.setConfirmPassword("demo123");
        User user = userService.register(dto);

        LocalDate now = LocalDate.now();
        int m = now.getMonthValue();
        int y = now.getYear();

        // Income transactions
        save(user, "Monthly Salary", BigDecimal.valueOf(85000), TransactionType.INCOME, Category.SALARY, now.withDayOfMonth(1));
        save(user, "Freelance Project", BigDecimal.valueOf(15000), TransactionType.INCOME, Category.FREELANCE, now.withDayOfMonth(10));
        save(user, "Dividend Income", BigDecimal.valueOf(3200), TransactionType.INCOME, Category.INVESTMENT, now.withDayOfMonth(15));

        // Expense transactions
        save(user, "Grocery Shopping", BigDecimal.valueOf(4500), TransactionType.EXPENSE, Category.FOOD, now.withDayOfMonth(3));
        save(user, "Monthly Rent", BigDecimal.valueOf(18000), TransactionType.EXPENSE, Category.RENT, now.withDayOfMonth(1));
        save(user, "Electricity Bill", BigDecimal.valueOf(1800), TransactionType.EXPENSE, Category.UTILITIES, now.withDayOfMonth(5));
        save(user, "Petrol", BigDecimal.valueOf(2200), TransactionType.EXPENSE, Category.TRANSPORT, now.withDayOfMonth(7));
        save(user, "Netflix & Spotify", BigDecimal.valueOf(800), TransactionType.EXPENSE, Category.ENTERTAINMENT, now.withDayOfMonth(8));
        save(user, "Gym Membership", BigDecimal.valueOf(1500), TransactionType.EXPENSE, Category.HEALTH, now.withDayOfMonth(2));
        save(user, "Online Course", BigDecimal.valueOf(2999), TransactionType.EXPENSE, Category.EDUCATION, now.withDayOfMonth(12));
        save(user, "Clothes Shopping", BigDecimal.valueOf(3500), TransactionType.EXPENSE, Category.SHOPPING, now.withDayOfMonth(14));
        save(user, "Restaurant Dinner", BigDecimal.valueOf(1200), TransactionType.EXPENSE, Category.FOOD, now.withDayOfMonth(18));

        // Previous month data
        LocalDate prev = now.minusMonths(1);
        save(user, "Monthly Salary", BigDecimal.valueOf(85000), TransactionType.INCOME, Category.SALARY, prev.withDayOfMonth(1));
        save(user, "Grocery Shopping", BigDecimal.valueOf(5200), TransactionType.EXPENSE, Category.FOOD, prev.withDayOfMonth(4));
        save(user, "Monthly Rent", BigDecimal.valueOf(18000), TransactionType.EXPENSE, Category.RENT, prev.withDayOfMonth(1));
        save(user, "Utilities", BigDecimal.valueOf(2100), TransactionType.EXPENSE, Category.UTILITIES, prev.withDayOfMonth(6));
        save(user, "Transport", BigDecimal.valueOf(1900), TransactionType.EXPENSE, Category.TRANSPORT, prev.withDayOfMonth(10));

        // Budgets
        saveBudget(user, Category.FOOD, BigDecimal.valueOf(8000), m, y);
        saveBudget(user, Category.TRANSPORT, BigDecimal.valueOf(3000), m, y);
        saveBudget(user, Category.ENTERTAINMENT, BigDecimal.valueOf(1500), m, y);
        saveBudget(user, Category.SHOPPING, BigDecimal.valueOf(5000), m, y);
        saveBudget(user, Category.HEALTH, BigDecimal.valueOf(2000), m, y);

        log.info("Demo data seeded. Login with username: demo, password: demo123");
    }

    private void save(User user, String title, BigDecimal amount, TransactionType type, Category category, LocalDate date) {
        Transaction t = Transaction.builder()
                .title(title).amount(amount).type(type).category(category)
                .transactionDate(date).user(user).build();
        transactionRepository.save(t);
    }

    private void saveBudget(User user, Category category, BigDecimal limit, int month, int year) {
        Budget b = Budget.builder()
                .category(category).limitAmount(limit)
                .budgetMonth(month).budgetYear(year).user(user).build();
        budgetRepository.save(b);
    }
}
