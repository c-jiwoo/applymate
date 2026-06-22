package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "수상 등록/수정 요청")
public class ResumeAwardRequest {

    @Schema(description = "수상명", example = "교내 해커톤 동상")
    @NotBlank(message = "수상명은 필수입니다.")
    @Size(max = 150, message = "수상명은 150자 이하로 입력해주세요.")
    private String name;

    @Schema(description = "주최 기관", example = "한국대학교")
    @Size(max = 100, message = "주최 기관은 100자 이하로 입력해주세요.")
    private String organization;

    @Schema(description = "수상일", example = "2025-11-15")
    private LocalDate awardDate;

    @Schema(description = "수상 설명", example = "OOO 서비스를 개발하여 수상했습니다.")
    private String description;

}
