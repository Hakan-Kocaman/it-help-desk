package com.hakan.webproject.domain.models;

import com.hakan.webproject.domain.basemodels.BaseModel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "SatisfactionRatings")
@Getter
@Setter
public class SatisfactionRating extends BaseModel {
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticketId", nullable = false, unique = true)
    private Ticket ticket;

    @Column(nullable = false)
    private int score;

    @Column(length = 1000)
    private String comment;

    protected SatisfactionRating() { }

    public SatisfactionRating(Ticket ticket, int score, String comment) {
        this.ticket = ticket;
        this.score = score;
        this.comment = comment;
    }
}
