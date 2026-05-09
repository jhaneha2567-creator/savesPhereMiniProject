package com.neha.savesphere.repository;

import com.neha.savesphere.model.RecurringTransaction;
import com.neha.savesphere.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RecurringTransactionRepository extends JpaRepository<RecurringTransaction, Long> {
    List<RecurringTransaction> findByUserOrderByNextDueDateAsc(User user);
    List<RecurringTransaction> findByUserAndActiveTrue(User user);
    List<RecurringTransaction> findByActiveTrueAndNextDueDateLessThanEqual(LocalDate date);
}
