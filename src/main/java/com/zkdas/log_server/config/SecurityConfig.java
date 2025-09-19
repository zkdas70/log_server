package com.zkdas.log_server.config;

import com.zkdas.log_server.repository.TokenRepository;
import com.zkdas.log_server.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {
    private final TokenRepository tokenRepository;
    private final UserDetailsService userDetailsService;
    private final String secret_key;



    public SecurityConfig(
            TokenRepository tokenRepository,
            CustomUserDetailsService userDetailsService,
            @Value("${security.secret_key}") String secret_key
    ) {
        this.tokenRepository = tokenRepository;
        this.userDetailsService = userDetailsService;
        this.secret_key = secret_key;
    }


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/register", "/favicon.ico", "/about",
                                "/css/**", "/js/**", "/images/**").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")                 // наша страница
                        .loginProcessingUrl("/login")        // POST-обработка (Spring Security сам сделает)
                        .defaultSuccessUrl("/", true)
                        .failureHandler((request, response, exception) ->
                                response.sendRedirect("/login?error=true"))     // если ошибка логина
                        .permitAll()
                )
                .rememberMe(rememberMe -> rememberMe
                        .tokenRepository(tokenRepository)
                        .tokenValiditySeconds(60 * 60 * 24 * 365) // 1 год
                        .userDetailsService(userDetailsService)
                        .rememberMeParameter("remember-me") // имя чекбокса в форме
                        .key(secret_key)
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")            // URL для выхода
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.sendRedirect("/login?logout=true")) // куда редирект после выхода
                        .invalidateHttpSession(true)     // уничтожаем сессию
                        .deleteCookies("JSESSIONID", "XSRF-TOKEN", "remember-me")     // удаляем cookie сессии
                        .permitAll()                     // доступен всем
                )
                // Принудительный HTTPS + HSTS
                .redirectToHttps(withDefaults())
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