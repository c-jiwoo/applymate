package com.ssafy.applymate.domain.application.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Application {

    private Long applicationId;
    private Long userId;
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
    private LocalDateTime deletedAt;
}