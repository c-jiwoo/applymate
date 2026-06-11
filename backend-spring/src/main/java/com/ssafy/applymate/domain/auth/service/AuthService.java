package com.ssafy.applymate.domain.auth.service;

import com.ssafy.applymate.domain.auth.dto.request.AuthLoginRequest;
import com.ssafy.applymate.domain.auth.dto.request.AuthReissueRequest;
import com.ssafy.applymate.domain.auth.dto.response.AuthLoginResponse;
import com.ssafy.applymate.domain.auth.dto.response.AuthReissueResponse;
import com.ssafy.applymate.domain.user.dto.request.UserCreateRequest;
import com.ssafy.applymate.domain.user.entity.User;

public interface AuthService {

	User signup(UserCreateRequest request);
	AuthLoginResponse login(AuthLoginRequest request);
	void logout(Long userId);
	AuthReissueResponse reissue(AuthReissueRequest request);
}
