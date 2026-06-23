package com.ssafy.applymate.domain.job.dto.response;

import static com.ssafy.applymate.domain.job.util.RecruitmentStatusUtils.calculateRecruitmentStatus;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobAiStatus;
import com.ssafy.applymate.domain.job.entity.JobApprovalStatus;
import com.ssafy.applymate.domain.job.entity.JobSource;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminJobListResponse {

    private Long jobId;
    private String companyName;
    private String title;
    private String position;
    private JobSource sourceSite;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String recruitmentStatus;
    private JobApprovalStatus approvalStatus;
    private JobAiStatus aiStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    public static AdminJobListResponse from(Job job) {
        return AdminJobListResponse.builder()
                .jobId(job.getJobId())
                .companyName(job.getCompanyName())
                .title(job.getTitle())
                .position(job.getPosition())
                .sourceSite(job.getSourceSite())
                .startDate(job.getStartDate())
                .endDate(job.getEndDate())
                .recruitmentStatus(calculateRecruitmentStatus(job.getEndDate()))
                .approvalStatus(job.getApprovalStatus())
                .aiStatus(job.getAiStatus())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .deletedAt(job.getDeletedAt())
                .build();
    }
}
