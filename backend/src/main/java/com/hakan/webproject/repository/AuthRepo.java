package com.hakan.webproject.repository;

import com.hakan.webproject.domain.models.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AuthRepo extends JpaRepository<Account, UUID> {

    boolean existsByUsername(String normalizedUsername);
    Optional<Account> findByUsername(String username);
}