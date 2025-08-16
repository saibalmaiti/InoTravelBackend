package com.inohub.travel.common.config;


import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@OpenAPIDefinition(
        servers = {
                @Server(url = "/", description = "Default Server URL")
        }
)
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
                               \s
                                ## Overview
                                This API provides endpoints for hotel booking, partner management, user profiles,\s
                                analytics, and payment processing through Razorpay integration.
                               \s
                                ## Key Features
                                - **Hotel Management**: Search, book, and manage hotel rooms
                                - **Partner Portal**: Partner registration and hotel management
                                - **User Management**: User profiles and authentication
                                - **Analytics**: Hotel performance and booking analytics
                                - **Payment Processing**: Secure payment handling via Razorpay
                                - **Support System**: User query and support ticket management
                               \s
                                ## Authentication
                                Most endpoints require Bearer token authentication using JWT tokens.
                                Public endpoints are available for hotel search and user registration.
                               \s"""));
    }
}
