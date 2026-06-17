package com.ssafy.applymate.domain.experience.dto.request;

import java.time.LocalDate;

import com.ssafy.applymate.domain.experience.entity.ExperienceType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "경험 등록/수정 요청")
public class ExperienceRequest {

    @NotBlank
    @Schema(description = "경험 제목", example = "SSAFY 관통 프로젝트")
    private String title;

    @Schema(description = "기관/회사/단체명", example = "SSAFY")
    private String organization;

    @NotNull
    @Schema(
            description = "경험 유형",
            example = "PROJECT",
            allowableValues = {"PROJECT", "INTERNSHIP", "ACTIVITY", "CLUB", "EDUCATION", "COMPETITION", "ETC"}
    )
    private ExperienceType experienceType;

    @Schema(description = "역할", example = "Backend Developer")
    private String role;

    @Schema(description = "시작일", example = "2026-06-01")
    private LocalDate startDate;

    @Schema(description = "종료일", example = "2026-07-31")
    private LocalDate endDate;

    @NotNull
    @Schema(description = "진행 중 여부", example = "true")
    private Boolean ongoing;

    @Schema(description = "경험 설명", example = "이력서와 자기소개서 작성을 지원하는 취업 관리 서비스를 개발했습니다.")
    private String description;

    @Schema(description = "성과", example = "JWT 인증, 경험 관리 API, 태그 기능을 구현했습니다.")
    private String achievement;

    @Schema(description = "사용 기술 스택", example = "Java, Spring Boot, MyBatis, MySQL")
    private String techStack;
}