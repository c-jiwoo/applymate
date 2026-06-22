package com.ssafy.applymate.domain.job.dto.request;

import com.ssafy.applymate.domain.job.entity.RecruitmentStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JobSearchRequest {

    private RecruitmentStatus recruitmentStatus;
    private String keyword;
    private String position;
    private String location;
    private String careerLevel;
    private String employmentType;
    private String qualification;
    private String preference;
}
