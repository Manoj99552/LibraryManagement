package com.library.management.config;

import com.library.management.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * =====================================================================
 * SecurityConfig - THE SECURITY GUARD OF OUR APPLICATION
 * =====================================================================
 *
 * This class configures Spring Security - it defines:
 * 1. WHICH endpoints require authentication (login)
 * 2. WHICH roles can access which endpoints
 * 3. HOW passwords are encrypted
 * 4. WHAT type of authentication we use (HTTP Basic Auth)
 *
 * @Configuration: Tells Spring "this class contains bean definitions"
 * @EnableWebSecurity: Activates Spring Security for our web application
 *
 *                     WHAT IS HTTP BASIC AUTH?
 *                     It's the simplest form of authentication:
 *                     1. Client sends: Authorization: Basic
 *                     base64(username:password)
 *                     2. Server decodes it, checks the database, and
 *                     allows/denies
 *
 *                     In Postman: Go to "Authorization" tab → Select "Basic
 *                     Auth" → Enter username & password
 *
 *                     REAL-LIFE ANALOGY:
 *                     THIS CLASS = The rule book for the security guard at the
 *                     library entrance.
 *
 *                     Rule 1: "If someone is at the registration desk
 *                     (/api/auth/**), let them in without a card."
 *                     Rule 2: "If someone wants to add new books (/api/books
 *                     POST), they must be a LIBRARIAN."
 *                     Rule 3: "If someone wants to borrow/return books
 *                     (/api/transactions/**), they must be a MEMBER."
 *                     Rule 4: "For anything else, just check if they have a
 *                     valid library card (logged in)."
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * SecurityFilterChain defines ALL the security rules for our application.
     *
     * Think of it as a series of IF-THEN rules:
     * IF the request matches this pattern → THEN apply this rule
     *
     * @param http the HttpSecurity builder
     * @return the configured SecurityFilterChain
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF (Cross-Site Request Forgery) Protection
                // We disable it because we're building a REST API (not a web form).
                // CSRF is needed for web forms but NOT for REST APIs tested with Postman.
                .csrf(csrf -> csrf.disable())

                // AUTHORIZATION RULES
                // These rules are checked IN ORDER, top to bottom.
                .authorizeHttpRequests(auth -> auth

                        // RULE 1: Registration endpoint - OPEN TO EVERYONE (no login needed)
                        // Anyone can create a new account.
                        .requestMatchers("/api/auth/**").permitAll()

                        // RULE 2: H2 Console - OPEN (only useful in H2 profile for testing)
                        .requestMatchers("/h2-console/**").permitAll()

                        // RULE 3: Adding books (POST /api/books) - ONLY LIBRARIAN
                        // Only librarians can add new books to the library.
                        .requestMatchers(HttpMethod.POST, "/api/books").hasRole("LIBRARIAN")

                        // RULE 4: Transaction endpoints - ONLY MEMBER
                        // Only members can checkout, checkin, or reserve books.
                        .requestMatchers("/api/transactions/**").hasRole("MEMBER")

                        // RULE 5: Everything else - Must be logged in (any role)
                        // Browsing books, searching, etc. requires login but any role works.
                        .anyRequest().authenticated())

                // AUTHENTICATION METHOD: HTTP Basic Auth
                // This tells Spring Security to use Basic Auth.
                // Client sends: Authorization: Basic base64(username:password)
                .httpBasic(Customizer.withDefaults())

                // Allow H2 console to be displayed in frames (needed for H2 web console)
                .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }

    /**
     * PASSWORD ENCODER BEAN
     * =======================
     * BCryptPasswordEncoder is a one-way hash function:
     * "password123" →
     * "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"
     *
     * One-way means: You CANNOT convert the hash back to "password123".
     * During login, BCrypt hashes the input password and compares hashes.
     *
     * Why BCrypt?
     * - Industry standard
     * - Automatically adds "salt" (random data) to prevent rainbow table attacks
     * - Configurable strength (higher = more secure but slower)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AUTHENTICATION MANAGER BEAN
     * ==============================
     * The AuthenticationManager handles the login process.
     * Spring Security uses it internally to verify credentials.
     * We expose it as a bean so other parts of the app can use it if needed.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
