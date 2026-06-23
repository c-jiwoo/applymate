package com.ssafy.applymate.domain.job.service;

import com.ssafy.applymate.domain.job.dto.request.AdminJobRequest;
import com.ssafy.applymate.domain.job.dto.request.JobAiResultUpdateRequest;
import com.ssafy.applymate.domain.job.dto.request.JobApprovalRequest;
import com.ssafy.applymate.domain.job.dto.request.JobRestoreRequest;
import com.ssafy.applymate.domain.job.dto.response.AdminJobDetailResponse;
import com.ssafy.applymate.domain.job.dto.response.AdminJobPageResponse;
import com.ssafy.applymate.domain.job.dto.response.JobAiResultResponse;
import com.ssafy.applymate.domain.job.dto.response.JobBatchApprovalResponse;
import com.ssafy.applymate.domain.job.dto.response.JobSyncChangeResponse;
import com.ssafy.applymate.domain.job.entity.JobApprovalStatus;
import com.ssafy.applymate.domain.job.entity.JobSource;
import com.ssafy.applymate.domain.job.entity.RecruitmentStatus;
import java.util.List;

public interface AdminJobService {

    AdminJobPageResponse getJobs(
            JobApprovalStatus approvalStatus,
            RecruitmentStatus recruitmentStatus,
            JobSource sourceSite,
            String keyword,
            boolean archived,
            int page,
            int size
    );

    AdminJobDetailResponse getJob(Long jobId);
    Long createJob(AdminJobRequest request);
    void updateJob(Long jobId, AdminJobRequest request);
    void archiveJob(Long jobId, String deletionReason);
    void restoreJob(Long jobId, JobRestoreRequest request);
    List<JobSyncChangeResponse> getSyncChanges(Long jobId);
    void updateApproval(Long jobId, Long adminId, JobApprovalRequest request);
    JobBatchApprovalResponse approvePendingJobsWithAiResult(Long adminId, int limit);
    JobAiResultResponse analyzeJob(Long jobId);
    JobAiResultResponse updateAiResult(Long jobId, JobAiResultUpdateRequest request);
}
