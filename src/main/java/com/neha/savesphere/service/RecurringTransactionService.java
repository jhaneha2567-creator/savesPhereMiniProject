package com.neha.savesphere.service;

import com.neha.savesphere.dto.RecurringTransactionDto;
import com.neha.savesphere.model.RecurringTransaction;
import com.neha.savesphere.model.Transaction;
import com.neha.savesphere.model.User;
import com.neha.savesphere.repository.RecurringTransactionRepository;
import com.neha.savesphere.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecurringTransactionService {

    private final RecurringTransactionRepository recurringRepo;
    private final TransactionRepository transactionRepo;

    public List<RecurringTransaction> getAll(User user) {
        return recurringRepo.findByUserOrderByNextDueDateAsc(user);
    }

    public List<RecurringTransaction> getActive(User user) {
        return recurringRepo.findByUserAndActiveTrue(user);
    }

    @Transactional
    public RecurringTransaction save(RecurringTransactionDto dto, User user) {
        RecurringTransaction rt = dto.getId() != null
                ? recurringRepo.findById(dto.getId())
                    .filter(r -> r.getUser().getId().equals(user.getId()))
                    .orElseThrow(() -> new IllegalArgumentException("Not found"))
                : RecurringTransaction.builder().user(user).build();

        rt.setTitle(dto.getTitle());
        rt.setDescription(dto.getDescription());
        rt.setAmount(dto.getAmount());
        rt.setType(dto.getType());
        rt.setCategory(dto.getCategory());
        rt.setFrequency(dto.getFrequency());
        rt.setStartDate(dto.getStartDate());
        rt.setEndDate(dto.getEndDate());
        rt.setActive(true);
        if (rt.getNextDueDate() == null) {
            rt.setNextDueDate(dto.getStartDate());
        }
        return recurringRepo.save(rt);
    }

    @Transactional
    public void delete(Long id, User user) {
        RecurringTransaction rt = recurringRepo.findById(id)
                .filter(r -> r.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Not found"));
        recurringRepo.delete(rt);
    }

    public RecurringTransaction findByIdAndUser(Long id, User user) {
        return recurringRepo.findById(id)
                .filter(r -> r.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Not found"));
    }

    public RecurringTransactionDto toDto(RecurringTransaction r) {
        RecurringTransactionDto dto = RecurringTransactionDto.builder()
                .id(r.getId()).title(r.getTitle()).description(r.getDescription())
                .amount(r.getAmount()).type(r.getType()).category(r.getCategory())
                .frequency(r.getFrequency()).startDate(r.getStartDate())
                .endDate(r.getEndDate()).active(r.isActive()).build();
        return dto;
    }

    /** Auto-generate transactions for due recurring entries — runs daily at midnight */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void processRecurring() {
        LocalDate today = LocalDate.now();
        List<RecurringTransaction> due = recurringRepo.findByActiveTrueAndNextDueDateLessThanEqual(today);
        for (RecurringTransaction rt : due) {
            if (rt.getEndDate() != null && today.isAfter(rt.getEndDate())) {
                rt.setActive(false);
                recurringRepo.save(rt);
                continue;
            }
            Transaction t = Transaction.builder()
                    .title(rt.getTitle()).description("Auto: " + rt.getDescription())
                    .amount(rt.getAmount()).type(rt.getType()).category(rt.getCategory())
                    .transactionDate(rt.getNextDueDate()).user(rt.getUser()).build();
            transactionRepo.save(t);
            rt.setNextDueDate(nextDate(rt.getNextDueDate(), rt.getFrequency()));
            recurringRepo.save(rt);
            log.info("Generated recurring transaction: {} for user {}", rt.getTitle(), rt.getUser().getUsername());
        }
    }

    private LocalDate nextDate(LocalDate from, RecurringTransaction.Frequency freq) {
        return switch (freq) {
            case DAILY -> from.plusDays(1);
            case WEEKLY -> from.plusWeeks(1);
            case MONTHLY -> from.plusMonths(1);
            case YEARLY -> from.plusYears(1);
        };
    }
}
