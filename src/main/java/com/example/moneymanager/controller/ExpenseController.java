package com.example.moneymanager.controller;

import com.example.moneymanager.dto.Expensedto;
import com.example.moneymanager.dto.Incomedto;
import com.example.moneymanager.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/expense")
public class ExpenseController {
    private final ExpenseService expenseService;

    @PostMapping("/newExpense")
    public ResponseEntity<Expensedto> addExpense(@RequestBody Expensedto expensedto){
        Expensedto saved=expenseService.addExpense(expensedto);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(saved);
    }
    @GetMapping("/expensesBetween")
    public ResponseEntity<List<Expensedto>> getIncomes() {
        List<Expensedto> expenses = expenseService.getCurrentMonthExpensesForCurrentUser();
        return ResponseEntity.ok(expenses);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteexpense(@PathVariable Long id){
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/top5")
    public ResponseEntity<List<Expensedto>> getTop5Expenses() {
        List<Expensedto> top5 = expenseService.getTop5ExpensesForCurrentUser();
        return ResponseEntity.ok(top5);
    }
    @GetMapping("/total")
    public ResponseEntity<BigDecimal> getTotalExpense() {
        BigDecimal total = expenseService.getTotalExpenseForCurrentUser();
        return ResponseEntity.ok(total);
    }



}
