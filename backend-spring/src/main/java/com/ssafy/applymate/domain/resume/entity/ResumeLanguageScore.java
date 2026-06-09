package com.ssafy.applymate.domain.resume.entity;

import java.time.LocalDate;

import com.ssafy.applymate.global.entity.BaseTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeLanguageScore extends BaseTime {

	private Long languageScoreId;
	private Long userId;
	private String language;
	private String testName;
	private String score;
	private LocalDate acquiredDate;
	private LocalDate expirationDate;
	
}
