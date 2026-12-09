package com.example.university_pizzery.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.SessionFlashMapManager;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/pizzas/**",
                                "/auth/login", "/auth/register",
                                "/error", "/error/**",
                                "/css/**", "/js/**", "/images/**", "/webjars/**"
                        ).permitAll()
                        .requestMatchers("/cart/**", "/orders/**").hasRole("CUSTOMER")
                        .requestMatchers("/manage/**", "/cook/**").hasAnyRole("COOK", "MANAGER")
                        .requestMatchers("/courier/**").hasAnyRole("COURIER", "MANAGER")
                        .requestMatchers("/profile/**").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .loginProcessingUrl("/auth/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/", true)
                        .failureHandler((request, response, exception) -> {
                            addFlashAttribute(request, response, "loginError");
                            response.sendRedirect("/auth/login");
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .logoutSuccessHandler((request, response, authentication) -> {
                            addFlashAttribute(request, response, "logoutSuccess");
                            response.sendRedirect("/auth/login");
                        })
                        .permitAll()
                )
                .exceptionHandling(ex -> ex.accessDeniedPage("/error/forbidden"))
                .build();
    }

    private void addFlashAttribute(HttpServletRequest request, HttpServletResponse response, String attributeName) {
        FlashMap flashMap = new FlashMap();
        flashMap.put(attributeName, true);
        new SessionFlashMapManager().saveOutputFlashMap(flashMap, request, response);
    }
}