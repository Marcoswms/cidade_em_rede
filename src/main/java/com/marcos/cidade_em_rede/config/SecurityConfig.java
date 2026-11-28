package com.marcos.cidade_em_rede.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .formLogin(form -> form.disable())

                .httpBasic(basic -> basic.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )

                .authorizeHttpRequests(auth -> auth

                        // Página inicial
                        .requestMatchers("/").permitAll()

                        // Cadastro e login
                        .requestMatchers(HttpMethod.POST, "/usuarios").permitAll()
                        .requestMatchers(HttpMethod.POST, "/usuarios/login").permitAll()

                        // Consultas públicas de ocorrências
                        .requestMatchers(HttpMethod.GET, "/ocorrencias/**").permitAll()

                        // Registro público de ocorrências
                        .requestMatchers(HttpMethod.POST, "/ocorrencias").permitAll()

                        // Alteração de status: funcionário
                        .requestMatchers(HttpMethod.PATCH, "/ocorrencias/*/status")
                        .hasRole("FUNCIONARIO")

                        // Atualização: funcionário
                        .requestMatchers(HttpMethod.PUT, "/ocorrencias/*")
                        .hasRole("FUNCIONARIO")

                        // Exclusão: funcionário
                        .requestMatchers(HttpMethod.DELETE, "/ocorrencias/*")
                        .hasRole("FUNCIONARIO")

                        // Qualquer outra rota exige autenticação
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}