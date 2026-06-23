package com.ssafy.applymate.domain.resume.dto.response;

import java.time.LocalDate;
import java.util.List;

import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.resume.entity.ResumeActivity;
import com.ssafy.applymate.domain.resume.entity.ResumeActivityType;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeActivityResponse {

    private Long activityId;
    private ResumeActivityType activityType;
    private String title;
    private String organization;
    private String role;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private String achievement;
    private List<FileResponse> files;

    public static ResumeActivityResponse from(ResumeActivity activity) {
        ResumeActivityResponse response = new ResumeActivityResponse();
        response.setActivityId(activity.getActivityId());
        response.setActivityType(activity.getActivityType());
        response.setTitle(activity.getTitle());
        response.setOrganization(activity.getOrganization());
        response.setRole(activity.getRole());
        response.setStartDate(activity.getStartDate());
        response.setEndDate(activity.getEndDate());
        response.setDescription(activity.getDescription());
        response.setAchievement(activity.getAchievement());
        return response;
    }

}
