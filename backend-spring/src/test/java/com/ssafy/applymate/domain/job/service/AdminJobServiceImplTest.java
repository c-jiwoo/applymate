package com.ssafy.applymate.domain.job.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.applymate.domain.job.dto.request.AdminJobRequest;
import com.ssafy.applymate.domain.job.dto.request.JobAiResultUpdateRequest;
import com.ssafy.applymate.domain.job.dto.request.JobApprovalRequest;
import com.ssafy.applymate.domain.job.dto.request.JobRestoreRequest;
import com.ssafy.applymate.domain.job.dto.response.JobAiResultResponse;
import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobAiResult;
import com.ssafy.applymate.domain.job.entity.JobAiStatus;
import com.ssafy.applymate.domain.job.entity.JobApprovalStatus;
import com.ssafy.applymate.domain.job.entity.JobSyncChange;
import com.ssafy.applymate.domain.job.mapper.JobMapper;
import com.ssafy.applymate.domain.job.mapper.JobSyncChangeMapper;
import com.ssafy.applymate.global.gms.GmsClient;
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;

@ExtendWith(MockitoExtension.class)
class AdminJobServiceImplTest {

    @Mock
    private JobMapper jobMapper;

    @Mock
    private JobSyncChangeMapper jobSyncChangeMapper;

    @Mock
    private GmsClient gmsClient;

    private AdminJobServiceImpl adminJobService;

    @BeforeEach
    void setUp() {
        adminJobService = new AdminJobServiceImpl(
                jobMapper, jobSyncChangeMapper, gmsClient, new ObjectMapper());
    }

    @Test
    void 원문이_변경되면_AI_결과와_검수_상태를_초기화한다() {
        Job existing = job(1L);
        existing.setQualificationText("기존 지원자격");
        when(jobMapper.findJobByIdForAdmin(1L)).thenReturn(existing);

        AdminJobRequest request = new AdminJobRequest();
        request.setQualificationText("변경된 지원자격");

        adminJobService.updateJob(1L, request);

        verify(jobMapper).updateJob(org.mockito.ArgumentMatchers.any(Job.class));
        verify(jobMapper).invalidateAiResult(1L);
        verify(jobMapper).resetReviewState(1L);
    }

    @Test
    void 검수_원문이_변경되지_않으면_검수_상태를_유지한다() {
        Job existing = job(1L);
        existing.setTitle("기존 제목");
        when(jobMapper.findJobByIdForAdmin(1L)).thenReturn(existing);

        AdminJobRequest request = new AdminJobRequest();
        request.setTitle("변경된 제목");

        adminJobService.updateJob(1L, request);

        verify(jobMapper, never()).invalidateAiResult(1L);
        verify(jobMapper, never()).resetReviewState(1L);
    }

    @Test
    void AI_결과_수정은_키워드를_JSON으로_저장하고_완료_상태로_변경한다() {
        when(jobMapper.findJobByIdForAdmin(1L)).thenReturn(job(1L));

        JobAiResultUpdateRequest request = new JobAiResultUpdateRequest();
        request.setQualificationSummary("관련 분야 학사 이상");
        request.setQualificationKeywords(List.of("학사", "Java"));

        JobAiResult saved = new JobAiResult();
        saved.setAiResultId(10L);
        saved.setJobId(1L);
        saved.setQualificationSummary(request.getQualificationSummary());
        saved.setQualificationKeywords("[\"학사\",\"Java\"]");
        when(jobMapper.findAiResultByJobId(1L))
                .thenReturn(null)
                .thenReturn(saved);

        JobAiResultResponse response = adminJobService.updateAiResult(1L, request);

        assertThat(response.getQualificationKeywords()).containsExactly("학사", "Java");
        verify(jobMapper).updateAiStatus(1L, JobAiStatus.COMPLETED);
    }

    @Test
    void 반려_처리시_관리자와_반려사유를_저장한다() {
        when(jobMapper.findJobByIdForAdmin(1L)).thenReturn(job(1L));
        JobApprovalRequest request = new JobApprovalRequest();
        request.setApprovalStatus(JobApprovalStatus.REJECTED);
        request.setRejectionReason("원문과 AI 결과가 다릅니다.");

        adminJobService.updateApproval(1L, 99L, request);

        verify(jobMapper).updateApproval(
                1L,
                JobApprovalStatus.REJECTED,
                "원문과 AI 결과가 다릅니다.",
                99L);
    }

    @Test
    void AI_결과가_없으면_승인할_수_없다() {
        Job pending = job(1L);
        when(jobMapper.findJobByIdForAdmin(1L)).thenReturn(pending);

        JobApprovalRequest request = new JobApprovalRequest();
        request.setApprovalStatus(JobApprovalStatus.APPROVED);

        assertThatThrownBy(() -> adminJobService.updateApproval(1L, 99L, request))
                .isInstanceOf(ApplyMateException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.JOB_AI_RESULT_REQUIRED);

        verify(jobMapper, never()).updateApproval(
                org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.anyLong());
    }

    @Test
    void AI_분석이_완료되고_빈_결과_레코드가_있으면_승인할_수_있다() {
        Job pending = job(1L);
        pending.setAiStatus(JobAiStatus.COMPLETED);
        when(jobMapper.findJobByIdForAdmin(1L)).thenReturn(pending);

        JobAiResult emptyResult = new JobAiResult();
        emptyResult.setJobId(1L);
        when(jobMapper.findAiResultByJobId(1L)).thenReturn(emptyResult);

        JobApprovalRequest request = new JobApprovalRequest();
        request.setApprovalStatus(JobApprovalStatus.APPROVED);

        adminJobService.updateApproval(1L, 99L, request);

        verify(jobMapper).updateApproval(1L, JobApprovalStatus.APPROVED, null, 99L);
    }

    @Test
    void 최신_외부_데이터를_적용해_복구하면_원문_변경시_AI를_초기화한다() {
        Job archived = job(1L);
        archived.setDeletedAt(java.time.LocalDateTime.now());
        archived.setQualificationText("기존 자격");
        when(jobMapper.findJobByIdForAdmin(1L)).thenReturn(archived);

        JobSyncChange latest = new JobSyncChange();
        latest.setSyncChangeId(10L);
        latest.setJobId(1L);
        latest.setQualificationText("변경된 자격");
        when(jobSyncChangeMapper.findLatestByJobId(1L)).thenReturn(latest);

        JobRestoreRequest request = new JobRestoreRequest();
        request.setApplyLatestExternalData(true);

        adminJobService.restoreJob(1L, request);

        verify(jobMapper).applySyncChange(org.mockito.ArgumentMatchers.any(Job.class));
        verify(jobMapper).invalidateAiResult(1L);
        verify(jobMapper).restoreJob(1L, true);
        verify(jobSyncChangeMapper).markApplied(10L);
    }

    @Test
    void 삭제_당시_내용으로_복구하면_AI를_유지한다() {
        Job archived = job(1L);
        archived.setDeletedAt(java.time.LocalDateTime.now());
        when(jobMapper.findJobByIdForAdmin(1L)).thenReturn(archived);

        JobRestoreRequest request = new JobRestoreRequest();
        request.setApplyLatestExternalData(false);

        adminJobService.restoreJob(1L, request);

        verify(jobMapper, never()).invalidateAiResult(1L);
        verify(jobMapper).restoreJob(1L, false);
        verify(jobSyncChangeMapper, never()).findLatestByJobId(1L);
    }

    @Test
    void 활성_공고를_복구하면_JOB_NOT_ARCHIVED_예외가_발생한다() {
        when(jobMapper.findJobByIdForAdmin(1L)).thenReturn(job(1L));

        assertThatThrownBy(() -> adminJobService.restoreJob(1L, new JobRestoreRequest()))
                .isInstanceOf(ApplyMateException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.JOB_NOT_ARCHIVED);
    }

    private Job job(Long jobId) {
        Job job = new Job();
        job.setJobId(jobId);
        job.setApprovalStatus(JobApprovalStatus.PENDING);
        job.setAiStatus(JobAiStatus.NOT_STARTED);
        return job;
    }
}
