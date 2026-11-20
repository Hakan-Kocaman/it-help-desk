package com.hakan.webproject.domain.transfer;

import com.hakan.webproject.domain.enums.TicketPriorities;
import com.hakan.webproject.domain.enums.TicketStatuses;
import lombok.Setter;

import java.time.Instant;

@Setter
public class TicketViewTransfer {
    private Integer number;
    private String title;
    private String description;
    private TicketStatuses status = TicketStatuses.Open;
    private TicketPriorities priority = TicketPriorities.Low;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant resolvedAt;

    public TicketViewTransfer(Integer number, String title, String description, TicketStatuses status, TicketPriorities priority, Instant createdAt, Instant updatedAt, Instant resolvedAt) {
        this.number = number;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.resolvedAt = resolvedAt;
    }
}
