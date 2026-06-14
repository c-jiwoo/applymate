package com.ssafy.applymate.domain.experience.entity;

import java.time.LocalDate;

import com.ssafy.applymate.global.entity.BaseTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Experience extends BaseTime {

	private Long experienceId;
	private Long userId;
	private String title;
	private String organization;
	private ExperienceType experienceType;
	private String role;
	private LocalDate startDate;
	private LocalDate endDate;
	private Boolean ongoing;
	private String description;
	private String achievement;
	private String techStack;
	
}
