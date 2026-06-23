package com.ssafy.applymate.domain.coverletter.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CoverLetterSimilarQuestion {

    private Long similarQuestionId;
    private Long questionId;
    private Long similarQuestionRefId;
    
    private Integer similarityScore;
    private String reason;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}