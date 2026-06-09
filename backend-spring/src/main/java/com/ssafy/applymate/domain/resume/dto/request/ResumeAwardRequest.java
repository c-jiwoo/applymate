package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "수상 등록/수정 요청")
public class ResumeAwardRequest {

    @Schema(description = "수상명", example = "교내 해커톤 동상")
    private String name;

    @Schema(description = "주최 기관", example = "한국대학교")
    private String organization;

    @Schema(description = "수상일", example = "2025-11-15")
    private LocalDate awardDate;

    @Schema(description = "수상 설명", example = "OOO 서비스를 개발하여 수상했습니다.")
    private String description;

}