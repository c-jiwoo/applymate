package com.ssafy.applymate.domain.job.dto.request;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JobAiResultUpdateRequest {

    private String qualificationSummary;
    private List<String> qualificationKeywords;
    private String preferenceSummary;
    private List<String> preferenceKeywords;
    private String processSummary;
}
