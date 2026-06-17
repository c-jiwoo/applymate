package com.ssafy.applymate.domain.experience.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ExperienceType {

    PROJECT("프로젝트"),
    INTERNSHIP("인턴십"),
    ACTIVITY("대외활동"),
    CLUB("동아리"),
    EDUCATION("교육"),
    COMPETITION("공모전/수상"),
    ETC("기타");

    private final String label;
}