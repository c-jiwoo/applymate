package com.ssafy.applymate.domain.coverletter.dto.response;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestion;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestionType;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CoverLetterQuestionResponse {

	private Long questionId;
    private Long coverLetterId;

    private String questionText;
    private String answerText;
    private Integer questionOrder;

    private Integer maxLength;
    private String lengthUnit;
    private Boolean isSpaceIncluded;

    private CoverLetterQuestionType questionType;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static CoverLetterQuestionResponse from(CoverLetterQuestion question) {

        return CoverLetterQuestionResponse.builder()
                .questionId(question.getQuestionId())
                .coverLetterId(question.getCoverLetterId())
                .questionOrder(question.getQuestionOrder())
                .questionText(question.getQuestionText())
                .answerText(question.getAnswerText())
                .maxLength(question.getMaxLength())
                .lengthUnit(question.getLengthUnit())
                .isSpaceIncluded(question.getIsSpaceIncluded())
                .questionType(question.getQuestionType())
                .createdAt(question.getCreatedAt())
                .updatedAt(question.getUpdatedAt())
                .build();
    }
    
}
