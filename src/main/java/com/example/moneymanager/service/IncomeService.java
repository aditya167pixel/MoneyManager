package com.example.moneymanager.service;

import com.example.moneymanager.dto.Expensedto;
import com.example.moneymanager.dto.Incomedto;
import com.example.moneymanager.entity.Category;
import com.example.moneymanager.entity.Expense;
import com.example.moneymanager.entity.Income;
import com.example.moneymanager.entity.Profile;
import com.example.moneymanager.repository.CategoryRepo;
import com.example.moneymanager.repository.IncomeRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncomeService {
    private final Categoryservice categoryservice;
    private final IncomeRepo repo;
    private final Categoryservice service;
    private final Profileservice profileservice;
    private final CategoryRepo categoryRepo;

    private Income toEntity(Incomedto dto, Profile profile, Category category){
        return Income.builder().name(dto.getName()).icon(dto.getIcon()).date(dto.getDate()).amount(dto.getAmount()).profile(profile).category(category).build();
    }
    private Incomedto toDto(Income income){
        return Incomedto.builder().id(income.getId()).amount(income.getAmount())
                .name(income.getName()).icon(income.getIcon()).categoryId(income.getCategory()!=null?income.getCategory().getId():null)
                .date(income.getDate()).categoryName(income.getCategory()!=null?income.getCategory().getName():null)
                .createdAt(income.getCreatedAt()).updatedAt(income.getUpdatedAt()).build();

    }
    public Incomedto addIncome(Incomedto incomedto){
        Profile profile=profileservice.getcurrentprofile();
        Category category=categoryRepo.findById(incomedto.getCategoryId()).orElseThrow(()->new RuntimeException("category not found"));
        Income newincome=toEntity(incomedto,profile,category);
        newincome=repo.save(newincome);
        return toDto(newincome);
    }
    public List<Incomedto> getCurrentMonthIncomeForCurrentUser() {
        Profile profile = profileservice.getcurrentprofile();
        LocalDate now = LocalDate.now();

        LocalDateTime startDateTime = now.withDayOfMonth(1).atStartOfDay();
        LocalDateTime endDateTime = now.withDayOfMonth(now.lengthOfMonth()).atTime(23, 59, 59);

        List<Income> list = repo.findByProfileIdAndCreatedAtBetween(profile.getId(), startDateTime, endDateTime);
        return list.stream().map(this::toDto).toList();
    }
    public void deleteIncome(Long incomeId){
        Profile profile=profileservice.getcurrentprofile();
        Income income=repo.findById(incomeId).orElseThrow(()->new RuntimeException("not found"));
        if(!income.getProfile().getId().equals(profile.getId())){
            throw new RuntimeException( "unauthorized to delete");

        }
        repo.delete(income);
    }
    public List<Incomedto> getTop5IncomesForCurrentUser() {
        Profile profile = profileservice.getcurrentprofile();
        List<Income> incomes = repo.findTop5ByProfileIdOrderByDateDesc(profile.getId());
        return incomes.stream().map(this::toDto).toList();
    }
    public BigDecimal getTotalIncomeForCurrentUser() {
        Profile profile = profileservice.getcurrentprofile();
        BigDecimal total = repo.findTotalIncomeByProfileId(profile.getId());
        return total != null ? total : BigDecimal.ZERO;
    }
    public List<Incomedto> filterIncomes(LocalDateTime startDate, LocalDateTime endDate) {
        Profile profile = profileservice.getcurrentprofile();

        List<Income> list = repo.findByProfileIdAndCreatedAtBetween(profile.getId(), startDate, endDate);
        return list.stream().map(this::toDto).toList();



    }



}
