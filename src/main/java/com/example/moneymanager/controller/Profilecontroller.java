package com.example.moneymanager.controller;

import com.example.moneymanager.dto.Authdto;
import com.example.moneymanager.dto.Profiledto;
import com.example.moneymanager.service.Profileservice;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class Profilecontroller {

    private final Profileservice service;

    @PostMapping("/register")
    public ResponseEntity<Profiledto> registerProfile(@RequestBody Profiledto profiledto) {
        Profiledto savedProfile = service.registerProfile(profiledto);
        return ResponseEntity.ok(savedProfile);
    }

    @GetMapping("/activate")
    public ResponseEntity<String> activateProfile(@RequestParam String token) {
        boolean isActivated = service.activateProfile(token);
        if (isActivated) {
            return ResponseEntity.ok("Profile activated successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Activation token not found or already used");
        }
    }
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Authdto authdto){
        try{
            if(!service.isprofileActive(authdto.getEmail())){
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);

            }
            Map<String,Object> response=service.authenticateAndGenerateToken(authdto);
            return ResponseEntity.ok(response);

        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);

        }
    }
}
