package com.hakan.webproject.repository;

import com.hakan.webproject.domain.enums.TicketStatuses;
import com.hakan.webproject.domain.models.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TicketRepo extends JpaRepository<Ticket, UUID> {
    List<Ticket> findByCreatedById(UUID accountId);
    List<Ticket> findByAssignedToId(UUID accountId);

    boolean existsByNumber(Integer number);


    List<Ticket> findByStatus(TicketStatuses ticketStatuses);

    Ticket getTicketByNumber(Integer number);

    List<Ticket> findByCreatedByIdOrderByCreatedAtDesc(UUID accountId);

    List<Ticket> findByAssignedToIdAndStatusNotOrderByCreatedAtDesc(UUID accountId,TicketStatuses status);

    List<Ticket> findAllByOrderByCreatedAtDesc();

    List<Ticket> findByStatusOrderByCreatedAtDesc(TicketStatuses ticketStatuses);

    int countTicketByAssignedToId(UUID accountId);
}
