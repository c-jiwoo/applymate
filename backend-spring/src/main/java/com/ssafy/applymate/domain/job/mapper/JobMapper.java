package com.ssafy.applymate.domain.job.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.job.dto.request.JobSearchRequest;
import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobAiResult;
import com.ssafy.applymate.domain.job.entity.JobAiStatus;
import com.ssafy.applymate.domain.job.entity.JobApprovalStatus;
import com.ssafy.applymate.domain.job.entity.JobSource;

@Mapper
public interface JobMapper {

    List<Job> findApprovedJobs(JobSearchRequest request);
    Job findApprovedJobById(Long jobId);
    
    JobAiResult findAiResultByJobId(Long jobId);
    List<JobAiResult> findAiResultsByJobIds(@Param("jobIds") List<Long> jobIds);
    List<Long> findJobIdsForAiAnalysis(@Param("limit") int limit);
    List<Long> findPendingJobIdsWithAiResult(@Param("limit") int limit);
    
    Job findBySourceSiteAndExternalJobId(
            @Param("sourceSite") JobSource sourceSite,
            @Param("externalJobId") String externalJobId
    );
    int insertJob(Job job);
    int updateFromOpenApi(Job job);

    List<Job> findJobsForAdmin(
            @Param("approvalStatus") JobApprovalStatus approvalStatus,
            @Param("recruitmentStatus") String recruitmentStatus,
            @Param("sourceSite") JobSource sourceSite,
            @Param("keyword") String keyword,
            @Param("archived") boolean archived,
            @Param("offset") int offset,
            @Param("size") int size
    );
    long countJobsForAdmin(
            @Param("approvalStatus") JobApprovalStatus approvalStatus,
            @Param("recruitmentStatus") String recruitmentStatus,
            @Param("sourceSite") JobSource sourceSite,
            @Param("keyword") String keyword,
            @Param("archived") boolean archived
    );
    Job findJobByIdForAdmin(Long jobId);
    int updateJob(Job job);
    int updateApproval(
            @Param("jobId") Long jobId,
            @Param("approvalStatus") JobApprovalStatus approvalStatus,
            @Param("rejectionReason") String rejectionReason,
            @Param("reviewedBy") Long reviewedBy
    );
    int updateApprovalsByJobIds(
            @Param("jobIds") List<Long> jobIds,
            @Param("approvalStatus") JobApprovalStatus approvalStatus,
            @Param("reviewedBy") Long reviewedBy
    );
    int updateAiStatus(@Param("jobId") Long jobId, @Param("aiStatus") JobAiStatus aiStatus);
    int upsertAiResult(JobAiResult aiResult);
    int invalidateAiResult(Long jobId);
    int resetReviewState(Long jobId);
    int archiveJob(@Param("jobId") Long jobId, @Param("deletionReason") String deletionReason);
    int applySyncChange(Job job);
    int restoreJob(@Param("jobId") Long jobId, @Param("resetAiStatus") boolean resetAiStatus);
}
