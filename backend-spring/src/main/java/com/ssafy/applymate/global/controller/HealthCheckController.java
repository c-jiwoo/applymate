package com.ssafy.applymate.global.controller;

import com.ssafy.applymate.global.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthCheckController {

    @Operation(summary = "서버 상태 확인")
    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.success("ApplyMate server is running");
    }
}