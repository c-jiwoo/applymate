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
    private String rawContent;
    private String qualificationText;
    private String preferenceText;
    private String processText;
    
    private String qualificationSummary;
    private String qualificationKeywords;
    private String preferenceSummary;
    private String preferenceKeywords;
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
                .rawContent(resolveRawContent(job))
                .qualificationText(job.getQualificationText())
                .preferenceText(job.getPreferenceText())
                .processText(job.getProcessText())
                .qualificationSummary(aiResult != null ? aiResult.getQualificationSummary() : null)
                .qualificationKeywords(aiResult != null ? aiResult.getQualificationKeywords() : null)
                .preferenceSummary(aiResult != null ? aiResult.getPreferenceSummary() : null)
                .preferenceKeywords(aiResult != null ? aiResult.getPreferenceKeywords() : null)
                .processSummary(aiResult != null ? aiResult.getProcessSummary() : null)
                .build();
    }

    private static String resolveRawContent(Job job) {
        if (!isBlank(job.getRawContent())) {
            return job.getRawContent();
        }

        StringBuilder content = new StringBuilder();
        appendSection(content, "지원 자격", job.getQualificationText());
        appendSection(content, "우대 사항", job.getPreferenceText());
        appendSection(content, "전형 절차", job.getProcessText());

        return content.isEmpty() ? null : content.toString();
    }

    private static void appendSection(StringBuilder content, String title, String value) {
        if (isBlank(value)) {
            return;
        }

        if (!content.isEmpty()) {
            content.append("\n\n");
        }
        content.append("[").append(title).append("]\n").append(value);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
