package com.ssafy.applymate.domain.coverletter.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CoverLetterExperienceRecommendation {

    private Long recommendationId;
    private Long questionId;
    private Long experienceId;
    
    private Integer relevanceScore;
    private String reason;
    private String usageSuggestion;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}