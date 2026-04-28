package com.user.management.config;

import com.user.management.security.JwtAccessDeniedHandler;
import com.user.management.security.JwtAuthEntryPoint;
import com.user.management.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Central Spring Security configuration.
 *
 * Route access rules:
 * ┌──────────────────────────────────────┬────────────────────────────────────┐
 * │ Endpoint                             │ Allowed roles                      │
 * ├──────────────────────────────────────┼────────────────────────────────────┤
 * │ POST /api/auth/**                    │ PUBLIC (login / register)          │
 * │ GET  /api/users/me                   │ Any authenticated user             │
 * │ PUT  /api/users/me                   │ Any authenticated user (own data)  │
 * │ GET  /api/users                      │ ADMIN                              │
 * │ GET  /api/users/{id}                 │ ADMIN                              │
 * │ POST /api/users                      │ ADMIN                              │
 * │ PUT  /api/users/{id}                 │ ADMIN                              │
 * │ DELETE /api/users/{id}               │ ADMIN                              │
 * │ GET  /api/users/role/{role}           │ ADMIN                              │
 * │ POST /api/users/{id}/lock            │ ADMIN                              │
 * │ POST /api/users/{id}/unlock          │ ADMIN                              │
 * │ GET  /api/admin/**                   │ ADMIN                              │
 * │ GET  /api/owner/**                   │ ADMIN, OWNER                       │
 * │ GET  /api/tenant/**                  │ ADMIN, OWNER, TENANT               │
 * └──────────────────────────────────────┴────────────────────────────────────┘
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity          // enables @PreAuthorize / @PostAuthorize on methods
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;
    private final JwtAuthEntryPoint authEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF – not needed for stateless JWT APIs
            .csrf(AbstractHttpConfigurer::disable)

            // CORS is handled by CorsConfig
            .cors(cors -> {})

            // Stateless session – no HttpSession
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Custom 401 / 403 responses
            .exceptionHandling(ex -> ex
                    .authenticationEntryPoint(authEntryPoint)
                    .accessDeniedHandler(accessDeniedHandler))

            // Route authorization rules
            .authorizeHttpRequests(auth -> auth

                // --- Public ---
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/register").permitAll()

                // --- Own profile ---
                .requestMatchers(HttpMethod.GET,  "/api/users/me").authenticated()
                .requestMatchers(HttpMethod.PUT,  "/api/users/me").authenticated()

                // --- ADMIN-only user management ---
                .requestMatchers(HttpMethod.GET,    "/api/users",              "/api/users/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST,   "/api/users").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/api/users/{id}").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")

                // --- Role-scoped demo endpoints ---
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/owner/**").hasAnyRole("ADMIN", "OWNER")
                .requestMatchers("/api/tenant/**").hasAnyRole("ADMIN", "OWNER", "TENANT")

                // --- Everything else requires authentication ---
                .anyRequest().authenticated()
            )

            // Plug the JWT filter before the username/password filter
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
