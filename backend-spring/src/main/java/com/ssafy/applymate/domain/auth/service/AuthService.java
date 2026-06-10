package com.ssafy.applymate.domain.auth.service;

import com.ssafy.applymate.domain.user.dto.request.UserCreateRequest;
import com.ssafy.applymate.domain.user.entity.User;

public interface AuthService {

	User signup(UserCreateRequest request);
	
}
