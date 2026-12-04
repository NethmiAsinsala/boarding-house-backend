package com.bhms.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // HTTP Basic is used only during this first backend stage.
                // CSRF protection will be enabled when the browser login is added.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.GET, "/api/status").permitAll()
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/tenant-registration").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("OWNER")
                        .requestMatchers("/api/rooms/**").hasAnyRole("OWNER", "WARDEN")
                        .requestMatchers("/api/tenants/me").hasRole("TENANT")
                        .requestMatchers(HttpMethod.GET, "/api/tenants").hasAnyRole("OWNER", "WARDEN")
                        .requestMatchers("/api/tenants/**").hasAnyRole("OWNER", "WARDEN")
                        .requestMatchers(HttpMethod.POST, "/api/applications").hasRole("TENANT")
                        .requestMatchers("/api/applications/me").hasRole("TENANT")
                        .requestMatchers(HttpMethod.GET, "/api/applications").hasAnyRole("OWNER", "WARDEN")
                        .requestMatchers("/api/applications/**").hasAnyRole("OWNER", "WARDEN")
                        .requestMatchers("/api/allocations/me").hasRole("TENANT")
                        .requestMatchers(HttpMethod.GET, "/api/allocations").hasAnyRole("OWNER", "WARDEN")
                        .requestMatchers("/api/allocations/**").hasAnyRole("OWNER", "WARDEN")
                        .requestMatchers("/api/check-ins/me").hasRole("TENANT")
                        .requestMatchers(HttpMethod.POST, "/api/check-ins/allocations/**")
                                .hasAnyRole("OWNER", "WARDEN")
                        .requestMatchers(HttpMethod.POST, "/api/check-ins/*/financial-record")
                                .hasAnyRole("OWNER", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.GET, "/api/check-ins")
                                .hasAnyRole("OWNER", "WARDEN", "ACCOUNTANT")
                        .requestMatchers("/api/check-ins/**")
                                .hasAnyRole("OWNER", "WARDEN", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.PATCH, "/api/rates/*/decision").hasRole("OWNER")
                        .requestMatchers(HttpMethod.POST, "/api/rates")
                                .hasAnyRole("OWNER", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.GET, "/api/rates")
                                .hasAnyRole("OWNER", "ACCOUNTANT")
                        .requestMatchers("/api/rates/**").hasAnyRole("OWNER", "ACCOUNTANT")
                        .requestMatchers(HttpMethod.POST, "/api/utility-readings")
                                .hasAnyRole("OWNER", "WARDEN")
                        .requestMatchers(HttpMethod.GET, "/api/utility-readings")
                                .hasAnyRole("OWNER", "WARDEN", "ACCOUNTANT")
                        .requestMatchers("/api/utility-readings/**").hasAnyRole("OWNER", "WARDEN")
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
