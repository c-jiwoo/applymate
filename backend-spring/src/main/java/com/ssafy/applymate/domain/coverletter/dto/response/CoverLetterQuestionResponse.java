package com.ssafy.applymate.domain.coverletter.dto.response;

import java.time.LocalDateTime;
import java.util.List;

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
    private Boolean isCompleted;

    private CoverLetterQuestionType questionType;

    private List<CoverLetterSimilarQuestionResponse> similarQuestions;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

	public static CoverLetterQuestionResponse from(
			CoverLetterQuestion question) {

		return from(question, List.of());
	}

	public static CoverLetterQuestionResponse from(
			CoverLetterQuestion question,
			List<CoverLetterSimilarQuestionResponse> similarQuestions) {
		
		return CoverLetterQuestionResponse.builder()
				.questionId(question.getQuestionId())
				.coverLetterId(question.getCoverLetterId())
				.questionText(question.getQuestionText())
				.answerText(question.getAnswerText())
				.questionOrder(question.getQuestionOrder())
				.maxLength(question.getMaxLength())
				.lengthUnit(question.getLengthUnit())
				.isSpaceIncluded(question.getIsSpaceIncluded())
				.isCompleted(question.getIsCompleted())
				.questionType(question.getQuestionType())
				.similarQuestions(similarQuestions)
				.createdAt(question.getCreatedAt())
				.updatedAt(question.getUpdatedAt())
				.build();
	}
    
}
