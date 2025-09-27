package com.example.moneymanager.config;

import com.example.moneymanager.service.Profileservice;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataFixConfig {

    @Bean
    public CommandLineRunner fixPasswords(Profileservice profileservice) {
        return args -> {
            profileservice.hashExistingPasswords();
            System.out.println("✅ Password migration check completed");
        };
    }
}
