package com.example.moneymanager.service;

import com.example.moneymanager.dto.DashboardDto;
import com.example.moneymanager.dto.Expensedto;
import com.example.moneymanager.dto.Incomedto;
import com.example.moneymanager.dto.RecentTransactionsDto;
import com.example.moneymanager.entity.Profile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final Profileservice profileservice;

    // 🔹 Main dashboard method
    public DashboardDto getDashboardData() {
        Profile profile = profileservice.getcurrentprofile();
        if (profile == null) throw new IllegalStateException("No active profile found");

        // Calculate totals using services (assumes these methods exist)
        BigDecimal totalIncome = incomeService.getTotalIncomeForCurrentUser();
        BigDecimal totalExpense = expenseService.getTotalExpenseForCurrentUser();
        BigDecimal balance = totalIncome.subtract(totalExpense);

        // Fetch top 5 recent incomes and expenses
        List<Incomedto> incomes = Objects.requireNonNullElseGet(
                incomeService.getTop5IncomesForCurrentUser(), List::of
        );
        List<Expensedto> expenses = Objects.requireNonNullElseGet(
                expenseService.getTop5ExpensesForCurrentUser(), List::of
        );

        // Merge and map to RecentTransactionsDto
        List<RecentTransactionsDto> recentTransactions = Stream.concat(
                        incomes.stream().map(income -> mapIncomeToRecentTransaction(income, profile)),
                        expenses.stream().map(expense -> mapExpenseToRecentTransaction(expense, profile))
                )
                .sorted(Comparator.comparing(RecentTransactionsDto::getDate).reversed())
                .limit(5) // top 5 most recent transactions
                .toList();

        // Build dashboard DTO
        return DashboardDto.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .balance(balance)
                .recentTransactions(recentTransactions)
                .build();
    }

    private RecentTransactionsDto mapIncomeToRecentTransaction(Incomedto income, Profile profile) {
        return RecentTransactionsDto.builder()
                .id(income.getId())
                .profileId(profile.getId())
                .name(income.getName())
                .icon("income_icon")
                .amount(income.getAmount())
                .date(income.getDate())
                .createdAt(income.getCreatedAt())
                .updatedAt(income.getUpdatedAt())
                .type("INCOME")
                .build();
    }

    private RecentTransactionsDto mapExpenseToRecentTransaction(Expensedto expense, Profile profile) {
        return RecentTransactionsDto.builder()
                .id(expense.getId())
                .profileId(profile.getId())
                .name(expense.getName())
                .icon("expense_icon")
                .amount(expense.getAmount())
                .date(expense.getDate())
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .type("EXPENSE")
                .build();
    }

    public List<RecentTransactionsDto> filterTransactions(LocalDate startDate, LocalDate endDate, String keyword, String type) {
        Profile profile = profileservice.getcurrentprofile();
        if (profile == null) throw new IllegalStateException("No active profile found");

        // Use empty string if keyword is null
        keyword = (keyword != null) ? keyword : "";

        List<Incomedto> incomes = List.of();
        List<Expensedto> expenses = List.of();

        // Fetch incomes if type is null or "INCOME"
        if (type == null || type.equalsIgnoreCase("INCOME")) {
            incomes = incomeService.filterIncomes(startDate.atStartOfDay(), endDate.atStartOfDay());
        }

        // Fetch expenses if type is null or "EXPENSE"
        if (type == null || type.equalsIgnoreCase("EXPENSE")) {
            expenses = expenseService.filterExpenses( startDate, endDate);
        }

        // Merge both lists and map to RecentTransactionsDto
        return Stream.concat(
                        incomes.stream().map(income -> RecentTransactionsDto.builder()
                                .id(income.getId())
                                .profileId(profile.getId())
                                .name(income.getName())
                                .icon("income_icon")
                                .amount(income.getAmount())
                                .date(income.getDate())
                                .createdAt(income.getCreatedAt())
                                .updatedAt(income.getUpdatedAt())
                                .type("INCOME")
                                .build()),
                        expenses.stream().map(expense -> RecentTransactionsDto.builder()
                                .id(expense.getId())
                                .profileId(profile.getId())
                                .name(expense.getName())
                                .icon("expense_icon")
                                .amount(expense.getAmount())
                                .date(expense.getDate())
                                .createdAt(expense.getCreatedAt())
                                .updatedAt(expense.getUpdatedAt())
                                .type("EXPENSE")
                                .build())
                )
                .sorted(Comparator.comparing(RecentTransactionsDto::getDate).reversed()) // newest first
                .toList();
    }

}
