package com.neha.savesphere.repository;

import com.neha.savesphere.model.SavingsGoal;
import com.neha.savesphere.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, Long> {
    List<SavingsGoal> findByUserOrderByTargetDateAsc(User user);
    List<SavingsGoal> findByUserAndCompletedFalseOrderByTargetDateAsc(User user);
}
