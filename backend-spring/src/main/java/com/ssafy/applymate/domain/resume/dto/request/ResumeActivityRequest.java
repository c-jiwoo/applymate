package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeActivityRequest {

	private String activityType;
	private String title;
	private String organization;
	private String role;
	private LocalDate startDate;
	private LocalDate endDate;
	private String description;
	private String achievement;
	
}
