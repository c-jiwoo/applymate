package com.ssafy.applymate.domain.coverletter.dto.response;

import java.util.Map;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetterAiResult;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterAiResultStatus;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterAiResultType;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CoverLetterAiResultResponse {

	private Long aiResultId;
	
	private CoverLetterAiResultType resultType;
	private CoverLetterAiResultStatus resultStatus;
	
	private Map<String, Object> result;

	public static CoverLetterAiResultResponse of(CoverLetterAiResult aiResult, Map<String, Object> result) {
		return CoverLetterAiResultResponse.builder()
				.aiResultId(aiResult.getAiResultId())
				.resultType(aiResult.getResultType())
				.resultStatus(aiResult.getResultStatus())
				.result(result)
				.build();
	}
}