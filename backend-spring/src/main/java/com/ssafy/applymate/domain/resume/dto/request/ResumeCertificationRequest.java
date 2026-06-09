package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeCertificationRequest {

	private String name;
	private String issuer;
	private LocalDate acquiredDate;
	private LocalDate expirationDate;
	private String certificationNo;
	
}
