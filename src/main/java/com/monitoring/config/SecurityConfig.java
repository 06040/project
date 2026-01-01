package com.monitoring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeRequests(authz -> authz
                // Разрешить доступ к health endpoint всем
                .antMatchers("/actuator/health").permitAll()
                
                // API для управления сервисами - только для ADMIN
                .antMatchers("/api/services/**").hasRole("ADMIN")
                
                // API для просмотра статистики - для ADMIN и USER
                .antMatchers("/api/stats/**").hasAnyRole("ADMIN", "USER")
                
                // API для тестирования ролей
                .antMatchers("/api/test/**").permitAll()
                
                // Все остальные запросы требуют аутентификации
                .anyRequest().authenticated()
            )
            .httpBasic()  // Используем Basic Authentication
            .and()
            .csrf().disable();  // Отключаем CSRF для API

        return http.build();
    }
}
