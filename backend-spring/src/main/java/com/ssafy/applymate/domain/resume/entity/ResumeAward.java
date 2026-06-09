package com.ssafy.applymate.domain.resume.entity;

import java.time.LocalDate;

import com.ssafy.applymate.global.entity.BaseTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeAward extends BaseTime {

	private Long awardId;
	private Long userId;
	private String name;
	private String organization;
	private LocalDate awardDate;
	private String description;
	
}
