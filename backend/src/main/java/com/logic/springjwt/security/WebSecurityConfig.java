package com.logic.springjwt.security;

import com.logic.springjwt.security.jwt.AuthEntryPointJwt;
import com.logic.springjwt.security.jwt.AuthTokenFilter;
import com.logic.springjwt.security.services.UserDetailsServiceImpl;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    private final AuthEntryPointJwt unauthorizedHandler;

    public WebSecurityConfig(UserDetailsServiceImpl userDetailsService, AuthEntryPointJwt unauthorizedHandler) {
        this.userDetailsService = userDetailsService;
        this.unauthorizedHandler = unauthorizedHandler;
    }

    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Restrict allowed origins strictly to production domain and local development
        configuration.setAllowedOrigins(List.of(
                "http://localhost:5174",
                "http://127.0.0.1:5174",
                "http://localhost:5173",
                "http://127.0.0.1:5173",
                "http://localhost:5175",
                "http://127.0.0.1:5175",
                "http://localhost:8080",
                "http://127.0.0.1:8080",
                "http://localhost:3000",
                "http://127.0.0.1:3000",
                "http://localhost:4173",
                "http://127.0.0.1:4173",
                "http://localhost",
                "http://127.0.0.1",
                "https://dfd.treasury.gov.lk",
                "http://dfd.treasury.gov.lk",
                "https://www.dfd.treasury.gov.lk",
                "http://www.dfd.treasury.gov.lk"
        ));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Set-Cookie", "Authorization", "Retry-After", "Access-Control-Allow-Origin", "Access-Control-Allow-Credentials"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .headers(headers -> {
                // Government security standards: Clickjacking protection
                headers.frameOptions(frame -> frame.deny());
                // MIME type sniffing prevention
                headers.contentTypeOptions(contentType -> {});
                // Referrer-Policy: strict-origin-when-cross-origin
                headers.referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN));
                // Strict Permissions-Policy
                headers.permissionsPolicy(permissions -> permissions.policy("geolocation=(), microphone=(), camera=(), payment=()"));
                // Content-Security-Policy
                headers.contentSecurityPolicy(csp -> csp.policyDirectives(
                    "default-src 'self'; " +
                    "script-src 'self'; " +
                    "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; " +
                    "font-src 'self' https://fonts.gstatic.com data:; " +
                    "img-src 'self' data: blob: https:; " +
                    "connect-src 'self' https://dfd.treasury.gov.lk http://dfd.treasury.gov.lk http://localhost:8096 http://localhost:5173 http://localhost:5174 http://localhost:8080 http://localhost:3000 http://localhost:4173 http://127.0.0.1:*; " +
                    "frame-ancestors 'none'; " +
                    "object-src 'none'; " +
                    "base-uri 'self'; " +
                    "form-action 'self';"
                ));
            })
            .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth ->
                auth
                    // 1. Explicitly permit all preflight OPTIONS requests across all routes
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                    // 2. Authentication endpoints
                    .requestMatchers(HttpMethod.GET, "/api/auth/verify-email", "/api/v1/auth/verify-email").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/auth/me", "/api/v1/auth/me").authenticated()
                    .requestMatchers(HttpMethod.POST, "/api/auth/change-initial-password", "/api/v1/auth/change-initial-password").authenticated()
                    .requestMatchers(HttpMethod.POST,
                            "/api/auth/login", "/api/v1/auth/login",
                            "/api/auth/refresh", "/api/v1/auth/refresh",
                            "/api/auth/refreshtoken", "/api/v1/auth/refreshtoken",
                            "/api/auth/logout", "/api/v1/auth/logout",
                            "/api/auth/register", "/api/v1/auth/register",
                            "/api/auth/forgot-password", "/api/v1/auth/forgot-password",
                            "/api/auth/reset-password", "/api/v1/auth/reset-password"
                    ).permitAll()

                    // 3. Swagger / OpenAPI documentation
                    .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                    // 4. Static uploaded assets (GET only)
                    .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll()

                    // 5. Actuator health & info
                    .requestMatchers("/actuator/info", "/actuator/health").permitAll()

                    // 6. Public portal GET endpoints
                    .requestMatchers(HttpMethod.GET,
                            "/api/public/**",
                            "/api/public/home-stats",
                            "/api/home-stats",
                            "/api/settings",
                            "/api/settings/**",
                            "/api/v1/settings/**",
                            "/api/calendar/**",
                            "/api/schemes/public",
                            "/api/schemes/public/**",
                            "/api/v1/services/public",
                            "/api/v1/services/public/**",
                            "/api/news/public",
                            "/api/news/public/**",
                            "/api/publications",
                            "/api/publications/**",
                            "/api/v1/publications/**",
                            "/api/gallery",
                            "/api/gallery/**",
                            "/api/v1/gallery/**",
                            "/api/v1/field-visits/**",
                            "/api/team",
                            "/api/team/**",
                            "/api/v1/team/**",
                            "/api/v1/team-members/**"
                    ).permitAll()

                    // 7. Super Admin only endpoints: User Management, Audit Logs & SuperAdmin routes
                    .requestMatchers(
                            "/api/superadmin/**",
                            "/api/admin/users/**",
                            "/api/v1/admin/users/**",
                            "/api/admin/audit-logs/**",
                            "/api/v1/admin/audit-logs/**"
                    ).hasRole("SUPER_ADMIN")

                    // 7b. Auto-translation helper for all authenticated CMS users
                    .requestMatchers(HttpMethod.POST, "/api/admin/translate", "/api/v1/admin/translate")
                            .hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR", "MEDIA_OFFICER")

                    // 8. Homepage Key Metrics, Site Settings & general Admin controller endpoints
                    .requestMatchers("/api/admin/**", "/api/v1/admin/**").hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN")

                    // 9. Granular DELETE protection: strictly SUPER_ADMIN and CONTENT_ADMIN (never CONTENT_EDITOR or MEDIA_OFFICER)
                    .requestMatchers(HttpMethod.DELETE, "/api/v1/**", "/api/schemes/**", "/api/news/**", "/api/publications/**", "/api/gallery/**", "/api/team/**")
                            .hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN")

                    // 10. Our Team write endpoints: strictly SUPER_ADMIN and CONTENT_ADMIN
                    .requestMatchers(HttpMethod.POST, "/api/v1/team-members/**", "/api/team/**", "/api/v1/team/**").hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/v1/team-members/**", "/api/team/**", "/api/v1/team/**").hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN")
                    .requestMatchers(HttpMethod.PATCH, "/api/v1/team-members/**", "/api/team/**", "/api/v1/team/**").hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN")

                    // 11. Publications, Schemes & Field Visits write endpoints: SUPER_ADMIN, CONTENT_ADMIN, CONTENT_EDITOR
                    .requestMatchers(HttpMethod.POST, "/api/v1/publications/**", "/api/publications/**", "/api/v1/services/**", "/api/schemes/**", "/api/v1/field-visits/**")
                            .hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR")
                    .requestMatchers(HttpMethod.PUT, "/api/v1/publications/**", "/api/publications/**", "/api/v1/services/**", "/api/schemes/**", "/api/v1/field-visits/**")
                            .hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR")
                    .requestMatchers(HttpMethod.PATCH, "/api/v1/publications/**", "/api/publications/**", "/api/v1/services/**", "/api/schemes/**", "/api/v1/field-visits/**")
                            .hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR")

                    // 12. Gallery & News write endpoints: all 4 CMS roles
                    .requestMatchers(HttpMethod.POST, "/api/v1/gallery/**", "/api/gallery/**", "/api/news/**")
                            .hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR", "MEDIA_OFFICER")
                    .requestMatchers(HttpMethod.PUT, "/api/v1/gallery/**", "/api/gallery/**", "/api/news/**")
                            .hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR", "MEDIA_OFFICER")
                    .requestMatchers(HttpMethod.PATCH, "/api/v1/gallery/**", "/api/gallery/**", "/api/news/**")
                            .hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR", "MEDIA_OFFICER")

                    // 13. Any remaining /api/v1/** write endpoints fallback
                    .requestMatchers(HttpMethod.POST, "/api/v1/**").hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR")
                    .requestMatchers(HttpMethod.PUT, "/api/v1/**").hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR")
                    .requestMatchers(HttpMethod.PATCH, "/api/v1/**").hasAnyRole("SUPER_ADMIN", "CONTENT_ADMIN", "CONTENT_EDITOR")

                    // 14. Any other request must be authenticated
                    .anyRequest().authenticated()
            );

        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("bearer-jwt",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .in(SecurityScheme.In.HEADER)
                                        .name("Authorization")))
                .info(new io.swagger.v3.oas.models.info.Info().title("API").version("1.0.0"))
                .addSecurityItem(new SecurityRequirement().addList("bearer-jwt"));
    }

}
