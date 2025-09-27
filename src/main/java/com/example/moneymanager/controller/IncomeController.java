package com.example.moneymanager.controller;

import com.example.moneymanager.dto.Expensedto;
import com.example.moneymanager.dto.Incomedto;
import com.example.moneymanager.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/incomes")
public class IncomeController {
    private final IncomeService incomeService;

    @PostMapping("/newIncome")
    public ResponseEntity<Incomedto> addIncome(@RequestBody Incomedto incomedto) {
        Incomedto savedIncome = incomeService.addIncome(incomedto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedIncome);
    }
    @GetMapping("/incomesBetween")
    public ResponseEntity<List<Incomedto>> getIncomes() {
        List<Incomedto> incomes = incomeService.getCurrentMonthIncomeForCurrentUser();
        return ResponseEntity.ok(incomes);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteincome(@PathVariable Long id){
        incomeService.deleteIncome(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/top5")
    public ResponseEntity<List<Incomedto>> getTop5Incomes() {
        List<Incomedto> top5 = incomeService.getTop5IncomesForCurrentUser();
        return ResponseEntity.ok(top5);
    }
    @GetMapping("/total")
    public ResponseEntity<BigDecimal> getTotalIncome() {
        BigDecimal total = incomeService.getTotalIncomeForCurrentUser();
        return ResponseEntity.ok(total);
    }




}
