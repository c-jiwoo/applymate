package com.ssafy.applymate.domain.coverletter.service;

import java.util.List;

import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterCreateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterQuestionCreateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterQuestionUpdateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterUpdateRequest;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterDetailResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterQuestionAnalyzeResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterQuestionResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterSimilarQuestionResponse;

public interface CoverLetterService {

	int createCoverLetter(CoverLetterCreateRequest request);
	List<CoverLetterResponse> getCoverLetterList(Long userId);
	CoverLetterDetailResponse getCoverLetter(Long coverLetterId);
	int updateCoverLetter(Long coverLetterId, CoverLetterUpdateRequest request);
	int deleteCoverLetter(Long coverLetterId);
	
	int addQuestion(Long coverLetterId, CoverLetterQuestionCreateRequest request);
	List<CoverLetterQuestionResponse> getQuestionList(Long coverLetterId);
	int updateQuestion(Long questionId, CoverLetterQuestionUpdateRequest request);
	int deleteQuestion(Long questionId);
	
	CoverLetterQuestionAnalyzeResponse analyzeQuestion(Long questionId);
	
	List<CoverLetterSimilarQuestionResponse> getSimilarQuestions(Long questionId);
	
}
