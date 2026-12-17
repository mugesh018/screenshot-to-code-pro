package com.screenshot2code.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;

@RestController
public class HealthController {
    @GetMapping("/api/health")
    public Health health(){ return new Health("UP", Instant.now()); }
    public record Health(String status, Instant timestamp) {}
}
