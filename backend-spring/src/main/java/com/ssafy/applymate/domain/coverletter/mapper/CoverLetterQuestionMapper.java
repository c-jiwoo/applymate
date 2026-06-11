package com.ssafy.applymate.domain.coverletter.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestion;

@Mapper
public interface CoverLetterQuestionMapper {

	int insertQuestion(CoverLetterQuestion question);
	List<CoverLetterQuestion> selectQuestionList(Long coverLetterId);
	CoverLetterQuestion selectQuestion(Long questionId);
	int updateQuestion(CoverLetterQuestion question);
	int deleteQuestion(Long questionId);
	int deleteQuestionsByCoverLetterId(Long coverLetterId);
	
	int updateQuestionType(CoverLetterQuestion question);
	
}
