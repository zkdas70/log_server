package com.zkdas.log_server.database.entity;

import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "programs_view")
public class ProgramsView {
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Integer id;

    @Size(max = 255)
    @Column(name = "program_name")
    private String programName;

    @Size(max = 100)
    @Column(name = "author_nickname", length = 100)
    private String authorNickname;

    @Column(name = "author_id")
    private Integer authorId;

    @Size(max = 100)
    @Column(name = "responsible_nickname", length = 100)
    private String responsibleNickname;

    @Column(name = "responsible_id")
    private Integer responsibleId;

    public Integer getId() {
        return id;
    }

    public String getProgramName() {
        return programName;
    }

    public String getAuthorNickname() {
        return authorNickname;
    }

    public Integer getAuthorId() {
        return authorId;
    }

    public String getResponsibleNickname() {
        return responsibleNickname;
    }

    public Integer getResponsibleId() {
        return responsibleId;
    }

    protected ProgramsView() {
    }
}