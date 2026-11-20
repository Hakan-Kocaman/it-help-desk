package com.hakan.webproject.repository;

import com.hakan.webproject.domain.models.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TicketStatusHistoryRepo extends JpaRepository<Ticket, UUID> {
}
