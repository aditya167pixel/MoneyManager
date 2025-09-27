package com.example.moneymanager.service;

import com.example.moneymanager.entity.Profile;
import com.example.moneymanager.repository.Profilerepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final Profilerepo repo;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Fetch profile from DB
        Profile profile = repo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Profile not found with this email: " + email));

        // Return a Spring Security User object
        return User.builder()
                .username(profile.getEmail())
                .password(profile.getPassword())
                .authorities(Collections.emptyList()) // No roles yet, can add roles later
                .build();
    }
}
