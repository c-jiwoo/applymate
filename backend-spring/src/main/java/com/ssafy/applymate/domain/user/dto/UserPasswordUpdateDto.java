package com.ssafy.applymate.domain.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class UserPasswordUpdateDto {
	
    @Schema(description = "변경할 비밀번호", example = "newPassword1234")
    private String password;
}
