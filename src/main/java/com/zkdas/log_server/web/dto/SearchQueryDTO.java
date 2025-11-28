package com.zkdas.log_server.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;

public class SearchQueryDTO extends LimitOffsetDTO {
    @JsonProperty("search_query")
    @NotEmpty
    private String search_query;

    public String get_search_query() {
        return this.search_query;
    }

    public void set_search_query(String search_query) {
        this.search_query = search_query;
    }
}
