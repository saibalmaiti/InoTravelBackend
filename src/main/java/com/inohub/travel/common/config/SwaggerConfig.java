package com.inohub.travel.common.config;


import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Inohub Travel API")
                        .version("1.0.0")
                        .description("""
                                Comprehensive API documentation for Ino-Hub Travel Backend System.
                                
                                ## Overview
                                This API provides endpoints for hotel booking, partner management, user profiles, 
                                analytics, and payment processing through Razorpay integration.
                                
                                ## Key Features
                                - **Hotel Management**: Search, book, and manage hotel rooms
                                - **Partner Portal**: Partner registration and hotel management
                                - **User Management**: User profiles and authentication
                                - **Analytics**: Hotel performance and booking analytics
                                - **Payment Processing**: Secure payment handling via Razorpay
                                - **Support System**: User query and support ticket management
                                
                                ## Authentication
                                Most endpoints require Bearer token authentication using JWT tokens.
                                Public endpoints are available for hotel search and user registration.
                                """))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server"),
                        new Server()
                                .url("https://api.inohub.com")
                                .description("Production Server")
                ));
    }
}
