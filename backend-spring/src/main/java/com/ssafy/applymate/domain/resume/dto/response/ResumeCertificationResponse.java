package com.ssafy.applymate.domain.resume.dto.response;

import java.time.LocalDate;
import java.util.List;

import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.resume.entity.ResumeCertification;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeCertificationResponse {

    private Long certificationId;
    private String name;
    private String issuer;
    private LocalDate acquiredDate;
    private LocalDate expirationDate;
    private String certificationNo;
    private List<FileResponse> files;

    public static ResumeCertificationResponse from(ResumeCertification certification) {
        ResumeCertificationResponse response = new ResumeCertificationResponse();
        response.setCertificationId(certification.getCertificationId());
        response.setName(certification.getName());
        response.setIssuer(certification.getIssuer());
        response.setAcquiredDate(certification.getAcquiredDate());
        response.setExpirationDate(certification.getExpirationDate());
        response.setCertificationNo(certification.getCertificationNo());
        return response;
    }

}
