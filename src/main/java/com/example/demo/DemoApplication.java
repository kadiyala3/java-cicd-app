package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@SpringBootApplication
@RestController
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @GetMapping("/")
    public Map<String, String> home() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Java CI/CD Application is Running!");
        response.put("version", "1.0.0");
        response.put("timestamp", LocalDateTime.now().toString());
        return response;
    }

    @GetMapping("/hello")
    public Map<String, String> hello() {
        Map<String, String> response = new HashMap<>();
        response.put("greeting", "Hello from Kubernetes!");
        response.put("status", "healthy");
        return response;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "java-cicd-app");
        return response;
    }

    @GetMapping("/api/info")
    public Map<String, Object> info() {
        Map<String, Object> response = new HashMap<>();
        response.put("app", "java-cicd-app");
        response.put("version", "1.0.0");
        response.put("environment", System.getenv().getOrDefault("ENV", "development"));
        response.put("javaVersion", System.getProperty("java.version"));
        response.put("endpoints", List.of("/", "/hello", "/health", "/api/info"));
        return response;
    }

    @PostMapping("/api/echo")
    public Map<String, Object> echo(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        response.put("echo", body);
        response.put("timestamp", LocalDateTime.now().toString());
        return response;
    }
}
