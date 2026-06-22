package com.ssafy.applymate.domain.application.entity;

public enum ApplicationStatus {
    INTERESTED,        // 지원 예정
    PREPARING,         // 지원 준비 중
    SUBMITTED,         // 지원 완료
    DOCUMENT_PASSED,   // 서류 합격
    INTERVIEW,         // 면접 진행
    FINAL_PASSED,      // 최종 합격
    REJECTED           // 불합격
}