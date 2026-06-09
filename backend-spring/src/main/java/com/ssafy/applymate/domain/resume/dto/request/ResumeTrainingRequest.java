package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeTrainingRequest {

	private String institution;
	private String name;
	private LocalDate startDate;
	private LocalDate endDate;
	private String description;
	
}
