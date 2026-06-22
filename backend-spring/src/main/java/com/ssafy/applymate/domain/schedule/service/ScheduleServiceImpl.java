package com.ssafy.applymate.domain.schedule.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.applymate.domain.schedule.dto.request.ScheduleCreateRequest;
import com.ssafy.applymate.domain.schedule.dto.request.ScheduleUpdateRequest;
import com.ssafy.applymate.domain.schedule.dto.response.ScheduleDetailResponse;
import com.ssafy.applymate.domain.schedule.dto.response.ScheduleResponse;
import com.ssafy.applymate.domain.schedule.entity.Schedule;
import com.ssafy.applymate.domain.schedule.entity.ScheduleType;
import com.ssafy.applymate.domain.schedule.entity.ScheduleTypeCode;
import com.ssafy.applymate.domain.schedule.mapper.ScheduleMapper;
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ScheduleServiceImpl implements ScheduleService {

    private final ScheduleMapper scheduleMapper;

    @Override
    public List<ScheduleResponse> getScheduleList(Long userId) {
        return scheduleMapper.selectScheduleList(userId).stream()
                .map(ScheduleResponse::from)
                .toList();
    }

    @Override
    public ScheduleDetailResponse getSchedule(Long userId, Long scheduleId) {
        Schedule schedule = getScheduleOrThrow(userId, scheduleId);

        return ScheduleDetailResponse.from(schedule);
    }

    @Override
    @Transactional
    public Long createSchedule(Long userId, ScheduleCreateRequest request) {
        validateScheduleTime(request.getStartAt(), request.getEndAt());

        Long scheduleTypeId = getScheduleTypeIdOrThrow(request.getScheduleTypeCode());

        validateApplication(userId, request.getApplicationId());

        Schedule schedule = request.toEntity(userId, scheduleTypeId);

        scheduleMapper.insertSchedule(schedule);

        return schedule.getScheduleId();
    }

    @Override
    @Transactional
    public void updateSchedule(Long userId, Long scheduleId, ScheduleUpdateRequest request) {
        Schedule savedSchedule = getScheduleOrThrow(userId, scheduleId);

        Long scheduleTypeId = null;
        if (request.getScheduleTypeCode() != null) {
            scheduleTypeId = getScheduleTypeIdOrThrow(request.getScheduleTypeCode());
        }

        validateApplication(userId, request.getApplicationId());

        LocalDateTime startAt = request.getStartAt() != null
                ? request.getStartAt()
                : savedSchedule.getStartAt();

        LocalDateTime endAt = request.getEndAt() != null
                ? request.getEndAt()
                : savedSchedule.getEndAt();

        validateScheduleTime(startAt, endAt);

        Schedule schedule = Schedule.builder()
                .scheduleId(scheduleId)
                .userId(userId)
                .applicationId(request.getApplicationId())
                .scheduleTypeId(scheduleTypeId)
                .title(request.getTitle())
                .startAt(request.getStartAt())
                .endAt(request.getEndAt())
                .location(request.getLocation())
                .memo(request.getMemo())
                .reminderAt(request.getReminderAt())
                .build();

        int result = scheduleMapper.updateSchedule(schedule);

        if (result == 0) {
            throw new ApplyMateException(ErrorCode.SCHEDULE_NOT_FOUND);
        }
    }

    @Override
    @Transactional
    public void deleteSchedule(Long userId, Long scheduleId) {
        int result = scheduleMapper.deleteSchedule(userId, scheduleId);

        if (result == 0) {
            throw new ApplyMateException(ErrorCode.SCHEDULE_NOT_FOUND);
        }
    }

    private Schedule getScheduleOrThrow(Long userId, Long scheduleId) {
        Schedule schedule = scheduleMapper.selectSchedule(userId, scheduleId);

        if (schedule == null) {
            throw new ApplyMateException(ErrorCode.SCHEDULE_NOT_FOUND);
        }

        return schedule;
    }

    private Long getScheduleTypeIdOrThrow(ScheduleTypeCode scheduleTypeCode) {
        if (scheduleTypeCode == null) {
            throw new ApplyMateException(ErrorCode.SCHEDULE_TYPE_NOT_FOUND);
        }

        ScheduleType scheduleType = scheduleMapper.selectScheduleTypeByCode(scheduleTypeCode);

        if (scheduleType == null) {
            throw new ApplyMateException(ErrorCode.SCHEDULE_TYPE_NOT_FOUND);
        }

        return scheduleType.getScheduleTypeId();
    }

    private void validateApplication(Long userId, Long applicationId) {
        if (applicationId == null) {
            return;
        }

        boolean exists = scheduleMapper.existsApplicationByUserId(userId, applicationId);

        if (!exists) {
            throw new ApplyMateException(ErrorCode.APPLICATION_NOT_FOUND);
        }
    }

    private void validateScheduleTime(LocalDateTime startAt, LocalDateTime endAt) {
        if (startAt == null) {
            throw new ApplyMateException(ErrorCode.INVALID_SCHEDULE_TIME);
        }

        if (endAt != null && endAt.isBefore(startAt)) {
            throw new ApplyMateException(ErrorCode.INVALID_SCHEDULE_TIME);
        }
    }
}