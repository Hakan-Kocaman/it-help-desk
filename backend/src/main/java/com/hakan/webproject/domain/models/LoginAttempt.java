package com.hakan.webproject.domain.models;

import com.hakan.webproject.domain.basemodels.AccountOwned;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "LoginAttempts")
public class LoginAttempt extends AccountOwned {
    @Column(nullable = false, updatable = false)
    private boolean success;

    public LoginAttempt(Account account, boolean success) {
        super(account);
        this.success = success;
    }

    protected LoginAttempt() {}
}
