package com.ssafy.applymate.domain.job.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JobAiBatchItemResponse {

    private Long jobId;
    private boolean success;
    private String code;
    private String message;
}
