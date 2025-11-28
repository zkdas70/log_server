package com.zkdas.log_server.database.entity;

import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.Map;

@Entity
@Getter
@Setter
@Table(name = "logs")
public class LogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "logs_id_gen")
    @SequenceGenerator(name = "logs_id_gen", sequenceName = "logs_id_seq", allocationSize = 1)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @Column(name = "\"timestamp\"", nullable = false)
    private OffsetDateTime timestamp;

    @NotNull
    @Column(name = "\"level\"", nullable = false)
    private String level;

    @NotNull
    @Column(name = "logger_name", nullable = false)
    private String loggerName;

    @NotNull
    @Column(name = "message", nullable = false)
    private String message;

    @Column(name = "json_params")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> jsonParams;

    @Column(name = "traceback")
    private String traceback;

    @Column(name = "filename")
    private String filename;

    @Column(name = "line_number")
    private Integer lineNumber;
    @Column(name = "method_name")
    private String methodName;
}