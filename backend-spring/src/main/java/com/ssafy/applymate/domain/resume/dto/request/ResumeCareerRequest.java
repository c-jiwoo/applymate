package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "경력 등록/수정 요청")
public class ResumeCareerRequest {

    @Schema(description = "회사명", example = "ApplyMate")
    private String companyName;

    @Schema(description = "부서", example = "백엔드팀")
    private String department;

    @Schema(description = "직책/직무", example = "백엔드 개발 인턴")
    private String position;

    @Schema(description = "입사일", example = "2025-01-01")
    private LocalDate startDate;

    @Schema(description = "퇴사일", example = "2025-06-30")
    private LocalDate endDate;

    @Schema(description = "현재 재직 여부", example = "false")
    private boolean current;

    @Schema(description = "경력 설명", example = "문서 업로드 API 개발했습니다.")
    private String description;
}
