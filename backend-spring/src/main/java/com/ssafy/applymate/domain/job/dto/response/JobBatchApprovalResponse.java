package com.ssafy.applymate.domain.job.dto.response;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JobBatchApprovalResponse {

    private int targetCount;
    private int approvedCount;
    private List<Long> approvedJobIds;
}
