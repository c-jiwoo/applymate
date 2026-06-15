package com.ssafy.applymate.domain.coverletter.dto.request;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestion;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestionType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "자기소개서 문항 수정 요청")
public class CoverLetterQuestionUpdateRequest {

    @Schema(description = "문항 순서", example = "1")
    private Integer questionOrder;

    @Schema(description = "문항 내용", example = "백엔드 개발자로 성장하기 위해 노력한 경험을 작성해주세요.")
    private String questionText;

    @Schema(description = "답변 내용", example = "프로젝트에서 API 설계와 MyBatis 매퍼 구현을 담당하며 요청 흐름과 데이터 처리 구조를 학습했습니다.")
    private String answerText;

    @Schema(description = "최대 글자 수", example = "1000")
    private Integer maxLength;

    @Schema(description = "길이 단위", example = "CHAR")
    private String lengthUnit;

    @Schema(description = "공백 포함 여부", example = "true")
    private Boolean isSpaceIncluded;

    @Schema(description = "문항 유형", example = "EXPERIENCE")
    private CoverLetterQuestionType questionType;

    public CoverLetterQuestion toEntity(Long questionId) {
        CoverLetterQuestion question = new CoverLetterQuestion();

        question.setQuestionId(questionId);
        question.setQuestionOrder(questionOrder);
        question.setQuestionText(questionText);
        question.setAnswerText(answerText);
        question.setMaxLength(maxLength);
        question.setLengthUnit(lengthUnit);
        question.setIsSpaceIncluded(isSpaceIncluded);
        question.setQuestionType(questionType);

        return question;
    }
}