package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeCareerRequest {

	private String companyName;
	private String department;
	private String position;
	private LocalDate startDate;
	private LocalDate endDate;
	private boolean current;	// 컬럼명 유의
	private String description;
	
}
