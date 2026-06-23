package com.ssafy.applymate.domain.coverletter.dto.response;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestionType;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CoverLetterSimilarQuestionResponse {

    private Long questionId;
    private Long coverLetterId;

    private String questionText;
    private String answerText;

    private CoverLetterQuestionType questionType;
    
    // AI가 판단한 유사도 점수
    private Integer similarityScore;

    // AI가 판단한 유사 이유
    private String reason;
}