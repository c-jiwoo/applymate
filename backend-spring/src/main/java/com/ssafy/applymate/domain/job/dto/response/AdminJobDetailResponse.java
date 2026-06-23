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
public class AdminJobDetailResponse {

    private Long jobId;
    private String companyName;
    private String title;
    private String position;
    private String employmentType;
    private String careerLevel;
    private String location;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String recruitmentStatus;
    private String externalJobId;
    private String originalUrl;
    private JobSource sourceSite;
    private String rawContent;
    private String qualificationText;
    private String preferenceText;
    private String processText;
    private JobApprovalStatus approvalStatus;
    private JobAiStatus aiStatus;
    private String rejectionReason;
    private Long reviewedBy;
    private LocalDateTime reviewedAt;
    private String deletionReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private JobAiResultResponse aiResult;

    public static AdminJobDetailResponse of(Job job, JobAiResultResponse aiResult) {
        return AdminJobDetailResponse.builder()
                .jobId(job.getJobId())
                .companyName(job.getCompanyName())
                .title(job.getTitle())
                .position(job.getPosition())
                .employmentType(job.getEmploymentType())
                .careerLevel(job.getCareerLevel())
                .location(job.getLocation())
                .startDate(job.getStartDate())
                .endDate(job.getEndDate())
                .recruitmentStatus(calculateRecruitmentStatus(job.getEndDate()))
                .externalJobId(job.getExternalJobId())
                .originalUrl(job.getOriginalUrl())
                .sourceSite(job.getSourceSite())
                .rawContent(job.getRawContent())
                .qualificationText(job.getQualificationText())
                .preferenceText(job.getPreferenceText())
                .processText(job.getProcessText())
                .approvalStatus(job.getApprovalStatus())
                .aiStatus(job.getAiStatus())
                .rejectionReason(job.getRejectionReason())
                .reviewedBy(job.getReviewedBy())
                .reviewedAt(job.getReviewedAt())
                .deletionReason(job.getDeletionReason())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .deletedAt(job.getDeletedAt())
                .aiResult(aiResult)
                .build();
    }
}
