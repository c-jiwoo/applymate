package com.ssafy.applymate.domain.resume.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeEducationRequest {

	private String schoolName;
	private String major;
	private String degree;
	private LocalDate admissionDate;
	private LocalDate graduationDate;
	private String status;
	private BigDecimal gpa;
	private BigDecimal maxGpa;
	
}
