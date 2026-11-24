package com.hakan.webproject.repository;

import com.hakan.webproject.domain.models.Ticket;
import com.hakan.webproject.domain.models.TicketMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TicketMessageRepo extends JpaRepository<TicketMessage, UUID> {

    List<TicketMessage> findByTicketOrderByCreatedAtDesc(Ticket ticket);
}
