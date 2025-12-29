package com.example.userprofiling.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class HomeController {
    
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User Profiling Application API");
        response.put("version", "1.0.0");
        response.put("endpoints", Map.of(
            "users", "/api/users",
            "products", "/api/products",
            "profiles", "/api/profiles"
        ));
        return ResponseEntity.ok(response);
    }
}

