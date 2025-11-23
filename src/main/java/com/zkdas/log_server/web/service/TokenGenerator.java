package com.zkdas.log_server.web.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class TokenGenerator {
    private static final String _CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+[]{}|;:,.<>?";
    private static final int _STRING_LENGTH = 100;

    public String generate_token() {
        SecureRandom secure_random = new SecureRandom();
        StringBuilder string_builder = new StringBuilder(_STRING_LENGTH);

        for (int i = 0; i < _STRING_LENGTH; i++) {
            int random_index = secure_random.nextInt(_CHARACTERS.length());
            string_builder.append(_CHARACTERS.charAt(random_index));
        }

        return string_builder.toString();
    };
}
