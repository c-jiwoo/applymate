package com.ssafy.applymate.global.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthCheckController {

    @Operation(summary = "서버 상태 확인")
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("message", "ApplyMate server is running");
    }
}