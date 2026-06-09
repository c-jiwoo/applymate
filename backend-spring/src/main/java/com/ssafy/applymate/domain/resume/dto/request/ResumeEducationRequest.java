package com.ssafy.applymate.domain.resume.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "학력 등록/수정 요청")
public class ResumeEducationRequest {

    @Schema(description = "학교명", example = "한국대학교")
    private String schoolName;

    @Schema(description = "전공", example = "컴퓨터공학과")
    private String major;

    @Schema(description = "학위", example = "학사")
    private String degree;

    @Schema(description = "입학일", example = "2020-03-02")
    private LocalDate admissionDate;

    @Schema(description = "졸업일", example = "2024-02-20")
    private LocalDate graduationDate;

    @Schema(description = "상태", example = "졸업")
    private String status;

    @Schema(description = "학점", example = "4.25")
    private BigDecimal gpa;

    @Schema(description = "만점 학점", example = "4.50")
    private BigDecimal maxGpa;

}