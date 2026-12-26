package com.servicedesk.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class HomeController {
    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of("application", "ServiceDesk", "status", "running",
                "description", "IT support ticket management REST API",
                "endpoints", Map.of("tickets", "/api/tickets", "summary", "/api/tickets/summary",
                        "health", "/api/health"));
    }

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
