package com.example.moneymanager.controller;

import com.example.moneymanager.dto.FilterDto;
import com.example.moneymanager.dto.RecentTransactionsDto;
import com.example.moneymanager.service.DashboardService;
import com.example.moneymanager.service.ExpenseService;
import com.example.moneymanager.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping
public class FilterController {
    private final ExpenseService expenseService;
    private final IncomeService incomeService;
    private final DashboardService dashboardService;

    @PostMapping("/filter")
    public ResponseEntity<?> filterTransactions(@RequestBody FilterDto filterDto) {
        LocalDate startDate = filterDto.getStartDate() != null ? filterDto.getStartDate() : LocalDate.MIN;
        LocalDate endDate = filterDto.getEndDate() != null ? filterDto.getEndDate() : LocalDate.now();
        String keyword = filterDto.getKeyword();
        String type = filterDto.getType();

        // Call service method
        List<RecentTransactionsDto> filteredTransactions =dashboardService.filterTransactions(startDate, endDate, keyword, type);

        return ResponseEntity.ok(filteredTransactions);
    }

}
