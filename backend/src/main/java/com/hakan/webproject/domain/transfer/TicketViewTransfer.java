package com.hakan.webproject.domain.transfer;

import com.hakan.webproject.domain.enums.TicketCategories;
import com.hakan.webproject.domain.enums.TicketPriorities;
import com.hakan.webproject.domain.enums.TicketStatuses;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class TicketViewTransfer {
    private Integer number;
    private String title;
    private String description;
    private TicketCategories category;
    private TicketStatuses status = TicketStatuses.Open;
    private TicketPriorities priority = TicketPriorities.Low;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant resolvedAt;

    public TicketViewTransfer(Integer number, String title, String description,TicketCategories category, TicketStatuses status, TicketPriorities priority, Instant createdAt, Instant updatedAt, Instant resolvedAt) {
        this.number = number;
        this.title = title;
        this.description = description;
        this.category = category;
        this.status = status;
        this.priority = priority;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.resolvedAt = resolvedAt;
    }
}
