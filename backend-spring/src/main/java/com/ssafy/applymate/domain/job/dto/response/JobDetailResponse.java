package com.ssafy.applymate.domain.job.dto.response;

import static com.ssafy.applymate.domain.job.util.RecruitmentStatusUtils.calculateRecruitmentStatus;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobAiResult;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JobDetailResponse {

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
    
    private String originalUrl;
    
    private String qualificationSummary;
    private String preferenceSummary;
    private String processSummary;

    public static JobDetailResponse from(Job job, JobAiResult aiResult) {
        return JobDetailResponse.builder()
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
                .originalUrl(job.getOriginalUrl())
                .qualificationSummary(aiResult != null ? aiResult.getQualificationSummary() : null)
                .preferenceSummary(aiResult != null ? aiResult.getPreferenceSummary() : null)
                .processSummary(aiResult != null ? aiResult.getProcessSummary() : null)
                .build();
    }
}