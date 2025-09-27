package com.example.moneymanager.service;

import com.example.moneymanager.config.SecurityConfig;
import com.example.moneymanager.dto.Authdto;
import com.example.moneymanager.dto.Profiledto;
import com.example.moneymanager.entity.Profile;
import com.example.moneymanager.repository.Profilerepo;
import com.example.moneymanager.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class Profileservice {

    private final Profilerepo repo;
    private final Emailservice emailservice;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public Profiledto registerProfile(Profiledto profiledto) {

        Profile profile = Profile.builder()
                .fullname(profiledto.getFullname())
                .email(profiledto.getEmail())
                .password(passwordEncoder.encode(profiledto.getPassword())) // hashed password
                .imageurl(profiledto.getImageurl())
                .activationToken(UUID.randomUUID().toString())
                .isActive(false)
                .build();

        Profile saved = repo.save(profile);

        // Activation email
        String activationLink = "http://localhost:8080/api/activate?token=" + profile.getActivationToken();
        String subject = "Activate your Money Manager account";
        String body = "Click on the following link to activate your account:\n" + activationLink;
        emailservice.sendEmail(profile.getEmail(), subject, body);

        // Return DTO including token for testing
        return Profiledto.builder()
                .id(saved.getId())
                .fullname(saved.getFullname())
                .email(saved.getEmail())
                .password(null) // never return password in response
                .imageurl(saved.getImageurl())
                .createdAt(saved.getCreatedAt())
                .updatedAt(saved.getUpdatedAt())
                .activationToken(saved.getActivationToken())
                .build();
    }

    public boolean activateProfile(String activationToken) {
        return repo.findByActivationToken(activationToken)
                .map(profile -> {
                    if (!profile.getIsActive()) {
                        profile.setIsActive(true);
                        profile.setActivationToken(null);
                        repo.save(profile);
                        return true;
                    }
                    return false; // already active
                })
                .orElse(false); // token not found
    }
    public boolean isprofileActive(String email){
        return repo.findByEmail(email).map(Profile::getIsActive).orElse(false);

    }
    public Profile getcurrentprofile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return repo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Profile not found with email: " + email));
    }
    public void hashExistingPasswords() {
        List<Profile> profiles = repo.findAll();
        for (Profile profile : profiles) {
            String password = profile.getPassword();
            if (!password.startsWith("$2a$")) { // not BCrypt
                profile.setPassword(passwordEncoder.encode(password));
                repo.save(profile);
            }
        }
    }
    public Profiledto getPublicProfile(String email) {
        Profile profile = repo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Profile not found with email: " + email));

        return Profiledto.builder()
                .fullname(profile.getFullname())
                .email(profile.getEmail())       // optional
                .imageurl(profile.getImageurl())
                .build();
    }

    public Map<String, Object> authenticateAndGenerateToken(Authdto authdto) {
        try{
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authdto.getEmail(),authdto.getPassword()));
            String token = jwtUtil.generateToken(authdto.getEmail());

            return Map.of(
                "token",token,
                "user",getPublicProfile(authdto.getEmail())
            );

        }catch(Exception e){
            throw new RuntimeException("Invalid email or password");

        }
    }
}
