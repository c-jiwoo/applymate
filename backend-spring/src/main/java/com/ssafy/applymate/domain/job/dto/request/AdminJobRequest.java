package com.ssafy.applymate.domain.job.dto.request;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobAiStatus;
import com.ssafy.applymate.domain.job.entity.JobApprovalStatus;
import com.ssafy.applymate.domain.job.entity.JobSource;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "관리자 채용공고 등록/수정 요청")
public class AdminJobRequest {

    private String companyName;
    private String title;
    private String position;
    private String employmentType;
    private String careerLevel;
    private String location;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String originalUrl;
    private JobSource sourceSite;
    private String rawContent;
    private String qualificationText;
    private String preferenceText;
    private String processText;

    public Job toEntity() {
        Job job = new Job();
        job.setCompanyName(companyName);
        job.setTitle(title);
        job.setPosition(position);
        job.setEmploymentType(employmentType);
        job.setCareerLevel(careerLevel);
        job.setLocation(location);
        job.setStartDate(startDate);
        job.setEndDate(endDate);
        job.setOriginalUrl(originalUrl);
        job.setSourceSite(sourceSite);
        job.setRawContent(rawContent);
        job.setQualificationText(qualificationText);
        job.setPreferenceText(preferenceText);
        job.setProcessText(processText);
        job.setApprovalStatus(JobApprovalStatus.PENDING);
        job.setAiStatus(JobAiStatus.NOT_STARTED);
        return job;
    }
}
