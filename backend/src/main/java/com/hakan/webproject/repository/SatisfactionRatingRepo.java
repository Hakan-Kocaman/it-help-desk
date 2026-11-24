package com.hakan.webproject.repository;

import com.hakan.webproject.domain.models.SatisfactionRating;
import com.hakan.webproject.domain.models.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SatisfactionRatingRepo extends JpaRepository<SatisfactionRating, UUID> {
    boolean existsByTicket(Ticket ticket);
}