package com.bankmanagement.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity     // It enables @PreAuthorize
public class SecurityConfig
{
    // ==================== PASSWORD ENCODER ====================
    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    // ==================== USERS CONFIGURATION ====================
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder ) 
    {        
        // User with USER role
        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder.encode("user123"))
                .roles("USER")
                .build();

        // Admin with ADMIN and USER roles
        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .roles("ADMIN", "USER")
                .build();

        return new InMemoryUserDetailsManager(user, admin);
    }
    
    // ==================== SECURITY FILTER CHAIN ====================
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
    {        
        http
            .csrf(csrf -> csrf.disable())                                     // Disable CSRF for REST APIs
            .sessionManagement(session ->                                     // Stateless session (no session stored on server)
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Authorization Rules
            .authorizeHttpRequests(auth -> auth
                
                // Admin only endpoints
                .requestMatchers(HttpMethod.GET, "/api/bank/all").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/bank/delete/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/bank/deactivate/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/bank/activate/**").hasRole("ADMIN")
                
                // User and Admin endpoints
                .requestMatchers("/api/bank/**").hasAnyRole("USER", "ADMIN")
                
                // All other requests need authentication
                .anyRequest().authenticated()
            )
            
            // Use HTTP Basic Authentication
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
