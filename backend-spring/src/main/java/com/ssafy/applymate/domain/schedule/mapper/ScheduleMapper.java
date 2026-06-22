package com.ssafy.applymate.domain.schedule.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.schedule.entity.Schedule;
import com.ssafy.applymate.domain.schedule.entity.ScheduleType;
import com.ssafy.applymate.domain.schedule.entity.ScheduleTypeCode;

@Mapper
public interface ScheduleMapper {

    List<Schedule> selectScheduleList(Long userId);

    Schedule selectSchedule(
            @Param("userId") Long userId,
            @Param("scheduleId") Long scheduleId
    );

    ScheduleType selectScheduleTypeByCode(ScheduleTypeCode code);

    int insertSchedule(Schedule schedule);

    int updateSchedule(Schedule schedule);

    int deleteSchedule(
            @Param("userId") Long userId,
            @Param("scheduleId") Long scheduleId
    );

    boolean existsApplicationByUserId(
            @Param("userId") Long userId,
            @Param("applicationId") Long applicationId
    );
}