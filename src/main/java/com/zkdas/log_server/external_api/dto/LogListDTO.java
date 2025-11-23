package com.zkdas.log_server.external_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;

import java.util.List;

@Getter
public class LogListDTO {
    @NotEmpty
    @JsonProperty("api_key")
    private String api_key;


    @NotEmpty
    @JsonProperty("logs")
    private List<LogDTO> logs;
}