package com.ssafy.applymate.domain.coverletter.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterCreateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterQuestionCreateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterQuestionUpdateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterUpdateRequest;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterDetailResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterExperienceRecommendationResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterQuestionAnalyzeResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterQuestionResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterSimilarQuestionResponse;
import com.ssafy.applymate.domain.file.entity.FileType;

public interface CoverLetterService {

	Long createCoverLetter(Long userId, Long applicationId, CoverLetterCreateRequest request);
	List<CoverLetterResponse> getCoverLetterList(Long userId);
	CoverLetterDetailResponse getCoverLetter(Long userId, Long coverLetterId);
	void updateCoverLetter(Long userId, Long coverLetterId, CoverLetterUpdateRequest request);
	void deleteCoverLetter(Long userId, Long coverLetterId);
	
	Long addQuestion(Long userId, Long coverLetterId, CoverLetterQuestionCreateRequest request);
	List<CoverLetterQuestionResponse> getQuestionList(Long userId, Long coverLetterId);
	void updateQuestion(Long userId, Long coverLetterId, Long questionId, CoverLetterQuestionUpdateRequest request);
	void deleteQuestion(Long userId, Long coverLetterId, Long questionId);
	
	CoverLetterQuestionAnalyzeResponse analyzeQuestion(Long userId, Long coverLetterId, Long questionId);
	
	List<CoverLetterSimilarQuestionResponse> getSimilarQuestions(Long userId, Long coverLetterId, Long questionId);
	
	List<CoverLetterExperienceRecommendationResponse> recommendExperiences(Long userId, Long coverLetterId, Long questionId);
	
	Long uploadAndConnectFile(Long userId, Long coverLetterId, MultipartFile file, FileType fileType);
    void connectFile(Long userId, Long coverLetterId, Long fileId);
    void disconnectFile(Long userId, Long coverLetterId, Long fileId);
	
}
