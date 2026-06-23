package com.ssafy.applymate.domain.coverletter.entity;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CoverLetterDraft {

    private Long draftId;
    private Long questionId;
    
    private String draftText;
    private Integer draftOrder;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}