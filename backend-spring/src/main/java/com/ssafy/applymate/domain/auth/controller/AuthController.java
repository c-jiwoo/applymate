package com.ssafy.applymate.domain.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.applymate.domain.auth.dto.request.AuthLoginRequest;
import com.ssafy.applymate.domain.auth.dto.response.AuthLoginResponse;
import com.ssafy.applymate.domain.auth.service.AuthService;
import com.ssafy.applymate.domain.user.dto.request.UserCreateRequest;
import com.ssafy.applymate.domain.user.dto.response.UserResponse;
import com.ssafy.applymate.domain.user.entity.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Auth", description = "인증 API")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
	
	private final AuthService authService;
	
	@Operation(summary = "회원가입")
	@ApiResponses({
	    @ApiResponse(responseCode = "201", description = "사용자 생성 성공"),
	    @ApiResponse(responseCode = "400", description = "사용자 생성 실패")
	})
	@PostMapping("/signup")
    public ResponseEntity<UserResponse> signup(@RequestBody UserCreateRequest request) {
        User user = authService.signup(request);

        return ResponseEntity
        		.status(HttpStatus.CREATED)
        		.body(UserResponse.from(user));
    }
	
	@Operation(summary = "로그인")
	@PostMapping("/login")
	public ResponseEntity<AuthLoginResponse> login(@RequestBody AuthLoginRequest request) {
		AuthLoginResponse response = authService.login(request);
	    return ResponseEntity.ok(response);
	}
	
}
