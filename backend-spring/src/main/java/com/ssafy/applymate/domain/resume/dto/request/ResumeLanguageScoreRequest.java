package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeLanguageScoreRequest {

	private String language;
	private String testName;
	private String score;
	private LocalDate acquiredDate;
	private LocalDate expirationDate;
	
}
