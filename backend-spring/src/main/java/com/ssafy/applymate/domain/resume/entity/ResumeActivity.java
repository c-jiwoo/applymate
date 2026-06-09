package com.ssafy.applymate.domain.resume.entity;

import java.time.LocalDate;

import com.ssafy.applymate.global.entity.BaseTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeActivity extends BaseTime {

	private Long activityId;
	private Long userId;
	private String activityType;	// TODO : enum으로 관리 필요
	private String title;
	private String organization;
	private String role;
	private LocalDate startDate;
	private LocalDate endDate;
	private String description;
	private String achievement;
	
}
