package com.ssafy.applymate.domain.coverletter.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetterAiResult;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterAiResultType;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestion;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestionType;

@Mapper
public interface CoverLetterQuestionMapper {

	int insertQuestion(CoverLetterQuestion question);
	List<CoverLetterQuestion> selectQuestionList(Long coverLetterId);
	CoverLetterQuestion selectQuestion(Long questionId);
	int updateQuestion(CoverLetterQuestion question);
	int deleteQuestion(Long questionId);
	int deleteQuestionsByCoverLetterId(Long coverLetterId);
	
	// AI가 분석한 문항 유형 저장
	int updateQuestionType(CoverLetterQuestion question);
	
	// 문항 유형이 같은 유사 문항 후보 조회
	List<CoverLetterQuestion> selectSimilarQuestionCandidates(
			@Param("questionId") Long questionId,
	        @Param("questionType") CoverLetterQuestionType questionType,
	        @Param("userId") Long userId
	);
	
	int insertAiResult(CoverLetterAiResult aiResult);
	int deleteAiResultByQuestionIdAndType(
			@Param("questionId") Long questionId,
			@Param("resultType") CoverLetterAiResultType resultType
	);
	List<CoverLetterAiResult> selectAiResultsByQuestionIds(List<Long> questionIds);
	
	CoverLetterQuestion selectQuestionByCoverLetterId(
	        @Param("coverLetterId") Long coverLetterId,
	        @Param("questionId") Long questionId
	);
}
