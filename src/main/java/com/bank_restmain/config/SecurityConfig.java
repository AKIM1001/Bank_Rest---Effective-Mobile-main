package com.bank_restmain.config;


import com.bank_restmain.entity.enums.Role;
import com.bank_restmain.security.LoginAndPasswordFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private static final String ADMIN_ROLE_NAME = Role.ADMIN.name();

    /**
     * Конфигурационный класс безопасности Spring Security.
     * <p>
     * Настраивает фильтры безопасности, политику сессий, правила доступа к эндпоинтам
     * и компоненты для аутентификации и шифрования паролей.
     * </p>
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationManager authenticationManager) throws Exception {

        LoginAndPasswordFilter loginAndPasswordFilter = new LoginAndPasswordFilter(authenticationManager);

        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth ->
                        auth.requestMatchers(
                                        "/api/v1/user/find/{id}",
                                        "/api/v1/card/find/{userId}",
                                        "/api/v1/card/find/{userEmail}",
                                        "/api/v1/transaction/find/{userId}",
                                        "/api/v1/user/delete/{email}",
                                        "/api/v1/card/delete/{userId}",
                                        "/api/v1/card/delete/{userEmail}",
                                        "/api/v1/transaction/delete/**"
                                ).hasRole(ADMIN_ROLE_NAME)
                                .requestMatchers(
                                        "/api/v1/user/save/**"
                                ).permitAll()
                                .requestMatchers(
                                        "/api/v1/card/find/{fullCardName}",
                                        "/api/v1/transaction/**",
                                        "/api/v1/**"
                                ).authenticated()
                )
                .addFilterBefore(loginAndPasswordFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {

        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
