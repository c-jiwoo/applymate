package com.ssafy.applymate.domain.job.dto.response;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JobAiBatchResponse {

    private int requestedCount;
    private int successCount;
    private int failureCount;
    private List<JobAiBatchItemResponse> results;
}
