package com.zkdas.log_server.database.user;

import com.zkdas.log_server.database.Admin;
import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
//@Table(name = "users")
public class UnSafeUser extends SafeUser {
    @NotNull
    @Column(name = "password_hash", nullable = false, length = Integer.MAX_VALUE)
    private String password_hash;
}