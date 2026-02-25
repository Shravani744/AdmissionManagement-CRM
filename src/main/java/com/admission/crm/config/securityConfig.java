package com.admission.crm.config;  // ✅ Config package matches project structure

import com.admission.crm.service.UserDetailsServiceImpl;  // ✅ Correct package path
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor  // ✅ Lombok: Generates constructor for final fields
class SecurityConfig {  // ✅ Must be 'public class' for Spring component scanning

    private final UserDetailsServiceImpl userDetailsService;  // ✅ Constructor injection (final)

    /**
     * Password encoder bean for BCrypt hashing
     * Used by DaoAuthenticationProvider and registration logic
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Authentication provider configuration
     * Links UserDetailsService with PasswordEncoder
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {  // ✅ Fixed: Removed incorrect generic <T>
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);  // ✅ Fixed: Was .equals() - wrong method!
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Authentication manager bean for programmatic authentication
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * Security filter chain: defines URL access rules, login/logout behavior
     * PDF Section 3: User Roles (Admin, Officer, Management)
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // ⚠️ CSRF disabled for simplicity - ENABLE in production with proper token handling
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth
                        // ==================== PUBLIC ENDPOINTS ====================
                        .requestMatchers(
                                "/", "/home", "/about", "/contact",
                                "/register", "/login-form", "/login",
                                "/h2-console/**", "/h2-console"
                        ).permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()

                        // ==================== ROLE-BASED ACCESS (PDF Section 3) ====================

                        // Admin only: Master setup, quota configuration
                        .requestMatchers("/admin/**").hasRole("ADMIN")  // Checks for ROLE_ADMIN

                        // Officer + Admin: Applicant management, seat allocation, confirmation
                        .requestMatchers("/officer/**").hasAnyRole("ADMIN", "OFFICER")  // Checks ROLE_ADMIN or ROLE_OFFICER

                        // Management + Officer + Admin: Dashboard view-only
                        .requestMatchers("/management/**", "/dashboard").hasAnyRole("ADMIN", "OFFICER", "MANAGEMENT")

                        // ==================== DEFAULT: AUTHENTICATED ONLY ====================
                        .anyRequest().authenticated()
                )

                // ==================== AUTHENTICATION CONFIG ====================
                .authenticationProvider(authenticationProvider())

                .formLogin(form -> form
                        .loginPage("/login-form")           // Custom login page URL
                        .loginProcessingUrl("/login")        // URL that processes login form submission
                        .defaultSuccessUrl("/dashboard", true)  // Redirect after successful login (true = always redirect)
                        .failureUrl("/login-form?error=true")   // Redirect after failed login
                        .permitAll()
                )

                // ==================== LOGOUT CONFIG ====================
                .logout(logout -> logout
                        .logoutUrl("/logout")                    // URL that triggers logout
                        .logoutSuccessUrl("/login-form?logout=true")  // Redirect after logout
                        .invalidateHttpSession(true)             // Clear session
                        .deleteCookies("JSESSIONID")             // Clear session cookie
                        .permitAll()
                )

                // ==================== H2 CONSOLE ACCESS ====================
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())  // ✅ Safer than disable(): allows H2 console in same origin
                );

        return http.build();
    }
}