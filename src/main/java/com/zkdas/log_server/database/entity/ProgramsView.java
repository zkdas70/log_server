package com.zkdas.log_server.database.entity;

import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "programs_view")
@Getter
@Setter
public class ProgramsView {
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Integer id;

    @Size(max = 255)
    @Column(name = "program_name")
    private String program_name;

    @Size(max = 100)
    @Column(name = "author_nickname", length = 100)
    private String author_nickname;

    @Column(name = "author_id")
    private Integer author_id;

    @Size(max = 100)
    @Column(name = "responsible_nickname", length = 100)
    private String responsible_nickname;

    @Column(name = "responsible_id")
    private Integer responsible_id;

    public Integer getId() {
        return id;
    }

    public String getProgramName() {
        return program_name;
    }

    public String getAuthorNickname() {
        return author_nickname;
    }

    public Integer getAuthorId() {
        return author_id;
    }

    public String getResponsibleNickname() {
        return responsible_nickname;
    }

    public Integer getResponsibleId() {
        return responsible_id;
    }

    protected ProgramsView() {
    }
}