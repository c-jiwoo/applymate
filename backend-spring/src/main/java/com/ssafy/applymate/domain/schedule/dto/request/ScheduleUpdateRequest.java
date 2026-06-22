package com.ssafy.applymate.domain.schedule.dto.request;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.schedule.entity.ScheduleTypeCode;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "일정 수정 요청")
public class ScheduleUpdateRequest {

    @Schema(description = "관련 지원 이력 ID", example = "1")
    private Long applicationId;

    @Schema(description = "일정 유형 코드", example = "INTERVIEW")
    private ScheduleTypeCode scheduleTypeCode;

    @Schema(description = "일정 제목", example = "네이버 최종 면접")
    private String title;

    @Schema(description = "시작일시", example = "2026-06-26T10:00:00")
    private LocalDateTime startAt;

    @Schema(description = "종료일시", example = "2026-06-26T11:00:00")
    private LocalDateTime endAt;

    @Schema(description = "장소", example = "서울 강남구 삼성동")
    private String location;

    @Schema(description = "메모", example = "신분증 지참")
    private String memo;

    @Schema(description = "알림 예정일시", example = "2026-06-26T09:30:00")
    private LocalDateTime reminderAt;
}