package com.ssafy.applymate.domain.coverletter.dto.response;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetter;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CoverLetterResponse {

    private Long coverLetterId;
    private Long jobId;

    private LocalDateTime deadline;
    private String companyName;
    private String position;
    
    private CoverLetterStatus status;

    private Integer questionCount;
    private Integer completedQuestionCount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static CoverLetterResponse from(CoverLetter coverLetter) {

        return CoverLetterResponse.builder()
                .coverLetterId(coverLetter.getCoverLetterId())
                .jobId(coverLetter.getJobId())
                .deadline(coverLetter.getDeadline())
                .companyName(coverLetter.getCompanyName())
                .position(coverLetter.getPosition())
                .status(coverLetter.getStatus())
                .questionCount(coverLetter.getQuestionCount())
                .completedQuestionCount(coverLetter.getCompletedQuestionCount())
                .createdAt(coverLetter.getCreatedAt())
                .updatedAt(coverLetter.getUpdatedAt())
                .build();
    }
    
}
