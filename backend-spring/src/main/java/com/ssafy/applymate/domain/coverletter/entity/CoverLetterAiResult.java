package com.ssafy.applymate.domain.coverletter.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CoverLetterAiResult {

	private Long aiResultId;
	private Long questionId;

	private CoverLetterAiResultType resultType;
	private CoverLetterAiResultStatus resultStatus;

	private String resultJson;

	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}