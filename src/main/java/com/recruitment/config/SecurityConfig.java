package com.recruitment.config;

import com.recruitment.entity.User;
import com.recruitment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor

public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final UserRepository userRepository;

    // ✅ PASSWORD ENCODER (QUAN TRỌNG NHẤT)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private final CustomUserDetailsService userDetailsService;
    // ✅ AUTHENTICATION PROVIDER (FIX LỖI LOGIN)
@Bean
public AuthenticationProvider authenticationProvider() {
    DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
    authProvider.setUserDetailsService(userDetailsService);
    authProvider.setPasswordEncoder(passwordEncoder());
    return authProvider;
}
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    // ✅ FILTER CHAIN (GIỮ NGUYÊN CỦA BẠN)
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Static files
                .requestMatchers("/index.html", "/", "/*.html", "/*.js", "/*.css", "/*.ico").permitAll()
                .requestMatchers("/static/**", "/css/**", "/js/**", "/images/**", "/assets/**").permitAll()

                // Public API
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/jobs/**").permitAll()
                .requestMatchers("/uploads/**").permitAll()
                .requestMatchers("/cvs/**").permitAll()
                .requestMatchers("/.well-known/**").permitAll()
                .requestMatchers("/error").permitAll()

                // OCR routes
                .requestMatchers("/", "/scan", "/save", "/documents", "/export/**").permitAll()

                // Admin
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // Employer
                .requestMatchers(HttpMethod.POST, "/api/jobs").hasRole("EMPLOYER")
                .requestMatchers(HttpMethod.PUT, "/api/jobs/**").hasRole("EMPLOYER")
                .requestMatchers(HttpMethod.DELETE, "/api/jobs/**").hasRole("EMPLOYER")
                .requestMatchers("/api/profile/employer/**").hasRole("EMPLOYER")

                // Candidate
                .requestMatchers("/api/applications/apply").hasRole("CANDIDATE")
                .requestMatchers("/api/cvs/**").hasRole("CANDIDATE")
                .requestMatchers("/api/profile/candidate/**").hasRole("CANDIDATE")
                .requestMatchers(HttpMethod.PATCH, "/api/applications/*/reject-job").hasRole("CANDIDATE")

                // Authenticated
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}