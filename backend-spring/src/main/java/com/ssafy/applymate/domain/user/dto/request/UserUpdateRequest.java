package com.ssafy.applymate.domain.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class UserUpdateRequest {
	
	@Schema(description = "이메일", example = "new@ssafy.com")
    private String email;
	
	@Schema(description = "이름", example = "이싸피")
    private String name;
	
	@Schema(description = "전화번호", example = "010-1111-2222")
    private String phone;
	
	@Schema(description = "희망 직무", example = "프론트엔드")
    private String preferredJob;
}
