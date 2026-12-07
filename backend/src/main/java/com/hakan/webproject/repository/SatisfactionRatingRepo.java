package com.hakan.webproject.repository;

import com.hakan.webproject.domain.models.SatisfactionRating;
import com.hakan.webproject.domain.models.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SatisfactionRatingRepo extends JpaRepository<SatisfactionRating, UUID> {
    boolean existsByTicket(Ticket ticket);
    @Query("select avg(r.score) from SatisfactionRating r where r.ticket.assignedTo.id = :accountId")
    Double findAverageScoreByAssignedToId(@Param("accountId") UUID accountId);

    Optional<SatisfactionRating> findByTicket(Ticket ticket);
}