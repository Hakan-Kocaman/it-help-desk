package com.hakan.webproject.domain.models;

import com.hakan.webproject.domain.basemodels.BaseModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "TicketCategories")
@Getter
@Setter
public class TicketCategory extends BaseModel {

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    public TicketCategory() {

    }
    public TicketCategory(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
