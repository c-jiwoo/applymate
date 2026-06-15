package com.ssafy.applymate.domain.coverletter.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CoverLetterSimilarQuestionResponse {

    private Long questionId;
    private Long coverLetterId;

    private String questionText;
    private String answerText;

    private String questionType;
    
    // AI가 판단한 유사도 점수
    private Integer similarityScore;

    // AI가 판단한 유사 이유
    private String reason;
}