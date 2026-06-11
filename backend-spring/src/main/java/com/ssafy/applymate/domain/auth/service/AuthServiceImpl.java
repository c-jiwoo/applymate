package com.ssafy.applymate.domain.auth.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ssafy.applymate.domain.auth.dto.request.AuthLoginRequest;
import com.ssafy.applymate.domain.auth.dto.request.AuthReissueRequest;
import com.ssafy.applymate.domain.auth.dto.response.AuthLoginResponse;
import com.ssafy.applymate.domain.auth.dto.response.AuthReissueResponse;
import com.ssafy.applymate.domain.auth.entity.RefreshToken;
import com.ssafy.applymate.domain.auth.mapper.RefreshTokenMapper;
import com.ssafy.applymate.domain.user.dto.request.UserCreateRequest;
import com.ssafy.applymate.domain.user.entity.User;
import com.ssafy.applymate.domain.user.service.UserService;
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;
import com.ssafy.applymate.global.security.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenMapper refreshTokenMapper;

    public User signup(UserCreateRequest request) {
        if (userService.existsByLoginId(request.getLoginId())) {
            throw new ApplyMateException(ErrorCode.DUPLICATE_LOGIN_ID);
        }

        if (userService.existsByEmail(request.getEmail())) {
            throw new ApplyMateException(ErrorCode.DUPLICATE_EMAIL);
        }

        User user = new User();
        user.setLoginId(request.getLoginId());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        user.setPreferredJob(request.getPreferredJob());
        user.setRole(request.getRole() == null ? "USER" : request.getRole());

        int cnt = userService.addUser(user);

        if (cnt == 0) {
            throw new ApplyMateException(ErrorCode.SIGNUP_FAILED);
        }

        return user;
    }

	@Override
	public AuthLoginResponse login(AuthLoginRequest request) {
	    User user = userService.findByLoginId(request.getLoginId());

	    if (user == null) {
	        throw new ApplyMateException(ErrorCode.INVALID_LOGIN);
	    }
	    
	    if (!"ACTIVE".equals(user.getStatus())) {
	        throw new ApplyMateException(ErrorCode.INVALID_LOGIN);
	    }

	    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
	        throw new ApplyMateException(ErrorCode.INVALID_LOGIN);
	    }

	    // 토큰 발급
	    String accessToken = jwtUtil.generateAccessToken(user.getUserId(), user.getRole());
	    String refreshToken = jwtUtil.generateRefreshToken(user.getUserId());

	    Date expiration = jwtUtil.getExpiration(refreshToken);
	    LocalDateTime expiredAt = expiration.toInstant()
	            .atZone(ZoneId.systemDefault())
	            .toLocalDateTime();
	    
	    RefreshToken token = new RefreshToken();
	    token.setUserId(user.getUserId());
	    token.setRefreshToken(refreshToken);
	    token.setExpiredAt(expiredAt);
	    // 토큰 저장
	    refreshTokenMapper.insertRefreshToken(token);
	    
	    return AuthLoginResponse.builder()
	            .accessToken(accessToken)
	            .refreshToken(refreshToken)
	            .tokenType("Bearer")
	            .role(user.getRole())
	            .build();
	}

	@Override
	public void logout(Long userId) {
		refreshTokenMapper.deleteByUserId(userId);
	}

	@Override
	public AuthReissueResponse reissue(AuthReissueRequest request) {
	    String refreshToken = request.getRefreshToken();

	    if (refreshToken == null || refreshToken.isBlank()) {
	        throw new ApplyMateException(ErrorCode.INVALID_TOKEN);
	    }

	    if (!jwtUtil.isValid(refreshToken)) {
	        throw new ApplyMateException(ErrorCode.INVALID_TOKEN);
	    }

	    RefreshToken savedToken = refreshTokenMapper.selectByRefreshToken(refreshToken);

	    if (savedToken == null) {
	        throw new ApplyMateException(ErrorCode.INVALID_TOKEN);
	    }

	    User user = userService.findUserById(savedToken.getUserId());

	    if (user == null || !"ACTIVE".equals(user.getStatus())) {
	        throw new ApplyMateException(ErrorCode.INVALID_TOKEN);
	    }

	    String newAccessToken = jwtUtil.generateAccessToken(user.getUserId(), user.getRole());

	    return AuthReissueResponse.builder()
	            .accessToken(newAccessToken)
	            .tokenType("Bearer")
	            .build();
	}
	
}