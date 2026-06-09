package com.ssafy.applymate.domain.resume.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "보유 기술 등록/수정 요청")
public class ResumeUserSkillRequest {

    @Schema(description = "기술 ID", example = "1")
    private Long skillId;

    @Schema(description = "숙련도", example = "중")
    private String level;
}
