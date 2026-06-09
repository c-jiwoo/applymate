package com.ssafy.applymate.domain.resume.entity;

import java.time.LocalDate;

import com.ssafy.applymate.global.entity.BaseTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeCareer extends BaseTime {

	private Long careerId;
	private Long userId;
	private String companyName;
	private String department;
	private String position;
	private LocalDate startDate;
	private LocalDate endDate;
	private boolean current;	// 컬럼명 유의
	private String description;
	
}
