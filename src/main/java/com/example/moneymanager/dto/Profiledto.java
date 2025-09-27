package com.example.moneymanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Profiledto {
    private Long id;
    private String fullname;
    private String email;
    private String password;
    private String imageurl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String activationToken;
}
