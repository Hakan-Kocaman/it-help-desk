package com.hakan.webproject.domain.models;

import com.hakan.webproject.domain.basemodels.BaseModel;
import com.hakan.webproject.domain.enums.Roles;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "Accounts")
@Getter
@Setter
public class Account extends BaseModel {
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Roles role = Roles.Customer;

    public Account() {
    }
    public Account(String username, String passwordHash, Roles role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }
}
