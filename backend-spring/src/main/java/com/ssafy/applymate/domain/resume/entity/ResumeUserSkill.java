package com.ssafy.applymate.domain.resume.entity;

import com.ssafy.applymate.global.entity.BaseTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeUserSkill extends BaseTime {

	private Long userId;
	private Long skillId;
	private String level;	// TODO : enum 관리 필요성 고려
	
}
