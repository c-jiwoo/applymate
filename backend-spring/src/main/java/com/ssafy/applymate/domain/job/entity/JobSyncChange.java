package com.ssafy.applymate.domain.job.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JobSyncChange {

    private Long syncChangeId;
    private Long jobId;
    private String companyName;
    private String title;
    private String position;
    private String employmentType;
    private String careerLevel;
    private String location;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String originalUrl;
    private String rawContent;
    private String qualificationText;
    private String preferenceText;
    private String processText;
    private String changedFields;
    private LocalDateTime detectedAt;
    private LocalDateTime appliedAt;

    public static JobSyncChange from(Long jobId, Job job, String changedFields) {
        JobSyncChange change = new JobSyncChange();
        change.setJobId(jobId);
        change.setCompanyName(job.getCompanyName());
        change.setTitle(job.getTitle());
        change.setPosition(job.getPosition());
        change.setEmploymentType(job.getEmploymentType());
        change.setCareerLevel(job.getCareerLevel());
        change.setLocation(job.getLocation());
        change.setStartDate(job.getStartDate());
        change.setEndDate(job.getEndDate());
        change.setOriginalUrl(job.getOriginalUrl());
        change.setRawContent(job.getRawContent());
        change.setQualificationText(job.getQualificationText());
        change.setPreferenceText(job.getPreferenceText());
        change.setProcessText(job.getProcessText());
        change.setChangedFields(changedFields);
        return change;
    }

    public Job toJob() {
        Job job = new Job();
        job.setJobId(jobId);
        job.setCompanyName(companyName);
        job.setTitle(title);
        job.setPosition(position);
        job.setEmploymentType(employmentType);
        job.setCareerLevel(careerLevel);
        job.setLocation(location);
        job.setStartDate(startDate);
        job.setEndDate(endDate);
        job.setOriginalUrl(originalUrl);
        job.setRawContent(rawContent);
        job.setQualificationText(qualificationText);
        job.setPreferenceText(preferenceText);
        job.setProcessText(processText);
        return job;
    }
}
