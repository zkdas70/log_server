package com.zkdas.log_server.web.service;

import com.zkdas.log_server.web.exception.ResourceNotFoundException;

public class LimitOffsetValidator {
    public static void validate_limit(int limit) throws ResourceNotFoundException {
        if (limit > 1_000 || limit < 10) {
            throw new ResourceNotFoundException();
        }
    }
}
