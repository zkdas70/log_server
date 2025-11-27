package com.zkdas.log_server.database.entity;

import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.Map;

@Entity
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public OffsetDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(OffsetDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getLoggerName() {
        return loggerName;
    }

    public void setLoggerName(String loggerName) {
        this.loggerName = loggerName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<String, Object> getJsonParams() {
        return jsonParams;
    }

    public void setJsonParams(Map<String, Object> jsonParams) {
        this.jsonParams = jsonParams;
    }

    public String getTraceback() {
        return traceback;
    }

    public void setTraceback(String traceback) {
        this.traceback = traceback;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public Integer getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(Integer lineNumber) {
        this.lineNumber = lineNumber;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public String level() {
        return level;
    }

    public LogEntity setLevel(String level) {
        this.level = level;
        return this;
    }

/*
 TODO [Reverse Engineering] create field to map the 'level' column
 Available actions: Define target Java type | Uncomment as is | Remove column mapping
    @Column(name = "level", columnDefinition = "log_level not null")
    private Object level;
*/
}