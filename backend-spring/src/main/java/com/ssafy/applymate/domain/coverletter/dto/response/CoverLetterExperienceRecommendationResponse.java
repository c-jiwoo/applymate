package com.ssafy.applymate.domain.coverletter.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CoverLetterExperienceRecommendationResponse {

	private Long experienceId;
	private String title;

	// AI가 판단한 관련도 점수
	private Integer relevanceScore;

	// AI가 판단한 추천 이유
	private String reason;

	// AI가 판단한 활용 방향
	private String usageSuggestion;
}