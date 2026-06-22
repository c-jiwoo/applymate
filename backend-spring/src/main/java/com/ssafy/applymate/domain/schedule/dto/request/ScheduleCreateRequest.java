package com.ssafy.applymate.domain.schedule.dto.request;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.schedule.entity.Schedule;
import com.ssafy.applymate.domain.schedule.entity.ScheduleTypeCode;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "일정 등록 요청")
public class ScheduleCreateRequest {

    @Schema(description = "관련 지원 이력 ID", example = "1")
    private Long applicationId;

    @Schema(description = "일정 유형 코드", example = "INTERVIEW")
    private ScheduleTypeCode scheduleTypeCode;

    @Schema(description = "일정 제목", example = "네이버 직무 면접")
    private String title;

    @Schema(description = "시작일시", example = "2026-06-25T14:00:00")
    private LocalDateTime startAt;

    @Schema(description = "종료일시", example = "2026-06-25T15:00:00")
    private LocalDateTime endAt;

    @Schema(description = "장소", example = "서울 강남구 삼성동")
    private String location;

    @Schema(description = "메모", example = "면접 10분 전 도착")
    private String memo;

    @Schema(description = "알림 예정일시", example = "2026-06-25T13:30:00")
    private LocalDateTime reminderAt;

    public Schedule toEntity(Long userId, Long scheduleTypeId) {
        return Schedule.builder()
                .userId(userId)
                .applicationId(applicationId)
                .scheduleTypeId(scheduleTypeId)
                .title(title)
                .startAt(startAt)
                .endAt(endAt)
                .location(location)
                .memo(memo)
                .reminderAt(reminderAt)
                .build();
    }
}