package com.ssafy.applymate.domain.coverletter.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CoverLetterQuestion {

	private Long questionId;
	private Long coverLetterId;
	
	private Integer questionOrder;
	private String questionText;
	private String answerText;
	
	private Integer maxLength;
	private String lengthUnit;
	private Boolean isSpaceIncluded;
	private Boolean isCompleted;
	
	private CoverLetterQuestionType questionType;
	
	private String embeddingJson;
	private String embeddingModel;
	
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private LocalDateTime deletedAt;
}
