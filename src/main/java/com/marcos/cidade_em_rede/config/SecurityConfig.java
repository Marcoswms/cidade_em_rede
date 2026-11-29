package com.marcos.cidade_em_rede.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(
                                "/ocorrencias/**",
                                "/usuarios/**"
                        )
                )
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .logout(logout -> logout.disable())
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendRedirect("/login")
                        )
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/",
                                "/login",
                                "/cadastro",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico"
                        ).permitAll()

                        .requestMatchers(HttpMethod.POST, "/usuarios").permitAll()
                        .requestMatchers(HttpMethod.POST, "/usuarios/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/cadastro").permitAll()
                        .requestMatchers(HttpMethod.POST, "/cadastro").permitAll()

                        .requestMatchers("/painel").hasRole("FUNCIONARIO")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/web/ocorrencias/*/status"
                        ).hasRole("FUNCIONARIO")

                        .requestMatchers("/web/ocorrencias/**").authenticated()

                        .requestMatchers(HttpMethod.POST, "/ocorrencias").permitAll()

                        .requestMatchers(HttpMethod.PATCH, "/ocorrencias/*/status")
                        .hasRole("FUNCIONARIO")

                        .requestMatchers(HttpMethod.PUT, "/ocorrencias/*")
                        .hasRole("FUNCIONARIO")

                        .requestMatchers(HttpMethod.DELETE, "/ocorrencias/*")
                        .hasRole("FUNCIONARIO")

                        .anyRequest().authenticated()
                );

        return http.build();
    }
}