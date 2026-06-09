package com.ssafy.applymate.domain.resume.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.ssafy.applymate.global.entity.BaseTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeEducation extends BaseTime {

	private Long educationId;
	private Long userId;
	private String schoolName;
	private String major;
	private String degree;
	private LocalDate admissionDate;
	private LocalDate graduationDate;
	private String status;
	private BigDecimal gpa;
	private BigDecimal maxGpa;
	
}
