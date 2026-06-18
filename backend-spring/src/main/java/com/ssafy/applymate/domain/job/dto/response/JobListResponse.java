package com.ssafy.applymate.domain.job.dto.response;

import static com.ssafy.applymate.domain.job.util.RecruitmentStatusUtils.calculateRecruitmentStatus;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobAiResult;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JobListResponse {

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
    
    private String qualificationKeywords;
    private String preferenceKeywords;

    public static JobListResponse from(Job job, JobAiResult aiResult) {
        return JobListResponse.builder()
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
                .qualificationKeywords(aiResult != null ? aiResult.getQualificationKeywords() : null)
                .preferenceKeywords(aiResult != null ? aiResult.getPreferenceKeywords() : null)
                .build();
    }
}