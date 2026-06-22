package com.ssafy.applymate.domain.schedule.entity;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ScheduleType {

    private Long scheduleTypeId;
    private ScheduleTypeCode code;
    private String name;
}