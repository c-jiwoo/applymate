package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "어학 점수 등록/수정 요청")
public class ResumeLanguageScoreRequest {

    @Schema(description = "언어", example = "영어")
    @NotBlank(message = "언어는 필수입니다.")
    @Size(max = 50, message = "언어는 50자 이하로 입력해주세요.")
    private String language;

    @Schema(description = "시험명", example = "TOEIC")
    @NotBlank(message = "시험명은 필수입니다.")
    @Size(max = 50, message = "시험명은 50자 이하로 입력해주세요.")
    private String testName;

    @Schema(description = "점수 또는 등급", example = "850")
    @NotBlank(message = "어학 점수는 필수입니다.")
    @Size(max = 50, message = "어학 점수는 50자 이하로 입력해주세요.")
    private String score;

    @Schema(description = "취득일", example = "2025-03-15")
    private LocalDate acquiredDate;

    @Schema(description = "만료일", example = "2027-03-15")
    private LocalDate expirationDate;

}
