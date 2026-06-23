package com.ssafy.applymate.domain.job.entity;

import java.time.LocalDateTime;

import com.ssafy.applymate.global.entity.BaseTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Job extends BaseTime {

    private Long jobId;
    
    private String companyName;
    private String title;
    private String position;
    private String employmentType;
    private String careerLevel;
    private String location;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    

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
}
