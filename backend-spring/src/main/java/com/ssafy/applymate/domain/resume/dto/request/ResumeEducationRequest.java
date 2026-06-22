package com.ssafy.applymate.domain.resume.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "학력 등록/수정 요청")
public class ResumeEducationRequest {

    @Schema(description = "학교명", example = "한국대학교")
    @NotBlank(message = "학교명은 필수입니다.")
    @Size(max = 100, message = "학교명은 100자 이하로 입력해주세요.")
    private String schoolName;

    @Schema(description = "전공", example = "컴퓨터공학과")
    @Size(max = 100, message = "전공은 100자 이하로 입력해주세요.")
    private String major;

    @Schema(description = "학위", example = "학사")
    @Size(max = 50, message = "학위는 50자 이하로 입력해주세요.")
    private String degree;

    @Schema(description = "입학일", example = "2020-03-02")
    private LocalDate admissionDate;

    @Schema(description = "졸업일", example = "2024-02-20")
    private LocalDate graduationDate;

    @Schema(description = "상태", example = "졸업")
    @Size(max = 30, message = "학적 상태는 30자 이하로 입력해주세요.")
    private String status;

    @Schema(description = "학점", example = "4.25")
    @DecimalMin(value = "0.00", message = "학점은 0 이상이어야 합니다.")
    @DecimalMax(value = "9.99", message = "학점은 9.99 이하로 입력해주세요.")
    private BigDecimal gpa;

    @Schema(description = "만점 학점", example = "4.50")
    @DecimalMin(value = "0.00", message = "만점 학점은 0 이상이어야 합니다.")
    @DecimalMax(value = "9.99", message = "만점 학점은 9.99 이하로 입력해주세요.")
    private BigDecimal maxGpa;

}
