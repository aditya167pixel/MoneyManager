package com.example.moneymanager.service;

import com.example.moneymanager.dto.Expensedto;
import com.example.moneymanager.entity.Category;
import com.example.moneymanager.entity.Expense;
import com.example.moneymanager.entity.Profile;
import com.example.moneymanager.repository.CategoryRepo;
import com.example.moneymanager.repository.ExpenseRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;


@Service
@RequiredArgsConstructor
public class ExpenseService {
    private final Categoryservice categoryservice;
    private final CategoryRepo categoryRepo;
    private final ExpenseRepo repo;
    private final Profileservice profileservice;

    public Expensedto addExpense(Expensedto expensedto){
        Profile profile = profileservice.getcurrentprofile();
        Category category = categoryRepo.findById(expensedto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("category not found"));
        Expense newExpense = toEntity(expensedto, profile, category);
        newExpense = repo.save(newExpense);
        return toDto(newExpense);
    }

    // Expenses for the current month
    public List<Expensedto> getCurrentMonthExpensesForCurrentUser() {
        Profile profile = profileservice.getcurrentprofile();
        LocalDate now = LocalDate.now();

        LocalDateTime startDateTime = now.withDayOfMonth(1).atStartOfDay();
        LocalDateTime endDateTime = now.withDayOfMonth(now.lengthOfMonth()).atTime(23, 59, 59);

        List<Expense> list = repo.findByProfileIdAndCreatedAtBetween(profile.getId(), startDateTime, endDateTime);
        return list.stream().map(this::toDto).toList();
    }

    private Expense toEntity(Expensedto dto, Profile profile, Category category){
        return Expense.builder()
                .name(dto.getName())
                .icon(dto.getIcon())
                .date(dto.getDate()) // make sure dto.getDate() is LocalDate/LocalDateTime
                .amount(dto.getAmount())
                .profile(profile)
                .category(category)
                .build();
    }

    private Expensedto toDto(Expense expense){
        return Expensedto.builder()
                .id(expense.getId())
                .amount(expense.getAmount())
                .name(expense.getName())
                .icon(expense.getIcon())
                .categoryId(expense.getCategory() != null ? expense.getCategory().getId() : null)
                .date(expense.getDate())
                .categoryName(expense.getCategory() != null ? expense.getCategory().getName() : null)
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }

    public void deleteExpense(Long expenseId){
        Profile profile = profileservice.getcurrentprofile();
        Expense expense = repo.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("not found"));
        if (!expense.getProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("unauthorized to delete");
        }
        repo.delete(expense);
    }

    public List<Expensedto> getTop5ExpensesForCurrentUser() {
        Profile profile = profileservice.getcurrentprofile();
        List<Expense> expenses = repo.findTop5ByProfileIdOrderByDateDesc(profile.getId());
        return expenses.stream().map(this::toDto).toList();
    }

    public BigDecimal getTotalExpenseForCurrentUser() {
        Profile profile = profileservice.getcurrentprofile();
        BigDecimal total = repo.findTotalExpenseByProfileId(profile.getId());
        return total != null ? total : BigDecimal.ZERO;
    }

    // Filter between two LocalDates
    public List<Expensedto> filterExpenses(LocalDate startDate, LocalDate endDate) {
        Profile profile = profileservice.getcurrentprofile();

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);

        List<Expense> list = repo.findByProfileIdAndCreatedAtBetween(profile.getId(), start, end);
        return list.stream().map(this::toDto).toList();
    }
    public List<Expensedto> getExpenseForUserOnDate(Long ProfileId,LocalDate date){
       List<Expense> list= repo.findByProfileIdAndDate(ProfileId,date);
        return list.stream().map(this::toDto).toList();
    }
}
