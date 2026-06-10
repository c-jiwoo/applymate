package com.ssafy.applymate.domain.coverletter.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterCreateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterQuestionCreateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterQuestionUpdateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterUpdateRequest;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterDetailResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterQuestionResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterResponse;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetter;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestion;
import com.ssafy.applymate.domain.coverletter.mapper.CoverLetterMapper;
import com.ssafy.applymate.domain.coverletter.mapper.CoverLetterQuestionMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CoverLetterServiceImpl implements CoverLetterService {

	private final CoverLetterMapper coverLetterMapper;
	private final CoverLetterQuestionMapper questionMapper;
	
	@Override
	@Transactional
	public int createCoverLetter(CoverLetterCreateRequest request) {
		
		CoverLetter coverLetter = request.toEntity();
		
		return coverLetterMapper.insertCoverLetter(coverLetter);		
	}

	@Override
	@Transactional(readOnly = true)
	public List<CoverLetterResponse> getCoverLetterList(Long userId) {
		
		List<CoverLetter> coverLetters = coverLetterMapper.selectCoverLetterList(userId);
		
		return coverLetters.stream()
				.map(CoverLetterResponse::from)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public CoverLetterDetailResponse getCoverLetter(Long coverLetterId) {
		
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetter(coverLetterId);
		
		if(coverLetter == null) {
			return null;
		}
		
		List<CoverLetterQuestion> questions = questionMapper.selectQuestionList(coverLetterId);
		
		List<CoverLetterQuestionResponse> questionResponses = questions.stream()
				.map(CoverLetterQuestionResponse::from)
				.toList();
		
		return CoverLetterDetailResponse.of(coverLetter, questionResponses);
	}

	@Override
	@Transactional
	public int updateCoverLetter(Long coverLetterId, CoverLetterUpdateRequest request) {
		
		CoverLetter coverLetter = request.toEntity(coverLetterId);
		
		return coverLetterMapper.updateCoverLetter(coverLetter);
	}

	@Override
	@Transactional
	public int deleteCoverLetter(Long coverLetterId) {
		
		questionMapper.deleteQuestionsByCoverLetterId(coverLetterId);
		
		return coverLetterMapper.deleteCoverLetter(coverLetterId);
	}

	@Override
	@Transactional
	public int addQuestion(Long coverLetterId, CoverLetterQuestionCreateRequest request) {
		
		CoverLetterQuestion question = request.toEntity(coverLetterId);
		
		return questionMapper.insertQuestion(question);
	}

	@Override
	@Transactional(readOnly = true)
	public List<CoverLetterQuestionResponse> getQuestionList(Long coverLetterId) {
		
		List<CoverLetterQuestion> questions = questionMapper.selectQuestionList(coverLetterId);
		
		return questions.stream()
				.map(CoverLetterQuestionResponse::from)
				.toList();
	}

	@Override
	@Transactional
	public int updateQuestion(Long questionId, CoverLetterQuestionUpdateRequest request) {
		
		CoverLetterQuestion question = request.toEntity(questionId);
		
		return questionMapper.updateQuestion(question);
	}

	@Override
	@Transactional
	public int deleteQuestion(Long questionId) {
		return questionMapper.deleteQuestion(questionId);
	}

}
