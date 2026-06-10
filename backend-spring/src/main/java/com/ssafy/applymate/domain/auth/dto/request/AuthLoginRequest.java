package com.ssafy.applymate.domain.auth.dto.request;

import lombok.Getter;

@Getter
public class AuthLoginRequest {

	private String loginId;
	private String password;
	
}
