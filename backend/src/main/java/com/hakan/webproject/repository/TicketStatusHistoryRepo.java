package com.hakan.webproject.repository;

import com.hakan.webproject.domain.models.Ticket;
import com.hakan.webproject.domain.models.TicketStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TicketStatusHistoryRepo extends JpaRepository<TicketStatusHistory, UUID> {
    List<TicketStatusHistory> findAllByTicketOrderByCreatedAtDesc(Ticket ticket);

    List<TicketStatusHistory> findTop10ByChangedByIdOrderByCreatedAtDesc(UUID accountId);
}
