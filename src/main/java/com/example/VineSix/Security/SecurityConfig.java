package com.example.VineSix.Security;

import com.example.VineSix.Service.WinemakerService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import lombok.AllArgsConstructor;

@Configuration
@AllArgsConstructor
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private final WinemakerService winemakerService;

    @Bean
    public UserDetailsService userDetailsService(){
        return winemakerService;
    }

    @Bean
    public AuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(winemakerService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            // Disable CSRF for simplicity (enable it for production and handle exceptions properly)
            .csrf(AbstractHttpConfigurer::disable)
    
            // Configure form-based login
            .formLogin(form -> form
                .loginPage("/req/login").permitAll() // Allow everyone to access the login page
                .defaultSuccessUrl("/index")        // Redirect to /index after successful login
            )
    
            // Configure URL authorization rules
            .authorizeHttpRequests(auth -> auth
                // Allow public access to signup, login, and static resources
                .requestMatchers("/req/signup", "/req/login", "/css/**", "/js/**", "/images/**", "/vendor/**").permitAll()
                
                // Require authentication for all other application-specific URLs
                .requestMatchers(
                    "/index", 
                    "/myLots", 
                    "/myLot/{vineyardId}/lots",
                    "/lotInfo/{lotId}",
                    "/lotInfo/**",
                    "/myHarvests",
                    "/myVineyard", 
                    "/myVineyard/**",
                    "/myVineyard/delete/{vineyardId}",
                    "/myVineyard/delete/**",
                    "/lotInfo/{lotId}/actions",
                    "/lotInfo/{lotId}/weather",
                    "/lotInfo/{lotId}/actions/{actionId}"
                ).authenticated()
                
                .anyRequest().authenticated()
            )
    
            // Enable Basic Authentication for API clients
            .httpBasic(httpBasic -> {})
    
            // logout behavior
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/req/login")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
    
            .build();
    }
}