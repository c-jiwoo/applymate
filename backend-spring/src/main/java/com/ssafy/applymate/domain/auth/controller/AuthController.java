package com.ssafy.applymate.domain.auth.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.applymate.domain.auth.dto.request.AuthLoginRequest;
import com.ssafy.applymate.domain.auth.dto.response.AuthLoginResponse;
import com.ssafy.applymate.domain.auth.dto.response.AuthReissueResponse;
import com.ssafy.applymate.domain.auth.dto.response.AuthTokenResult;
import com.ssafy.applymate.domain.auth.service.AuthService;
import com.ssafy.applymate.domain.user.dto.request.UserCreateRequest;
import com.ssafy.applymate.domain.user.dto.response.UserResponse;
import com.ssafy.applymate.domain.user.entity.User;
import com.ssafy.applymate.global.security.CustomUserDetails;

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
	@Value("${jwt.refresh-token-expiration}")
	private long refreshTokenExpiration;
	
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
		AuthTokenResult tokenResult = authService.login(request);
		ResponseCookie refreshTokenCookie = createRefreshTokenCookie(tokenResult.getRefreshToken());

        AuthLoginResponse body = AuthLoginResponse.builder()
                .accessToken(tokenResult.getAccessToken())
                .tokenType(tokenResult.getTokenType())
                .role(tokenResult.getRole())
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString())
                .body(body);
	}
	
	@Operation(summary = "로그아웃")
	@PostMapping("/logout")
	public ResponseEntity<Void> logout(@AuthenticationPrincipal CustomUserDetails userDetails) {
		if (userDetails != null) {
			authService.logout(userDetails.getUserId());
		}
		
		ResponseCookie expiredCookie = expireRefreshTokenCookie();
	    
		return ResponseEntity.noContent()
	    		.header(HttpHeaders.SET_COOKIE, expiredCookie.toString())
	    		.build();
	}
	
	@Operation(summary = "토큰 재발급")
	@PostMapping("/reissue")
	public ResponseEntity<AuthReissueResponse> reissue(
	        @CookieValue(value = "refreshToken", required = false) String cookieRefreshToken
	) {
	    return ResponseEntity.ok(authService.reissue(cookieRefreshToken));
	}
	
	private ResponseCookie createRefreshTokenCookie(String refreshToken) {
	    return ResponseCookie.from("refreshToken", refreshToken)
	            .httpOnly(true)
	            .secure(false) // HTTPS 배포 시 true
	            .sameSite("Lax")
	            .path("/auth")
	            .maxAge(refreshTokenExpiration / 1000)
	            .build();
	}

	private ResponseCookie expireRefreshTokenCookie() {
	    return ResponseCookie.from("refreshToken", "")
	            .httpOnly(true)
	            .secure(false)
	            .sameSite("Lax")
	            .path("/auth")
	            .maxAge(0)
	            .build();
	}
	
}
