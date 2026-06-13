package com.ssafy.applymate.domain.coverletter.dto.response;

import java.util.List;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestionType;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CoverLetterQuestionAnalyzeResponse {

	// 분석 대상 문항 ID
    private Long questionId;

    // AI가 판단한 대표 문항 유형
    private CoverLetterQuestionType questionType;

    // 문항 유형 판단에 사용된 핵심 키워드 목록
    private List<String> keywords;

    // AI가 해당 유형으로 판단한 이유
    private String reason;
}