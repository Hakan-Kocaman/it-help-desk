package com.hakan.webproject.repository;

import com.hakan.webproject.domain.models.LoginAttempt;
import com.hakan.webproject.domain.models.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface LoginAttemptRepo extends JpaRepository<LoginAttempt, UUID>{
    Optional<LoginAttempt> findFirstByAccountIdAndSuccessTrueOrderByCreatedAtDesc(UUID accountId);
    long countByAccountIdAndSuccessFalseAndCreatedAtAfter(UUID accountId, Instant since);
}