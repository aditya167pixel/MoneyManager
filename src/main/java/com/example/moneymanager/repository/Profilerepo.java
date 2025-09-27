package com.example.moneymanager.repository;

import com.example.moneymanager.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface Profilerepo extends JpaRepository<Profile, Long> {

    // custom finder method by email
    Optional<Profile> findByEmail(String email);

    // finder method by activation token
    Optional<Profile> findByActivationToken(String activationToken);
}

