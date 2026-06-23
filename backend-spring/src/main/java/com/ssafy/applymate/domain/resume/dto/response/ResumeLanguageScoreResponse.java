package com.ssafy.applymate.domain.resume.dto.response;

import java.time.LocalDate;
import java.util.List;

import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.resume.entity.ResumeLanguageScore;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeLanguageScoreResponse {

    private Long languageScoreId;
    private String language;
    private String testName;
    private String score;
    private LocalDate acquiredDate;
    private LocalDate expirationDate;
    private List<FileResponse> files;

    public static ResumeLanguageScoreResponse from(ResumeLanguageScore languageScore) {
        ResumeLanguageScoreResponse response = new ResumeLanguageScoreResponse();
        response.setLanguageScoreId(languageScore.getLanguageScoreId());
        response.setLanguage(languageScore.getLanguage());
        response.setTestName(languageScore.getTestName());
        response.setScore(languageScore.getScore());
        response.setAcquiredDate(languageScore.getAcquiredDate());
        response.setExpirationDate(languageScore.getExpirationDate());
        return response;
    }

}
