package com.ssafy.applymate.domain.job.entity;

import com.ssafy.applymate.global.entity.BaseTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JobAiResult extends BaseTime {

    private Long aiResultId;
    private Long jobId;
    
    private String qualificationSummary;
    private String preferenceSummary;
    private String processSummary;
    
    private String qualificationKeywords;
    private String preferenceKeywords;
    
}