package com.example.hostel_management.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

@RestController
public class RootController {

    @GetMapping("/")
    public String home() {
        return "Hostel Management API is running. Try:\n" +
               "- /swagger-ui.html for Swagger UI\n" +
               "- /swagger-ui/index.html (alternative path)\n" +
               "- /v3/api-docs for OpenAPI JSON";
    }

    @GetMapping("/swagger")
    public RedirectView redirectToSwagger() {
        return new RedirectView("/swagger-ui.html");
    }
}

