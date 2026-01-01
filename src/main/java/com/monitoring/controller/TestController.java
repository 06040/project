package com.monitoring.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {
    
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminOnly() {
        return "This endpoint is accessible only to ADMIN users";
    }
    
    @GetMapping("/user")
    @PreAuthorize("hasRole('USER')")
    public String userOnly() {
        return "This endpoint is accessible to USER and ADMIN users";
    }
    
    @GetMapping("/public")
    public String publicEndpoint() {
        return "This endpoint is accessible to everyone";
    }
}
