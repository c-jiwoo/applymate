package com.ssafy.applymate.domain.resume.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "보유 기술 등록/수정 요청")
public class ResumeUserSkillRequest {

    @Schema(description = "기술 ID", example = "1")
    @Positive(message = "기술 ID는 양수여야 합니다.")
    private Long skillId;

    @Schema(description = "숙련도", example = "중")
    @Size(max = 30, message = "숙련도는 30자 이하로 입력해주세요.")
    private String level;
}
