package com.zkdas.log_server.database.entity;

import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "programs")
public class SafeProgram {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Size(max = 255)
    @NotNull
    @Column(name = "name", nullable = false)
    private String name;



//    @NotNull
//    @Column(name = "hash_token", nullable = false)
//    private String hashToken;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

//    public String getHashToken() {
//        return hashToken;
//    }
//
//    public void setHashToken(String hashToken) {
//        this.hashToken = hashToken;
//    }

}