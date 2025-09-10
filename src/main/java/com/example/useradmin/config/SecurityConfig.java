package com.example.useradmin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.LogoutConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .anyRequest().permitAll() // 临时允许所有请求
                )
                .csrf(csrf -> csrf.disable()) // 禁用CSRF
                .httpBasic(httpBasic -> httpBasic.disable()) // 禁用HTTP Basic认证
                .formLogin(form -> form.disable()) // 禁用表单登录
                .logout(logout -> logout.disable()); // 禁用登出

        return http.build();
    }
}