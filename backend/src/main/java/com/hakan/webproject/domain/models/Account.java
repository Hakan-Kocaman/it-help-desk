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
    @Column(nullable = false, length = 30)
    private String username;

    @Column(nullable = false, unique = true, length = 50)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Roles role = Roles.Customer;

    @Column(nullable = false)
    private boolean isActive = true;

    public Account() {
    }

    public Account(String username, String email, String passwordHash, Roles role, boolean isActive) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.isActive = isActive;
    }
}
