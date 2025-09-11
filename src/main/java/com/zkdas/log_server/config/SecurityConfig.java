package com.zkdas.log_server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // говорим, что все запросы разрешены без авторизации
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                // отключаем csrf для простоты (особенно если используешь REST API)
                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
