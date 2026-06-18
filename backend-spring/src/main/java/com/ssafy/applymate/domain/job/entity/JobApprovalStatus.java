package com.ssafy.applymate.domain.job.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum JobApprovalStatus {

    PENDING("검토중"),
    APPROVED("승인됨"),
    REJECTED("반려됨");

    private final String label;
}
