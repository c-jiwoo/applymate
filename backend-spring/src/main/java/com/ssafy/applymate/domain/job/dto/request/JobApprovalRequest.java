package com.ssafy.applymate.domain.job.dto.request;

import com.ssafy.applymate.domain.job.entity.JobApprovalStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "채용공고 승인 상태 변경 요청")
public class JobApprovalRequest {

    private JobApprovalStatus approvalStatus;
    private String rejectionReason;
}
