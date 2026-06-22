package com.ssafy.applymate.domain.resume.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.resume.entity.ResumeEducation;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeEducationResponse {

    private Long educationId;
    private String schoolName;
    private String major;
    private String degree;
    private LocalDate admissionDate;
    private LocalDate graduationDate;
    private String status;
    private BigDecimal gpa;
    private BigDecimal maxGpa;
    private List<FileResponse> files;

    public static ResumeEducationResponse from(ResumeEducation education) {
        ResumeEducationResponse response = new ResumeEducationResponse();
        response.setEducationId(education.getEducationId());
        response.setSchoolName(education.getSchoolName());
        response.setMajor(education.getMajor());
        response.setDegree(education.getDegree());
        response.setAdmissionDate(education.getAdmissionDate());
        response.setGraduationDate(education.getGraduationDate());
        response.setStatus(education.getStatus());
        response.setGpa(education.getGpa());
        response.setMaxGpa(education.getMaxGpa());
        return response;
    }

}
