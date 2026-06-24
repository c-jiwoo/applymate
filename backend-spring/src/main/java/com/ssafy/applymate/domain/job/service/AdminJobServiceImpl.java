package com.ssafy.applymate.domain.job.service;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.applymate.domain.job.dto.request.AdminJobRequest;
import com.ssafy.applymate.domain.job.dto.request.JobAiResultUpdateRequest;
import com.ssafy.applymate.domain.job.dto.request.JobApprovalRequest;
import com.ssafy.applymate.domain.job.dto.request.JobRestoreRequest;
import com.ssafy.applymate.domain.job.dto.response.AdminJobDetailResponse;
import com.ssafy.applymate.domain.job.dto.response.AdminJobListResponse;
import com.ssafy.applymate.domain.job.dto.response.AdminJobPageResponse;
import com.ssafy.applymate.domain.job.dto.response.JobAiResultResponse;
import com.ssafy.applymate.domain.job.dto.response.JobBatchApprovalResponse;
import com.ssafy.applymate.domain.job.dto.response.JobSyncChangeResponse;
import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobAiResult;
import com.ssafy.applymate.domain.job.entity.JobAiStatus;
import com.ssafy.applymate.domain.job.entity.JobApprovalStatus;
import com.ssafy.applymate.domain.job.entity.JobSource;
import com.ssafy.applymate.domain.job.entity.JobSyncChange;
import com.ssafy.applymate.domain.job.entity.RecruitmentStatus;
import com.ssafy.applymate.domain.job.mapper.JobMapper;
import com.ssafy.applymate.domain.job.mapper.JobSyncChangeMapper;
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;
import com.ssafy.applymate.global.gms.GmsClient;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminJobServiceImpl implements AdminJobService {

    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {};

    private final JobMapper jobMapper;
    private final JobSyncChangeMapper jobSyncChangeMapper;
    private final GmsClient gmsClient;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public AdminJobPageResponse getJobs(
            JobApprovalStatus approvalStatus,
            RecruitmentStatus recruitmentStatus,
            JobSource sourceSite,
            String keyword,
            boolean archived,
            int page,
            int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page는 0 이상, size는 1 이상 100 이하여야 합니다.");
        }

        String recruitmentStatusValue = recruitmentStatus == null ? null : recruitmentStatus.name();
        int offset = page * size;
        List<AdminJobListResponse> content = jobMapper.findJobsForAdmin(
                        approvalStatus, recruitmentStatusValue, sourceSite, keyword, archived, offset, size)
                .stream()
                .map(AdminJobListResponse::from)
                .toList();
        long totalElements = jobMapper.countJobsForAdmin(
                approvalStatus, recruitmentStatusValue, sourceSite, keyword, archived);

        return AdminJobPageResponse.builder()
                .content(content)
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages((int) Math.ceil((double) totalElements / size))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminJobDetailResponse getJob(Long jobId) {
        Job job = getExistingJob(jobId);
        return AdminJobDetailResponse.of(job, toResponse(jobMapper.findAiResultByJobId(jobId)));
    }

    @Override
    @Transactional
    public Long createJob(AdminJobRequest request) {
        if (request == null || isBlank(request.getCompanyName()) || isBlank(request.getTitle())) {
            throw new IllegalArgumentException("회사명과 공고 제목은 필수입니다.");
        }

        Job job = request.toEntity();
        if (job.getSourceSite() == null) {
            job.setSourceSite(JobSource.ADMIN);
        }
        jobMapper.insertJob(job);
        return job.getJobId();
    }

    @Override
    @Transactional
    public void updateJob(Long jobId, AdminJobRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("수정할 공고 정보가 필요합니다.");
        }

        Job existingJob = getActiveJob(jobId);
        Job updateJob = request.toEntity();
        updateJob.setJobId(jobId);

        boolean analysisSourceChanged =
                changed(existingJob.getQualificationText(), request.getQualificationText())
                || changed(existingJob.getPreferenceText(), request.getPreferenceText())
                || changed(existingJob.getProcessText(), request.getProcessText());

        jobMapper.updateJob(updateJob);
        if (analysisSourceChanged) {
            jobMapper.invalidateAiResult(jobId);
            jobMapper.resetReviewState(jobId);
        }
    }

    @Override
    @Transactional
    public void archiveJob(Long jobId, String deletionReason) {
        getActiveJob(jobId);
        jobMapper.archiveJob(jobId, deletionReason);
    }

    @Override
    @Transactional
    public void restoreJob(Long jobId, JobRestoreRequest request) {
        Job archivedJob = getArchivedJob(jobId);
        boolean applyLatest = request != null && request.isApplyLatestExternalData();
        JobSyncChange latestChange = applyLatest
                ? jobSyncChangeMapper.findLatestByJobId(jobId)
                : null;

        boolean resetAiStatus = false;
        if (latestChange != null) {
            Job latestJob = latestChange.toJob();
            resetAiStatus = analysisSourceChanged(archivedJob, latestJob);
            jobMapper.applySyncChange(latestJob);
            jobSyncChangeMapper.markApplied(latestChange.getSyncChangeId());
        }

        if (resetAiStatus) {
            jobMapper.invalidateAiResult(jobId);
        }
        jobMapper.restoreJob(jobId, resetAiStatus);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobSyncChangeResponse> getSyncChanges(Long jobId) {
        getExistingJob(jobId);
        return jobSyncChangeMapper.findAllByJobId(jobId).stream()
                .map(change -> JobSyncChangeResponse.from(
                        change, readKeywords(change.getChangedFields())))
                .toList();
    }

    @Override
    @Transactional
    public void updateApproval(Long jobId, Long adminId, JobApprovalRequest request) {
        Job job = getActiveJob(jobId);
        if (request == null || request.getApprovalStatus() == null) {
            throw new IllegalArgumentException("승인 상태는 필수입니다.");
        }
        if (request.getApprovalStatus() == JobApprovalStatus.REJECTED
                && isBlank(request.getRejectionReason())) {
            throw new IllegalArgumentException("반려 사유는 필수입니다.");
        }
        if (request.getApprovalStatus() == JobApprovalStatus.APPROVED
                && (job.getAiStatus() != JobAiStatus.COMPLETED
                    || jobMapper.findAiResultByJobId(jobId) == null)) {
            throw new ApplyMateException(ErrorCode.JOB_AI_RESULT_REQUIRED);
        }

        String rejectionReason = request.getApprovalStatus() == JobApprovalStatus.REJECTED
                ? request.getRejectionReason()
                : null;
        jobMapper.updateApproval(jobId, request.getApprovalStatus(), rejectionReason, adminId);
    }

    @Override
    @Transactional
    public JobBatchApprovalResponse approvePendingJobsWithAiResult(Long adminId, int limit) {
        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException("limit? 1 ?댁긽 100 ?댄븯?ъ빞 ?⑸땲??");
        }

        List<Long> jobIds = jobMapper.findPendingJobIdsWithAiResult(limit);
        int approvedCount = jobIds.isEmpty()
                ? 0
                : jobMapper.updateApprovalsByJobIds(jobIds, JobApprovalStatus.APPROVED, adminId);

        return JobBatchApprovalResponse.builder()
                .targetCount(jobIds.size())
                .approvedCount(approvedCount)
                .approvedJobIds(jobIds)
                .build();
    }

    @Override
    @Transactional(noRollbackFor = ApplyMateException.class)
    public JobAiResultResponse analyzeJob(Long jobId) {
        Job job = getActiveJob(jobId);
        jobMapper.updateAiStatus(jobId, JobAiStatus.PROCESSING);

        String developerMessage =
                "당신은 채용공고를 구조화하는 전문가입니다. 설명이나 마크다운 없이 반드시 JSON만 반환하세요.";
        String userMessage = createAnalysisPrompt(job);

        String result;
        try {
            result = gmsClient.chat(developerMessage, userMessage);
            if (isBlank(result)) {
                throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
            }
        } catch (ApplyMateException e) {
            jobMapper.updateAiStatus(jobId, JobAiStatus.FAILED);
            throw e;
        }

        JobAiResultUpdateRequest parsed;
        try {
            parsed = objectMapper.readValue(result, JobAiResultUpdateRequest.class);
        } catch (JsonProcessingException e) {
            jobMapper.updateAiStatus(jobId, JobAiStatus.FAILED);
            throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
        }

        JobAiResult aiResult = toEntity(jobId, parsed);
        jobMapper.upsertAiResult(aiResult);
        jobMapper.updateAiStatus(jobId, JobAiStatus.COMPLETED);
        return toResponse(jobMapper.findAiResultByJobId(jobId));
    }

    @Override
    @Transactional
    public JobAiResultResponse updateAiResult(Long jobId, JobAiResultUpdateRequest request) {
        getActiveJob(jobId);
        if (request == null) {
            throw new IllegalArgumentException("수정할 AI 정리 결과가 필요합니다.");
        }

        JobAiResult existing = jobMapper.findAiResultByJobId(jobId);
        JobAiResult merged = toEntity(jobId, request);
        if (existing != null) {
            if (request.getQualificationSummary() == null) {
                merged.setQualificationSummary(existing.getQualificationSummary());
            }
            if (request.getQualificationKeywords() == null) {
                merged.setQualificationKeywords(existing.getQualificationKeywords());
            }
            if (request.getPreferenceSummary() == null) {
                merged.setPreferenceSummary(existing.getPreferenceSummary());
            }
            if (request.getPreferenceKeywords() == null) {
                merged.setPreferenceKeywords(existing.getPreferenceKeywords());
            }
            if (request.getProcessSummary() == null) {
                merged.setProcessSummary(existing.getProcessSummary());
            }
        }

        jobMapper.upsertAiResult(merged);
        jobMapper.updateAiStatus(jobId, JobAiStatus.COMPLETED);
        return toResponse(jobMapper.findAiResultByJobId(jobId));
    }

    private Job getExistingJob(Long jobId) {
        Job job = jobMapper.findJobByIdForAdmin(jobId);
        if (job == null) {
            throw new ApplyMateException(ErrorCode.JOB_NOT_FOUND);
        }
        return job;
    }

    private Job getActiveJob(Long jobId) {
        Job job = getExistingJob(jobId);
        if (job.getDeletedAt() != null) {
            throw new ApplyMateException(ErrorCode.JOB_NOT_FOUND);
        }
        return job;
    }

    private Job getArchivedJob(Long jobId) {
        Job job = getExistingJob(jobId);
        if (job.getDeletedAt() == null) {
            throw new ApplyMateException(ErrorCode.JOB_NOT_ARCHIVED);
        }
        return job;
    }

    private boolean analysisSourceChanged(Job previous, Job current) {
        return !Objects.equals(previous.getQualificationText(), current.getQualificationText())
                || !Objects.equals(previous.getPreferenceText(), current.getPreferenceText())
                || !Objects.equals(previous.getProcessText(), current.getProcessText());
    }

    private JobAiResult toEntity(Long jobId, JobAiResultUpdateRequest request) {
        JobAiResult result = new JobAiResult();
        result.setJobId(jobId);
        result.setQualificationSummary(request.getQualificationSummary());
        result.setPreferenceSummary(request.getPreferenceSummary());
        result.setProcessSummary(request.getProcessSummary());
        result.setQualificationKeywords(writeKeywords(request.getQualificationKeywords()));
        result.setPreferenceKeywords(writeKeywords(request.getPreferenceKeywords()));
        return result;
    }

    private JobAiResultResponse toResponse(JobAiResult result) {
        if (result == null) {
            return null;
        }
        return JobAiResultResponse.builder()
                .aiResultId(result.getAiResultId())
                .jobId(result.getJobId())
                .qualificationSummary(result.getQualificationSummary())
                .qualificationKeywords(readKeywords(result.getQualificationKeywords()))
                .preferenceSummary(result.getPreferenceSummary())
                .preferenceKeywords(readKeywords(result.getPreferenceKeywords()))
                .processSummary(result.getProcessSummary())
                .build();
    }

    private String writeKeywords(List<String> keywords) {
        if (keywords == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(keywords);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("키워드 형식이 올바르지 않습니다.");
        }
    }

    private List<String> readKeywords(String keywords) {
        if (isBlank(keywords)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(keywords, STRING_LIST_TYPE);
        } catch (JsonProcessingException e) {
            return List.of(keywords);
        }
    }

    private boolean changed(String original, String requested) {
        return requested != null && !Objects.equals(original, requested);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String createAnalysisPrompt(Job job) {
        return """
                다음 채용공고 원문에서 지원 자격, 우대사항, 전형절차를 정리하세요.
                원문에 없는 내용을 추측하거나 추가하지 마세요.
                qualificationKeywords는 학력, 전공, 자격증, 어학, 경력, 기술, 교육처럼 이력서 정보로 비교 가능한 필수 자격만 최대 3개 작성하세요.
                preferenceKeywords는 보훈대상자, 장애인, 청년, 지역인재, 자격증, 어학 등 우대 조건만 최대 5개 작성하세요.
                보훈대상자, 장애인, 청년, 다자녀, 병역, 즉시 근무 가능 여부는 사용자가 보완할 스펙처럼 표현하지 마세요.

                반환 형식:
                {
                  "qualificationSummary": "지원 자격 요약",
                  "qualificationKeywords": ["필수 자격 1", "필수 자격 2"],
                  "preferenceSummary": "우대사항 요약",
                  "preferenceKeywords": ["우대 조건 1", "우대 조건 2"],
                  "processSummary": "서류 → 면접 → 최종합격"
                }

                지원자격 원문:
                %s

                우대사항 원문:
                %s

                전형절차 원문:
                %s
                """.formatted(
                Objects.toString(job.getQualificationText(), ""),
                Objects.toString(job.getPreferenceText(), ""),
                Objects.toString(job.getProcessText(), ""));
    }
}
