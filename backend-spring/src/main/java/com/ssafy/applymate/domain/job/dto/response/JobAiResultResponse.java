package com.ssafy.applymate.domain.job.dto.response;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JobAiResultResponse {

    private Long aiResultId;
    private Long jobId;
    private String qualificationSummary;
    private List<String> qualificationKeywords;
    private String preferenceSummary;
    private List<String> preferenceKeywords;
    private String processSummary;
}
