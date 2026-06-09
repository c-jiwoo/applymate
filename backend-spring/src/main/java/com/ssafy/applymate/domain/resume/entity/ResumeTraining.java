package com.ssafy.applymate.domain.resume.entity;

import java.time.LocalDate;

import com.ssafy.applymate.global.entity.BaseTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeTraining extends BaseTime {

	private Long trainingId;
	private Long userId;
	private String institution;
	private String name;
	private LocalDate startDate;
	private LocalDate endDate;
	private String description;
	
}
