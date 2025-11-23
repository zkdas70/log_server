package com.zkdas.log_server.external_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.util.Date;
import java.util.Map;

@Getter
public class LogDTO {
    @NotNull
    @JsonProperty("timestamp")
    private Date date;

    @NotBlank
    @JsonProperty("logger_name")
    private String logger_name;

    @NotBlank
    @JsonProperty("level")
    private String level;

    @NotBlank
    @JsonProperty("message")
    private String message;


    @JsonProperty("json_params")
    private Map<String, Object> json_params;

    @JsonProperty("traceback")
    private String traceback;

    @JsonProperty("filename")
    private String filename;

    @JsonProperty("line_number")
    private int line_number;


    @JsonProperty("method_name")
    private String method_name;

}
