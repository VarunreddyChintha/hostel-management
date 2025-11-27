package com.example.hostel_management.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Hostel Management API",
                version = "1.0.0",
                description = "API documentation for hostel rooms, students and allocations.",
                contact = @Contact(name = "Hostel Admin", email = "admin@example.com"),
                license = @License(name = "MIT License")
        )
)
public class OpenApiConfig {
}

