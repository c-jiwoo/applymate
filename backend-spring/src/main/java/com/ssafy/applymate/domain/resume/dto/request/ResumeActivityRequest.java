package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "활동 등록/수정 요청")
public class ResumeActivityRequest {

    @Schema(description = "활동 유형", example = "PROJECT")
    private String activityType;

    @Schema(description = "활동명", example = "OOO 서비스 개발")
    private String title;

    @Schema(description = "기관/소속", example = "SSAFY")
    private String organization;

    @Schema(description = "역할", example = "백엔드 개발")
    private String role;

    @Schema(description = "시작일", example = "2026-05-01")
    private LocalDate startDate;

    @Schema(description = "종료일", example = "2026-06-30")
    private LocalDate endDate;

    @Schema(description = "활동 설명", example = "Spring Boot와 Vue를 활용해 OO 서비스를 개발했습니다.")
    private String description;

    @Schema(description = "성과", example = "OO 관리 API와 OOO 관리 기능을 구현했습니다.")
    private String achievement;
}