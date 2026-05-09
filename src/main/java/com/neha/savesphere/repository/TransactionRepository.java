package com.neha.savesphere.repository;

import com.neha.savesphere.model.Category;
import com.neha.savesphere.model.Transaction;
import com.neha.savesphere.model.TransactionType;
import com.neha.savesphere.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByUserOrderByTransactionDateDescCreatedAtDesc(User user, Pageable pageable);

    List<Transaction> findByUserOrderByTransactionDateDesc(User user);

    List<Transaction> findByUserAndTypeOrderByTransactionDateDesc(User user, TransactionType type);

    List<Transaction> findByUserAndTransactionDateBetweenOrderByTransactionDateDesc(
            User user, LocalDate start, LocalDate end);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.user = :user AND t.type = :type")
    BigDecimal sumAmountByUserAndType(@Param("user") User user, @Param("type") TransactionType type);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.user = :user AND t.type = :type " +
           "AND MONTH(t.transactionDate) = :month AND YEAR(t.transactionDate) = :year")
    BigDecimal sumAmountByUserAndTypeAndMonthAndYear(
            @Param("user") User user, @Param("type") TransactionType type,
            @Param("month") int month, @Param("year") int year);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.user = :user " +
           "AND t.category = :category AND t.type = 'EXPENSE' " +
           "AND MONTH(t.transactionDate) = :month AND YEAR(t.transactionDate) = :year")
    BigDecimal sumExpenseByUserAndCategoryAndMonthAndYear(
            @Param("user") User user, @Param("category") Category category,
            @Param("month") int month, @Param("year") int year);

    @Query("SELECT t.category, SUM(t.amount) FROM Transaction t WHERE t.user = :user AND t.type = 'EXPENSE' " +
           "AND MONTH(t.transactionDate) = :month AND YEAR(t.transactionDate) = :year " +
           "GROUP BY t.category ORDER BY SUM(t.amount) DESC")
    List<Object[]> sumExpensesByCategoryForMonth(@Param("user") User user,
            @Param("month") int month, @Param("year") int year);

    @Query("SELECT t.category, SUM(t.amount) FROM Transaction t WHERE t.user = :user AND t.type = 'INCOME' " +
           "AND MONTH(t.transactionDate) = :month AND YEAR(t.transactionDate) = :year " +
           "GROUP BY t.category ORDER BY SUM(t.amount) DESC")
    List<Object[]> sumIncomeByCategoryForMonth(@Param("user") User user,
            @Param("month") int month, @Param("year") int year);

    @Query("SELECT MONTH(t.transactionDate), YEAR(t.transactionDate), SUM(t.amount) " +
           "FROM Transaction t WHERE t.user = :user AND t.type = :type " +
           "GROUP BY YEAR(t.transactionDate), MONTH(t.transactionDate) " +
           "ORDER BY YEAR(t.transactionDate) DESC, MONTH(t.transactionDate) DESC")
    List<Object[]> monthlyTotalsByType(@Param("user") User user, @Param("type") TransactionType type);

    @Query("SELECT YEAR(t.transactionDate), SUM(CASE WHEN t.type='INCOME' THEN t.amount ELSE 0 END), " +
           "SUM(CASE WHEN t.type='EXPENSE' THEN t.amount ELSE 0 END) " +
           "FROM Transaction t WHERE t.user = :user " +
           "GROUP BY YEAR(t.transactionDate) ORDER BY YEAR(t.transactionDate) ASC")
    List<Object[]> yearlyTotals(@Param("user") User user);

    @Query("SELECT t FROM Transaction t WHERE t.user = :user " +
           "AND (:type IS NULL OR t.type = :type) " +
           "AND (:category IS NULL OR t.category = :category) " +
           "AND (t.transactionDate >= :start) AND (t.transactionDate <= :end) " +
           "ORDER BY t.transactionDate DESC")
    Page<Transaction> filterTransactions(
            @Param("user") User user, @Param("type") TransactionType type,
            @Param("category") Category category,
            @Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);

    @Query("SELECT DISTINCT t FROM Transaction t LEFT JOIN t.tags tg WHERE t.user = :user " +
           "AND (LOWER(t.title) LIKE LOWER(CONCAT('%',:q,'%')) " +
           "OR LOWER(t.description) LIKE LOWER(CONCAT('%',:q,'%'))) " +
           "ORDER BY t.transactionDate DESC")
    Page<Transaction> searchTransactions(@Param("user") User user, @Param("q") String query, Pageable pageable);

    @Query("SELECT DISTINCT t FROM Transaction t JOIN t.tags tg WHERE t.user = :user AND tg.id = :tagId " +
           "ORDER BY t.transactionDate DESC")
    List<Transaction> findByUserAndTagId(@Param("user") User user, @Param("tagId") Long tagId);

    List<Transaction> findByUserAndTransactionDateBetweenAndTypeOrderByTransactionDateDesc(
            User user, LocalDate start, LocalDate end, TransactionType type);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.user = :user AND t.type = 'EXPENSE' " +
           "AND t.transactionDate >= :start AND t.transactionDate <= :end")
    BigDecimal sumExpensesBetween(@Param("user") User user,
            @Param("start") LocalDate start, @Param("end") LocalDate end);

    List<Transaction> findByUserAndTransactionDateBetweenOrderByTransactionDateAsc(
            User user, LocalDate start, LocalDate end);
}
