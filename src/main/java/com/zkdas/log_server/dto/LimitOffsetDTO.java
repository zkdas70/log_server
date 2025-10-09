package com.zkdas.log_server.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LimitOffsetDTO {
    private int _limit;
    private int _offset;

    public int get_limit() {
        return this._limit;
    }

    public int get_offset() {
        return this._offset;
    }

    @JsonProperty("limit")
    public void set_limit(int limit) {
        this._limit = limit;
    }

    @JsonProperty("offset")
    public void set_offset(int offset) {
        this._offset = offset;
    }
}
