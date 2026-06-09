package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeAwardRequest {

	private String name;
	private String organization;
	private LocalDate awardDate;
	private String description;
	
}
