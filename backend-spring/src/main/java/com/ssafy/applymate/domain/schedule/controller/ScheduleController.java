package com.ssafy.applymate.domain.schedule.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.applymate.domain.schedule.dto.request.ScheduleCreateRequest;
import com.ssafy.applymate.domain.schedule.dto.request.ScheduleUpdateRequest;
import com.ssafy.applymate.domain.schedule.dto.response.ScheduleDetailResponse;
import com.ssafy.applymate.domain.schedule.dto.response.ScheduleResponse;
import com.ssafy.applymate.domain.schedule.service.ScheduleService;
import com.ssafy.applymate.global.security.CustomUserDetails;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "일정", description = "일정 관리 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/schedules")
public class ScheduleController {

    private final ScheduleService scheduleService;

    @Operation(summary = "일정 목록 조회", description = "로그인한 사용자의 일정 목록을 조회합니다.")
    @GetMapping
    public ResponseEntity<List<ScheduleResponse>> getScheduleList(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
    	
        List<ScheduleResponse> response = scheduleService.getScheduleList(userDetails.getUserId());

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "일정 상세 조회", description = "일정 ID를 기준으로 일정 상세 정보를 조회합니다.")
    @GetMapping("/{scheduleId}")
    public ResponseEntity<ScheduleDetailResponse> getSchedule(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long scheduleId) {
    	
        ScheduleDetailResponse response = scheduleService.getSchedule(userDetails.getUserId(), scheduleId);

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "일정 등록", description = "새로운 일정을 등록합니다.")
    @PostMapping
    public ResponseEntity<Long> createSchedule(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody ScheduleCreateRequest request) {
    	
        Long scheduleId = scheduleService.createSchedule(userDetails.getUserId(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(scheduleId);
    }

    @Operation(summary = "일정 수정", description = "일정 ID를 기준으로 기존 일정을 수정합니다.")
    @PatchMapping("/{scheduleId}")
    public ResponseEntity<Void> updateSchedule(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long scheduleId,
            @RequestBody ScheduleUpdateRequest request) {
    	
        scheduleService.updateSchedule(userDetails.getUserId(), scheduleId, request);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "일정 삭제", description = "일정 ID를 기준으로 기존 일정을 삭제합니다.")
    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<Void> deleteSchedule(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long scheduleId) {
    	
        scheduleService.deleteSchedule(userDetails.getUserId(), scheduleId);

        return ResponseEntity.noContent().build();
    }
}