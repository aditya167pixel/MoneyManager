package com.example.moneymanager.service;

import com.example.moneymanager.dto.Expensedto;
import com.example.moneymanager.entity.Expense;
import com.example.moneymanager.entity.Profile;
import com.example.moneymanager.repository.Profilerepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final ExpenseService expenseService;
    private final Emailservice emailservice;
    private final Profileservice profileservice;
    private final Profilerepo repo;

    @Value("${money.manager.frontend.Url}")
    private String frontendUrl;
    //@Scheduled(cron = "0 * * * * *", zone = "Asia/Kolkata")
    @Scheduled(cron = "0 0 22 * * *", zone = "Asia/Kolkata")
    public void sendDailyIncomeExpenseReminder() {
        log.info("Job Started: sendDailyIncomeExpenseReminder()");

        List<Profile> profiles = repo.findAll();

        for (Profile profile : profiles) {
            String body = "Hi " + profile.getFullname() + ",<br><br>" +
                    "This is a friendly reminder to add your income and expense to Money Manager.<br><br>" +
                    "<a href=\"" + frontendUrl + "\" style=\"color:blue; text-decoration:none;\">Click here to open Money Manager</a><br><br>" +
                    "Thank you!";

            // Call your email service to send email
            emailservice.sendEmail(profile.getEmail(), "Daily Income & Expense Reminder", body);

            log.info("Reminder sent to: {}", profile.getEmail());
        }
    }
    @Scheduled(cron = "0 0 23 * * *", zone = "Asia/Kolkata")
    public void sendDailyExpenseSummary() {
        log.info("Job started: sendDailyExpenseSummary");
        List<Profile> profiles = repo.findAll();

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));

        for (Profile profile : profiles) {
            // Get user's expenses for today
            List<Expensedto> expenses =expenseService.getExpenseForUserOnDate(profile.getId(), today);

            // Prepare email content
            StringBuilder body = new StringBuilder();
            body.append("Hello ").append(profile.getFullname()).append(",\n\n");
            body.append("Here is your expense summary for ").append(today).append(":\n\n");

            if (expenses.isEmpty()) {
                body.append("No expenses recorded today.");
            } else {
                for (Expensedto e : expenses) {
                    body.append("- ").append(e.getName())
                            .append(": ₹").append(e.getAmount())
                            .append(" (").append(e.getCategoryName()
                            ).append(")\n");
                }
            }

            body.append("\nBest regards,\nMoney Manager");

            // Send email
            try {
                emailservice.sendEmail(profile.getEmail(),
                        "Daily Expense Summary",
                        body.toString());
                log.info("Email sent to: " + profile.getEmail());
            } catch (Exception e) {
                log.error("Failed to send email to: " + profile.getEmail(), e);
            }
        }
    }



}
