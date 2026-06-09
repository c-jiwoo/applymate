package com.ssafy.applymate.domain.resume.entity;

import java.time.LocalDate;

import com.ssafy.applymate.global.entity.BaseTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeCertification extends BaseTime {

	private Long certificationId;
	private Long userId;
	private String name;
	private String issuer;
	private LocalDate acquiredDate;
	private LocalDate expirationDate;
	private String certificationNo;
	
}
