package com.ssafy.applymate.domain.job.dto.response;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JobQualificationMatchResponse {

    private boolean available;
    private boolean recommended;
    private String recommendationLevel;
    private int matchRate;
    private int matchedCount;
    private int totalCount;
    private String message;
    private List<JobQualificationMatchItemResponse> matchedItems;
    private List<JobQualificationMatchItemResponse> missingItems;
    private List<JobQualificationMatchItemResponse> preferenceMatchedItems;
    private List<JobQualificationMatchItemResponse> preferenceUnverifiedItems;
    private List<String> checkedResumeSections;
}
