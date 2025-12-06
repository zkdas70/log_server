package com.zkdas.log_server.config;

import com.zkdas.log_server.database.repository.TokenRepository;
import com.zkdas.log_server.web.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * Конфигурация безопасности Spring Security для приложения.
 * <p>
 * Настраивает:
 * <ul>
 *     <li>Авторизацию запросов и страницы входа/выхода</li>
 *     <li>Форму логина и обработку ошибок</li>
 *     <li>Запоминание пользователя (remember-me)</li>
 *     <li>Защиту сессий и cookie</li>
 *     <li>Принудительное использование HTTPS и HSTS</li>
 * </ul>
 */
@Configuration
public class SecurityConfig {
    // бины
    /**
     * репозиторий для хранения токенов "remember-me"
     */
    private final TokenRepository _TOKEN_REPOSITORY;
    /**
     * Сервис для загрузки пользователей
     */
    @Lazy
    private final UserDetailsService _USER_DETAILS_SERVICE;

    // поля из файлов
    /**
     * Секретный ключ для подписи токенов "remember-me"
     */
    private final String _SECRET_KEY;

    public SecurityConfig(
            TokenRepository token_repository,
            @Lazy CustomUserDetailsService user_details_service,
            @Value("${security.secret_key}") String secret_key
    ) {
        this._TOKEN_REPOSITORY = token_repository;
        this._USER_DETAILS_SERVICE = user_details_service;
        this._SECRET_KEY = secret_key;
    }

    /**
     * Настраивает цепочку фильтров Spring Security.
     * <p>
     * Определяет:
     * <ul>
     *     <li>Разрешенные публичные URL</li>
     *     <li>Настройки формы логина</li>
     *     <li>Настройки "remember-me"</li>
     *     <li>Настройки выхода и уничтожения сессий</li>
     *     <li>Принудительное HTTPS</li>
     *     <li>Политику управления сессиями</li>
     * </ul>
     *
     * @param http объект для настройки HttpSecurity
     * @return настроенную цепочку фильтров
     * @throws Exception если произошла ошибка конфигурации
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Настройка csrf токенов
                .csrf(csrf -> csrf
                        // не требовать наличие токена от не важных запросов (не меняющих базу)
                        .ignoringRequestMatchers("/api/view/**")
                )
                // Настройка авторизации HTTP-запросов
                .authorizeHttpRequests(auth -> auth
                        // Разрешение доступа ко всем указанным публичным URL без аутентификации
                        .requestMatchers(
                                "/",
                                "/login",
                                "/register",
                                "/favicon.ico", // иконка сайта
                                "/about", // информация о сайте
                                "/css/**",// все CSS-файлы
                                "/js/**", // все JS-файлы
//                                "/images/**", // все изображения
                                "/log-api/**"
                        ).permitAll()
                        .requestMatchers("/templates/admin/**").hasAuthority("ROLE_ADMIN")
                        // Все остальные запросы требуют аутентификации
                        .anyRequest().authenticated()
                )
                // Настройка формы логина
                .formLogin(form -> form
                        // собственная страница логина
                        .loginPage("/login")
                        // URL для обработки POST-запроса логина
                        .loginProcessingUrl("/login")
                        // перенаправление после успешного входа
                        .defaultSuccessUrl("/", true)
                        // перенаправление на страницу логина с параметром ошибки при неудачном входе
                        .failureHandler((request, response, exception) ->
                                response.sendRedirect("/login?error=true"))  // если ошибка логина
                        // форма логина доступна всем
                        .permitAll()
                )

                // Настройка функции "запомнить меня" (remember-me)
                .rememberMe(rememberMe -> rememberMe
                        .tokenRepository(this._TOKEN_REPOSITORY)
                        .tokenValiditySeconds(60 * 60 * 24 * 365) // срок действия токена: 1 год
                        .userDetailsService(this._USER_DETAILS_SERVICE) // сервис для загрузки пользователя
                        .rememberMeParameter("remember-me") // имя чекбокса `remember` в форме
                        .key(this._SECRET_KEY)  // секретный ключ для шифрации токенов
                )

                // Настройка выхода из системы
                .logout(logout -> logout
                        .logoutUrl("/logout")            // URL для выхода
                        .logoutSuccessHandler((request, response, authentication) ->
                                // перенаправление на страницу логина после выхода с параметром logout
                                response.sendRedirect("/login?logout=true")) // куда редирект после выхода
                        .invalidateHttpSession(true) // уничтожение текущей сессии
                        .deleteCookies("JSESSIONID", "XSRF-TOKEN", "remember-me") // удаление cookie сессии
                        .permitAll() // доступен всем без аутентификации
                )
                // Принудительное использование HTTPS + HSTS
                .redirectToHttps(withDefaults())
                // Настройка управления сессиями
                .sessionManagement(session -> session
                        .sessionFixation().migrateSession() // защита от атак с фиксацией сессий
                );

        return http.build(); // Возвращает полностью настроенную цепочку фильтров безопасности
    }

    /**
     * Компонент для хеширования паролей.
     *
     * @return PasswordEncoder для хеширования паролей с использованием BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // хеширование паролей в базе
        return new BCryptPasswordEncoder();
    }


    /**
     * Компонент для аутентификации пользователей.
     *
     * @param authConfig конфигурация аутентификации Spring Security
     * @return AuthenticationManager для аутентификации
     * @throws Exception если произошла ошибка при создании менеджера аутентификации
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}