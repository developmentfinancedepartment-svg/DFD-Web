package com.logic.springjwt;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@Profile("development")
public class CorsDevelopmentConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {

            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins(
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
                        )
                        .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD")
                        .allowedHeaders("*")
                        .exposedHeaders("Set-Cookie", "Authorization", "Retry-After", "Access-Control-Allow-Origin", "Access-Control-Allow-Credentials")
                        .allowCredentials(true)
                        .maxAge(3600);
            }
        };
    }
}
