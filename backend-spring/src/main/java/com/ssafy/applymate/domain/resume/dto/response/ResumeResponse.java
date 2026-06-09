package com.ssafy.applymate.domain.resume.dto.response;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeResponse {

    private List<ResumeEducationResponse> educations;
    private List<ResumeTrainingResponse> trainings;
    private List<ResumeCareerResponse> careers;
    private List<ResumeActivityResponse> activities;
    private List<ResumeAwardResponse> awards;
    private List<ResumeCertificationResponse> certifications;
    private List<ResumeLanguageScoreResponse> languageScores;
    private List<ResumeUserSkillResponse> skills;

}