package com.ssafy.applymate.domain.application.dto.response;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.application.entity.Application;
import com.ssafy.applymate.domain.application.entity.ApplicationStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApplicationResponse {

    private Long applicationId;
    private Long jobId;
    private Long coverLetterId;

    private String companyName;
    private String position;
    
    private ApplicationStatus applicationStatus;

    private LocalDateTime appliedAt;
    private LocalDateTime deadline;
    
    private String memo;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ApplicationResponse from(Application application) {
    	
        return ApplicationResponse.builder()
                .applicationId(application.getApplicationId())
                .jobId(application.getJobId())
                .coverLetterId(application.getCoverLetterId())
                .companyName(application.getCompanyName())
                .position(application.getPosition())
                .applicationStatus(application.getApplicationStatus())
                .appliedAt(application.getAppliedAt())
                .deadline(application.getDeadline())
                .memo(application.getMemo())
                .createdAt(application.getCreatedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}