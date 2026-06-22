package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "교육 이수 등록/수정 요청")
public class ResumeTrainingRequest {

    @Schema(description = "교육기관", example = "SSAFY")
    @Size(max = 100, message = "교육기관은 100자 이하로 입력해주세요.")
    private String institution;

    @Schema(description = "교육명 또는 과정명", example = "삼성 청년 SW·AI 아카데미")
    @NotBlank(message = "교육명은 필수입니다.")
    @Size(max = 150, message = "교육명은 150자 이하로 입력해주세요.")
    private String name;

    @Schema(description = "시작일", example = "2026-01-01")
    private LocalDate startDate;

    @Schema(description = "종료일", example = "2026-12-31")
    private LocalDate endDate;

    @Schema(description = "교육 설명", example = "Java, Spring Boot, Vue 기반 웹 개발 과정을 이수했습니다.")
    private String description;

}
