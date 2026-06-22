package com.ssafy.applymate.domain.schedule.dto.response;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.schedule.entity.Schedule;
import com.ssafy.applymate.domain.schedule.entity.ScheduleTypeCode;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ScheduleResponse {

    private Long scheduleId;
    private Long applicationId;
    
    private ScheduleTypeCode scheduleTypeCode;
    private String scheduleTypeName;
    
    private String title;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private String location;
    private LocalDateTime reminderAt;

    public static ScheduleResponse from(Schedule schedule) {
        return ScheduleResponse.builder()
                .scheduleId(schedule.getScheduleId())
                .applicationId(schedule.getApplicationId())
                .scheduleTypeCode(schedule.getScheduleTypeCode())
                .scheduleTypeName(schedule.getScheduleTypeName())
                .title(schedule.getTitle())
                .startAt(schedule.getStartAt())
                .endAt(schedule.getEndAt())
                .location(schedule.getLocation())
                .reminderAt(schedule.getReminderAt())
                .build();
    }
}