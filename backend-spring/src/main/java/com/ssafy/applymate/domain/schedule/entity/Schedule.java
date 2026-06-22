package com.ssafy.applymate.domain.schedule.entity;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class Schedule {

    private Long scheduleId;
    private Long userId;
    private Long applicationId;
    private Long scheduleTypeId;

    private String title;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private String location;
    private String memo;
    private LocalDateTime reminderAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    // 조회 시 schedule_types 조인 결과를 담기 위한 필드
    private ScheduleTypeCode scheduleTypeCode;
    private String scheduleTypeName;
}