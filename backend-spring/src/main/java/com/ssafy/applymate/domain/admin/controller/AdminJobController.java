package com.ssafy.applymate.domain.admin.controller;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.applymate.domain.job.dto.request.AdminJobRequest;
import com.ssafy.applymate.domain.job.dto.request.JobAiResultUpdateRequest;
import com.ssafy.applymate.domain.job.dto.request.JobApprovalRequest;
import com.ssafy.applymate.domain.job.dto.request.JobRestoreRequest;
import com.ssafy.applymate.domain.job.dto.response.AdminJobDetailResponse;
import com.ssafy.applymate.domain.job.dto.response.AdminJobPageResponse;
import com.ssafy.applymate.domain.job.dto.response.JobAiResultResponse;
import com.ssafy.applymate.domain.job.dto.response.JobAiBatchResponse;
import com.ssafy.applymate.domain.job.dto.response.JobBatchApprovalResponse;
import com.ssafy.applymate.domain.job.dto.response.JobSyncChangeResponse;
import com.ssafy.applymate.domain.job.entity.JobApprovalStatus;
import com.ssafy.applymate.domain.job.entity.JobSource;
import com.ssafy.applymate.domain.job.entity.RecruitmentStatus;
import com.ssafy.applymate.domain.job.service.AdminJobService;
import com.ssafy.applymate.domain.job.service.AdminJobBatchAnalysisService;
import com.ssafy.applymate.global.security.CustomUserDetails;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import java.util.List;

@Tag(name = "Admin Job", description = "관리자 채용공고 API")
@RestController
@RequestMapping("/admin/jobs")
@RequiredArgsConstructor
public class AdminJobController {

    private final AdminJobService adminJobService;
    private final AdminJobBatchAnalysisService adminJobBatchAnalysisService;

    @Operation(summary = "관리자 공고 목록 조회")
    @GetMapping
    public ResponseEntity<AdminJobPageResponse> getJobs(
            @RequestParam(required = false) JobApprovalStatus approvalStatus,
            @RequestParam(required = false) RecruitmentStatus recruitmentStatus,
            @RequestParam(required = false) JobSource sourceSite,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "false") boolean archived,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(adminJobService.getJobs(
                approvalStatus, recruitmentStatus, sourceSite, keyword, archived, page, size));
    }

    @Operation(summary = "관리자 공고 상세 조회")
    @GetMapping("/{jobId}")
    public ResponseEntity<AdminJobDetailResponse> getJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(adminJobService.getJob(jobId));
    }

    @Operation(summary = "관리자 공고 등록")
    @PostMapping
    public ResponseEntity<Long> createJob(@RequestBody AdminJobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminJobService.createJob(request));
    }

    @Operation(summary = "관리자 공고 수정")
    @PatchMapping("/{jobId}")
    public ResponseEntity<Void> updateJob(
            @PathVariable Long jobId,
            @RequestBody AdminJobRequest request) {
        adminJobService.updateJob(jobId, request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "AI 분석 결과가 있는 대기 공고 일괄 승인")
    @PatchMapping("/approvals/batch")
    public ResponseEntity<JobBatchApprovalResponse> approvePendingJobsBatch(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(defaultValue = "100") int limit) {
        return ResponseEntity.ok(adminJobService.approvePendingJobsWithAiResult(userDetails.getUserId(), limit));
    }

    @Operation(summary = "공고 승인 또는 반려")
    @PatchMapping("/{jobId}/approval")
    public ResponseEntity<Void> updateApproval(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long jobId,
            @RequestBody JobApprovalRequest request) {
        adminJobService.updateApproval(jobId, userDetails.getUserId(), request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "AI 분석 실행 또는 재실행")
    @PostMapping("/{jobId}/ai-result")
    public ResponseEntity<JobAiResultResponse> analyzeJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(adminJobService.analyzeJob(jobId));
    }

    @Operation(summary = "검수 대기 공고 AI 일괄 분석")
    @PostMapping("/ai-results/batch")
    public ResponseEntity<JobAiBatchResponse> analyzeJobsBatch(
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(adminJobBatchAnalysisService.analyzePendingJobs(limit));
    }

    @Operation(summary = "AI 정리 결과 수정")
    @PatchMapping("/{jobId}/ai-result")
    public ResponseEntity<JobAiResultResponse> updateAiResult(
            @PathVariable Long jobId,
            @RequestBody JobAiResultUpdateRequest request) {
        return ResponseEntity.ok(adminJobService.updateAiResult(jobId, request));
    }

    @Operation(summary = "관리자 공고 삭제")
    @DeleteMapping("/{jobId}")
    public ResponseEntity<Void> archiveJob(
            @PathVariable Long jobId,
            @RequestParam(required = false) String deletionReason) {
        adminJobService.archiveJob(jobId, deletionReason);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "보관 공고 복구")
    @PatchMapping("/{jobId}/restore")
    public ResponseEntity<Void> restoreJob(
            @PathVariable Long jobId,
            @RequestBody(required = false) JobRestoreRequest request) {
        adminJobService.restoreJob(jobId, request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "보관 공고 외부 변경 이력 조회")
    @GetMapping("/{jobId}/sync-changes")
    public ResponseEntity<List<JobSyncChangeResponse>> getSyncChanges(@PathVariable Long jobId) {
        return ResponseEntity.ok(adminJobService.getSyncChanges(jobId));
    }
}
