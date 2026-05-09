package com.neha.savesphere.repository;

import com.neha.savesphere.model.Budget;
import com.neha.savesphere.model.Category;
import com.neha.savesphere.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByUserAndBudgetMonthAndBudgetYear(User user, int month, int year);

    Optional<Budget> findByUserAndCategoryAndBudgetMonthAndBudgetYear(
            User user, Category category, int month, int year);

    List<Budget> findByUser(User user);
}
