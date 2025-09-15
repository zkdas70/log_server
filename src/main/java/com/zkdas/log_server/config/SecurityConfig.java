package com.zkdas.log_server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "register", "/about", "/css/**", "/js/**").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")                 // наша страница
                        .loginProcessingUrl("/login")        // POST-обработка (Spring Security сам сделает)
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login")     // если ошибка логина
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")            // URL для выхода
                        .logoutSuccessUrl("/login?logout") // куда редирект после выхода
                        .invalidateHttpSession(true)     // уничтожаем сессию
                        .deleteCookies("JSESSIONID")     // удаляем cookie сессии
                        .permitAll()                     // доступен всем
                )
                .sessionManagement(session -> session
                        .sessionFixation().migrateSession()
                );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // хеширование паролей в базе
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}