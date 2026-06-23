package com.ssafy.applymate.domain.resume.dto.response;

import java.time.LocalDate;
import java.util.List;

import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.resume.entity.ResumeTraining;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeTrainingResponse {

    private Long trainingId;
    private String institution;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private List<FileResponse> files;

    public static ResumeTrainingResponse from(ResumeTraining training) {
        ResumeTrainingResponse response = new ResumeTrainingResponse();
        response.setTrainingId(training.getTrainingId());
        response.setInstitution(training.getInstitution());
        response.setName(training.getName());
        response.setStartDate(training.getStartDate());
        response.setEndDate(training.getEndDate());
        response.setDescription(training.getDescription());
        return response;
    }

}
