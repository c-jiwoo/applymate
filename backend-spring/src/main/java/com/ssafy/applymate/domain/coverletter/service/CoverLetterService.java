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

	int createCoverLetter(Long userId, CoverLetterCreateRequest request);
	List<CoverLetterResponse> getCoverLetterList(Long userId);
	CoverLetterDetailResponse getCoverLetter(Long userId, Long coverLetterId);
	int updateCoverLetter(Long userId, Long coverLetterId, CoverLetterUpdateRequest request);
	int deleteCoverLetter(Long userId, Long coverLetterId);
	
	int addQuestion(Long userId, Long coverLetterId, CoverLetterQuestionCreateRequest request);
	List<CoverLetterQuestionResponse> getQuestionList(Long userId, Long coverLetterId);
	int updateQuestion(Long userId, Long coverLetterId, Long questionId, CoverLetterQuestionUpdateRequest request);
	int deleteQuestion(Long userId, Long coverLetterId, Long questionId);
	
	CoverLetterQuestionAnalyzeResponse analyzeQuestion(Long userId, Long coverLetterId, Long questionId);
	
	List<CoverLetterSimilarQuestionResponse> getSimilarQuestions(Long userId, Long coverLetterId, Long questionId);
	
}
