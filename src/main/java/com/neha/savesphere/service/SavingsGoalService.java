package com.neha.savesphere.service;

import com.neha.savesphere.dto.SavingsGoalDto;
import com.neha.savesphere.model.SavingsGoal;
import com.neha.savesphere.model.User;
import com.neha.savesphere.repository.SavingsGoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SavingsGoalService {

    private final SavingsGoalRepository goalRepository;

    public List<SavingsGoal> getGoals(User user) {
        return goalRepository.findByUserOrderByTargetDateAsc(user);
    }

    public List<SavingsGoal> getActiveGoals(User user) {
        return goalRepository.findByUserAndCompletedFalseOrderByTargetDateAsc(user);
    }

    @Transactional
    public SavingsGoal save(SavingsGoalDto dto, User user) {
        SavingsGoal goal = dto.getId() != null
                ? goalRepository.findById(dto.getId())
                    .filter(g -> g.getUser().getId().equals(user.getId()))
                    .orElseThrow(() -> new IllegalArgumentException("Goal not found"))
                : SavingsGoal.builder().user(user).build();

        goal.setName(dto.getName());
        goal.setDescription(dto.getDescription());
        goal.setTargetAmount(dto.getTargetAmount());
        goal.setCurrentAmount(dto.getCurrentAmount() != null ? dto.getCurrentAmount() : BigDecimal.ZERO);
        goal.setTargetDate(dto.getTargetDate());
        goal.setCompleted(goal.getCurrentAmount().compareTo(goal.getTargetAmount()) >= 0);
        return goalRepository.save(goal);
    }

    @Transactional
    public void delete(Long id, User user) {
        SavingsGoal goal = goalRepository.findById(id)
                .filter(g -> g.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));
        goalRepository.delete(goal);
    }

    public SavingsGoal findByIdAndUser(Long id, User user) {
        return goalRepository.findById(id)
                .filter(g -> g.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));
    }

    public SavingsGoalDto toDto(SavingsGoal g) {
        return SavingsGoalDto.builder()
                .id(g.getId()).name(g.getName()).description(g.getDescription())
                .targetAmount(g.getTargetAmount()).currentAmount(g.getCurrentAmount())
                .targetDate(g.getTargetDate()).build();
    }
}
