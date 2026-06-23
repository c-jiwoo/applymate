package com.ssafy.applymate.domain.resume.dto.response;

import java.time.LocalDate;
import java.util.List;

import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.resume.entity.ResumeAward;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeAwardResponse {

    private Long awardId;
    private String name;
    private String organization;
    private LocalDate awardDate;
    private String description;
    private List<FileResponse> files;

    public static ResumeAwardResponse from(ResumeAward award) {
        ResumeAwardResponse response = new ResumeAwardResponse();
        response.setAwardId(award.getAwardId());
        response.setName(award.getName());
        response.setOrganization(award.getOrganization());
        response.setAwardDate(award.getAwardDate());
        response.setDescription(award.getDescription());
        return response;
    }

}
