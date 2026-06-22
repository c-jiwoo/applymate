package com.ssafy.applymate.domain.resume.dto.response;

import java.time.LocalDate;
import java.util.List;

import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.resume.entity.ResumeCareer;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeCareerResponse {

    private Long careerId;
    private String companyName;
    private String department;
    private String position;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean current;
    private String description;
    private List<FileResponse> files;

    public static ResumeCareerResponse from(ResumeCareer career) {
        ResumeCareerResponse response = new ResumeCareerResponse();
        response.setCareerId(career.getCareerId());
        response.setCompanyName(career.getCompanyName());
        response.setDepartment(career.getDepartment());
        response.setPosition(career.getPosition());
        response.setStartDate(career.getStartDate());
        response.setEndDate(career.getEndDate());
        response.setCurrent(career.isCurrent());
        response.setDescription(career.getDescription());
        return response;
    }

}
