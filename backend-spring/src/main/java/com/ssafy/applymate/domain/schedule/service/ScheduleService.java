package com.ssafy.applymate.domain.schedule.service;

import java.util.List;

import com.ssafy.applymate.domain.schedule.dto.request.ScheduleCreateRequest;
import com.ssafy.applymate.domain.schedule.dto.request.ScheduleUpdateRequest;
import com.ssafy.applymate.domain.schedule.dto.response.ScheduleDetailResponse;
import com.ssafy.applymate.domain.schedule.dto.response.ScheduleResponse;

public interface ScheduleService {

    List<ScheduleResponse> getScheduleList(Long userId);
    ScheduleDetailResponse getSchedule(Long userId, Long scheduleId);
    Long createSchedule(Long userId, ScheduleCreateRequest request);
    void updateSchedule(Long userId, Long scheduleId, ScheduleUpdateRequest request);
    void deleteSchedule(Long userId, Long scheduleId);
}