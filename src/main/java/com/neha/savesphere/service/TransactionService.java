package com.neha.savesphere.service;

import com.neha.savesphere.dto.TransactionDto;
import com.neha.savesphere.model.Category;
import com.neha.savesphere.model.Transaction;
import com.neha.savesphere.model.TransactionType;
import com.neha.savesphere.model.User;
import com.neha.savesphere.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    @Transactional
    public Transaction save(TransactionDto dto, User user) {
        Transaction transaction = Transaction.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .amount(dto.getAmount())
                .type(dto.getType())
                .category(dto.getCategory())
                .transactionDate(dto.getTransactionDate())
                .user(user)
                .build();
        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction update(Long id, TransactionDto dto, User user) {
        Transaction transaction = transactionRepository.findById(id)
                .filter(t -> t.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        transaction.setTitle(dto.getTitle());
        transaction.setDescription(dto.getDescription());
        transaction.setAmount(dto.getAmount());
        transaction.setType(dto.getType());
        transaction.setCategory(dto.getCategory());
        transaction.setTransactionDate(dto.getTransactionDate());
        return transactionRepository.save(transaction);
    }

    @Transactional
    public void delete(Long id, User user) {
        Transaction transaction = transactionRepository.findById(id)
                .filter(t -> t.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        transactionRepository.delete(transaction);
    }

    public Page<Transaction> getTransactions(User user, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return transactionRepository.findByUserOrderByTransactionDateDescCreatedAtDesc(user, pageable);
    }

    public Page<Transaction> filterTransactions(User user, TransactionType type, Category category,
                                                 LocalDate start, LocalDate end, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return transactionRepository.filterTransactions(user, type, category, start, end, pageable);
    }

    public TransactionDto toDto(Transaction t) {
        return TransactionDto.builder()
                .id(t.getId())
                .title(t.getTitle())
                .description(t.getDescription())
                .amount(t.getAmount())
                .type(t.getType())
                .category(t.getCategory())
                .transactionDate(t.getTransactionDate())
                .build();
    }

    public Transaction findByIdAndUser(Long id, User user) {
        return transactionRepository.findById(id)
                .filter(t -> t.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
    }

    public BigDecimal getTotalByType(User user, TransactionType type) {
        return transactionRepository.sumAmountByUserAndType(user, type);
    }

    public BigDecimal getMonthlyTotalByType(User user, TransactionType type, int month, int year) {
        return transactionRepository.sumAmountByUserAndTypeAndMonthAndYear(user, type, month, year);
    }

    public List<Object[]> getExpenseByCategoryForMonth(User user, int month, int year) {
        return transactionRepository.sumExpensesByCategoryForMonth(user, month, year);
    }

    public List<Object[]> getIncomeByCategoryForMonth(User user, int month, int year) {
        return transactionRepository.sumIncomeByCategoryForMonth(user, month, year);
    }

    public List<Object[]> getMonthlyTrends(User user, TransactionType type) {
        return transactionRepository.monthlyTotalsByType(user, type);
    }

    public List<Transaction> getRecentTransactions(User user, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return transactionRepository.findByUserOrderByTransactionDateDescCreatedAtDesc(user, pageable).getContent();
    }

    public BigDecimal getCategorySpendForMonth(User user, Category category, int month, int year) {
        return transactionRepository.sumExpenseByUserAndCategoryAndMonthAndYear(user, category, month, year);
    }

    public List<Transaction> getTransactionsBetween(User user, LocalDate start, LocalDate end) {
        return transactionRepository.findByUserAndTransactionDateBetweenOrderByTransactionDateAsc(user, start, end);
    }

    public Page<Transaction> searchTransactions(User user, String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return transactionRepository.searchTransactions(user, query, pageable);
    }

    public List<Object[]> getYearlyTotals(User user) {
        return transactionRepository.yearlyTotals(user);
    }

    public BigDecimal getExpensesBetween(User user, LocalDate start, LocalDate end) {
        return transactionRepository.sumExpensesBetween(user, start, end);
    }
}
