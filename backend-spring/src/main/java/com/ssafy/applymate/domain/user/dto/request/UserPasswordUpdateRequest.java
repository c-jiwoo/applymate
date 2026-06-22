package com.ssafy.applymate.domain.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class UserPasswordUpdateRequest {
	
    private String currentPassword;
    
    @Schema(description = "변경할 비밀번호", example = "newPassword1234")
    private String newPassword;
}
