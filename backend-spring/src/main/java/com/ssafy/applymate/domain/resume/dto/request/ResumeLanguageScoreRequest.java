package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "어학 점수 등록/수정 요청")
public class ResumeLanguageScoreRequest {

    @Schema(description = "언어", example = "영어")
    private String language;

    @Schema(description = "시험명", example = "TOEIC")
    private String testName;

    @Schema(description = "점수 또는 등급", example = "850")
    private String score;

    @Schema(description = "취득일", example = "2025-03-15")
    private LocalDate acquiredDate;

    @Schema(description = "만료일", example = "2027-03-15")
    private LocalDate expirationDate;

}