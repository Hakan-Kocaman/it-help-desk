package com.hakan.webproject.domain.models;

import com.hakan.webproject.domain.basemodels.BaseModel;
import com.hakan.webproject.domain.enums.TicketCategories;
import com.hakan.webproject.domain.enums.TicketPriorities;
import com.hakan.webproject.domain.enums.TicketStatuses;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "Tickets")
public class Ticket extends BaseModel {

    @Column(nullable = false, unique = true, updatable = false)
    private Integer number;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketStatuses status = TicketStatuses.Open;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketPriorities priority = TicketPriorities.Low;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TicketCategories category = TicketCategories.Other;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    private List<TicketStatusHistory> statusHistory = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "createdById", nullable = false)
    private Account createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignedToId")
    private Account assignedTo;

    @UpdateTimestamp
    private Instant updatedAt;

    private Instant resolvedAt;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    private List<TicketMessage> messages = new ArrayList<>();

    @OneToOne(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    private SatisfactionRating rating;

    public Ticket(Integer number, String title, String description, TicketStatuses status, TicketPriorities priority, TicketCategories category, Account createdBy) {
        this.number = number;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.status = status;
        this.createdBy = createdBy;
    }
    public Ticket(Integer number, String title, String description, TicketCategories category, TicketStatuses status, TicketPriorities priority,List<TicketStatusHistory> statusHistory, Account createdBy, Account assignedTo, Instant updatedAt, Instant resolvedAt, List<TicketMessage> messages, SatisfactionRating rating) {
        this.number = number;
        this.title = title;
        this.description = description;
        this.status = status;
        this.category = category;
        this.priority = priority;
        this.statusHistory = statusHistory;
        this.createdBy = createdBy;
        this.assignedTo = assignedTo;
        this.updatedAt = updatedAt;
        this.resolvedAt = resolvedAt;
        this.messages = messages;
        this.rating = rating;
    }

    protected Ticket() {

    }
}
