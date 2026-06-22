package com.ssafy.applymate.domain.job.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import com.ssafy.applymate.domain.job.entity.JobSyncChange;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JobSyncChangeResponse {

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
    private List<String> changedFields;
    private LocalDateTime detectedAt;
    private LocalDateTime appliedAt;

    public static JobSyncChangeResponse from(JobSyncChange change, List<String> changedFields) {
        return JobSyncChangeResponse.builder()
                .syncChangeId(change.getSyncChangeId())
                .jobId(change.getJobId())
                .companyName(change.getCompanyName())
                .title(change.getTitle())
                .position(change.getPosition())
                .employmentType(change.getEmploymentType())
                .careerLevel(change.getCareerLevel())
                .location(change.getLocation())
                .startDate(change.getStartDate())
                .endDate(change.getEndDate())
                .originalUrl(change.getOriginalUrl())
                .rawContent(change.getRawContent())
                .qualificationText(change.getQualificationText())
                .preferenceText(change.getPreferenceText())
                .processText(change.getProcessText())
                .changedFields(changedFields)
                .detectedAt(change.getDetectedAt())
                .appliedAt(change.getAppliedAt())
                .build();
    }
}
