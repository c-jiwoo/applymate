package com.ssafy.applymate.domain.coverletter.dto.request;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestion;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestionType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "자기소개서 문항 생성 요청")
public class CoverLetterQuestionCreateRequest {

    @Schema(description = "문항 순서", example = "1")
    private Integer questionOrder;

    @Schema(description = "문항 내용", example = "지원한 직무를 선택한 이유와 본인의 강점을 작성해주세요.")
    private String questionText;

    @Schema(description = "답변 내용", example = "Spring Boot와 MyBatis를 활용해 REST API를 구현한 경험을 바탕으로 백엔드 개발 직무에 기여하고자 합니다.")
    private String answerText;

    @Schema(description = "최대 글자 수", example = "700")
    private Integer maxLength;

    @Schema(description = "길이 단위", example = "CHAR")
    private String lengthUnit;

    @Schema(description = "공백 포함 여부", example = "true")
    private Boolean isSpaceIncluded;

    @Schema(description = "작성 완료 여부", example = "false")
    private Boolean isCompleted;

    public CoverLetterQuestion toEntity(Long coverLetterId) {
        CoverLetterQuestion question = new CoverLetterQuestion();

        question.setCoverLetterId(coverLetterId);
        question.setQuestionOrder(questionOrder);
        question.setQuestionText(questionText);
        question.setAnswerText(answerText);
        question.setMaxLength(maxLength);
        question.setLengthUnit(lengthUnit);
        question.setIsSpaceIncluded(isSpaceIncluded);
        question.setIsCompleted(Boolean.TRUE.equals(isCompleted));

        return question;
    }
}
