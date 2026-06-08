package com.ssafy.applymate.domain.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class UserCreateRequest {
	
	@Schema(description = "로그인 아이디", example = "ssafy")
	private String loginId;

	@Schema(description = "이메일", example = "ssafy@ssafy.com")
	private String email;

	@Schema(description = "비밀번호", example = "1234")
	private String password;

	@Schema(description = "이름", example = "김싸피")
	private String name;

	@Schema(description = "전화번호", example = "010-1234-5678")
	private String phone;

	@Schema(description = "희망 직무", example = "백엔드")
	private String preferredJob;

	@Schema(description = "사용자 권한", example = "USER")
	private String role;
}