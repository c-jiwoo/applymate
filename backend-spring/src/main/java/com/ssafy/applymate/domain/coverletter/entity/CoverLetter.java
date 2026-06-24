package com.ssafy.applymate.domain.coverletter.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CoverLetter {
	
	private Long coverLetterId;
	private Long userId;
	private Long jobId;
	
	private LocalDateTime deadline;
	private String companyName;
	private String position;
	
	private CoverLetterStatus status;

	private Integer questionCount;
	private Integer completedQuestionCount;
	
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private LocalDateTime deletedAt;
}
