package com.ssafy.applymate.domain.coverletter.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.applymate.domain.application.mapper.ApplicationMapper;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterCreateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterQuestionCreateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterQuestionUpdateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterUpdateRequest;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterDetailResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterQuestionAnalyzeResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterQuestionResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterSimilarQuestionResponse;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetter;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestion;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestionType;
import com.ssafy.applymate.domain.coverletter.mapper.CoverLetterMapper;
import com.ssafy.applymate.domain.coverletter.mapper.CoverLetterQuestionMapper;
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;
import com.ssafy.applymate.global.gms.GmsClient;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CoverLetterServiceImpl implements CoverLetterService {

	private final CoverLetterMapper coverLetterMapper;
	private final CoverLetterQuestionMapper questionMapper;
	private final GmsClient gmsClient;
	private final ApplicationMapper applicationMapper;
	
	@Override
	@Transactional
	public Long createCoverLetter(Long userId, Long applicationId, CoverLetterCreateRequest request) {
		
		CoverLetter coverLetter = request.toEntity(userId);
		
		coverLetterMapper.insertCoverLetter(coverLetter);
		
		if (applicationId != null) {
	        int result = applicationMapper.updateApplicationCoverLetter(
	                userId,
	                applicationId,
	                coverLetter.getCoverLetterId()
	        );

	        if (result == 0) {
	            throw new ApplyMateException(ErrorCode.APPLICATION_NOT_FOUND);
	        }
	    }
		
		return coverLetter.getCoverLetterId();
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
	public CoverLetterDetailResponse getCoverLetter(Long userId, Long coverLetterId) {
		
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);
		
		if(coverLetter == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
		}
		
		List<CoverLetterQuestion> questions = questionMapper.selectQuestionList(coverLetterId);
		
		List<CoverLetterQuestionResponse> questionResponses = questions.stream()
				.map(CoverLetterQuestionResponse::from)
				.toList();
		
		return CoverLetterDetailResponse.of(coverLetter, questionResponses);
	}

	@Override
	@Transactional
	public void updateCoverLetter(Long userId, Long coverLetterId, CoverLetterUpdateRequest request) {
		
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

	    if (coverLetter == null) {
	    	throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
	    }
		
		CoverLetter updateCoverLetter = request.toEntity(coverLetterId);
		
		coverLetterMapper.updateCoverLetter(updateCoverLetter);
	}

	@Override
	@Transactional
	public void deleteCoverLetter(Long userId, Long coverLetterId) {
		
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

	    if (coverLetter == null) {
	    	throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
	    }
		
		questionMapper.deleteQuestionsByCoverLetterId(coverLetterId);
		
		coverLetterMapper.deleteCoverLetter(coverLetterId);
	}

	@Override
	@Transactional
	public Long addQuestion(Long userId, Long coverLetterId, CoverLetterQuestionCreateRequest request) {
		
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

	    if (coverLetter == null) {
	    	throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
	    }
		
		CoverLetterQuestion question = request.toEntity(coverLetterId);
		
		questionMapper.insertQuestion(question);
		
		return question.getQuestionId();
	}

	@Override
	@Transactional(readOnly = true)
	public List<CoverLetterQuestionResponse> getQuestionList(Long userId, Long coverLetterId) {
		
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

	    if (coverLetter == null) {
	    	throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
	    }
		
		List<CoverLetterQuestion> questions = questionMapper.selectQuestionList(coverLetterId);
		
		return questions.stream()
				.map(CoverLetterQuestionResponse::from)
				.toList();
	}

	@Override
	@Transactional
	public void updateQuestion(Long userId, Long coverLetterId, Long questionId, CoverLetterQuestionUpdateRequest request) {
		
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

	    if (coverLetter == null) {
	    	throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
	    }

	    CoverLetterQuestion originQuestion = questionMapper.selectQuestionByCoverLetterId(coverLetterId, questionId);

	    if (originQuestion == null) {
	    	throw new ApplyMateException(ErrorCode.COVER_LETTER_QUESTION_NOT_FOUND);
	    }
		
		CoverLetterQuestion question = request.toEntity(questionId);
		
		questionMapper.updateQuestion(question);
	}

	@Override
	@Transactional
	public void deleteQuestion(Long userId, Long coverLetterId, Long questionId) {
		
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

	    if (coverLetter == null) {
	    	throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
	    }

	    CoverLetterQuestion question = questionMapper.selectQuestionByCoverLetterId(coverLetterId, questionId);

	    if (question == null) {
	    	throw new ApplyMateException(ErrorCode.COVER_LETTER_QUESTION_NOT_FOUND);
	    }
		
		questionMapper.deleteQuestion(questionId);
	}
	
	@Override
	@Transactional
	public CoverLetterQuestionAnalyzeResponse analyzeQuestion(Long userId, Long coverLetterId, Long questionId) {

		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

	    if (coverLetter == null) {
	    	throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
	    }

	    CoverLetterQuestion question = questionMapper.selectQuestionByCoverLetterId(coverLetterId, questionId);

	    if (question == null) {
	    	throw new ApplyMateException(ErrorCode.COVER_LETTER_QUESTION_NOT_FOUND);
	    }

	    String developerMessage = "당신은 자기소개서 문항을 분석하는 전문가입니다. 반드시 JSON만 반환하세요.";

	    String userMessage = """
	            다음 자기소개서 문항의 유형을 분석하세요.

	            반환은 반드시 JSON만 하세요.
	            설명 문장, 마크다운, 코드블록은 쓰지 마세요.

	            가능한 questionType:
	            MOTIVATION, CAREER_PLAN, EXPERIENCE, STRENGTH, WEAKNESS,
	            COLLABORATION, PROBLEM_SOLVING, CHALLENGE, GROWTH,
	            PERSONALITY, JOB_FIT, COMPANY_FIT, OTHER

	            각 유형의 의미:
	            MOTIVATION: 지원동기
	            CAREER_PLAN: 입사 후 포부, 향후 계획
	            EXPERIENCE: 프로젝트, 활동, 경험 설명
	            STRENGTH: 강점, 역량
	            WEAKNESS: 약점, 단점
	            COLLABORATION: 협업, 팀워크, 갈등 해결
	            PROBLEM_SOLVING: 문제 해결 과정
	            CHALLENGE: 도전, 실패 극복
	            GROWTH: 성장 과정, 가치관 형성
	            PERSONALITY: 성격, 장단점
	            JOB_FIT: 직무 적합성
	            COMPANY_FIT: 회사 이해도, 인재상 적합성
	            OTHER: 위 유형에 명확히 속하지 않는 문항

	            복합 문항일 경우 가장 중심이 되는 대표 유형 하나만 questionType으로 선택하세요.
	            나머지 보조 의도는 keywords에 포함하세요.

	            반환 형식:
	            {
	              "questionType": "MOTIVATION",
	              "keywords": ["지원동기", "직무", "강점"],
	              "reason": "지원 직무 선택 이유와 강점을 함께 묻지만, 중심 의도는 지원동기에 가깝습니다."
	            }

	            문항:
	            %s
	            """.formatted(question.getQuestionText());

	    String aiResult = gmsClient.chat(developerMessage, userMessage);

	    if (aiResult == null || aiResult.isBlank()) {
	    	throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
	    }

	    try {
	        ObjectMapper objectMapper = new ObjectMapper();

	        Map<String, Object> resultMap = objectMapper.readValue(aiResult, Map.class);

	        String questionTypeValue = (String) resultMap.get("questionType");
	        CoverLetterQuestionType questionType = CoverLetterQuestionType.valueOf(questionTypeValue);
	        
	        List<String> keywords = (List<String>) resultMap.get("keywords");
	        String reason = (String) resultMap.get("reason");

	        question.setQuestionType(questionType);
	        questionMapper.updateQuestionType(question);

	        return CoverLetterQuestionAnalyzeResponse.builder()
	                .questionId(questionId)
	                .questionType(questionType)
	                .keywords(keywords)
	                .reason(reason)
	                .build();

	    } catch (Exception e) {
	    	throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
	    }
	}
	
	@Override
	@Transactional(readOnly = true)
	public List<CoverLetterSimilarQuestionResponse> getSimilarQuestions(Long userId, Long coverLetterId, Long questionId) {

		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

	    if (coverLetter == null) {
	    	throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
	    }

	    CoverLetterQuestion baseQuestion = questionMapper.selectQuestionByCoverLetterId(coverLetterId, questionId);

	    if (baseQuestion == null) {
	    	throw new ApplyMateException(ErrorCode.COVER_LETTER_QUESTION_NOT_FOUND);
	    }

	    if (baseQuestion.getQuestionType() == null) {
	        return List.of();
	    }

	    List<CoverLetterQuestion> candidates =
	            questionMapper.selectSimilarQuestionCandidates(
	            		baseQuestion.getQuestionId(),
	            		baseQuestion.getQuestionType(),
	            		userId
	            );

	    if (candidates.isEmpty()) {
	        return List.of();
	    }

	    String developerMessage =
	            "당신은 자기소개서 문항 간 유사도를 판단하는 전문가입니다. 반드시 JSON 배열만 반환하세요.";

	    String userMessage =
	            createSimilarQuestionPrompt(baseQuestion, candidates);

	    // TODO: 유사 문항 조회는 추후 LLM 판단 방식에서 embedding + cosine similarity 방식으로 개선 고려
	    String aiResult = gmsClient.chat(developerMessage, userMessage);

	    if (aiResult == null || aiResult.isBlank()) {
	    	throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
	    }

	    try {
	        ObjectMapper objectMapper = new ObjectMapper();

	        CoverLetterSimilarQuestionResponse[] responses =
	                objectMapper.readValue(aiResult, CoverLetterSimilarQuestionResponse[].class);

	        return Arrays.asList(responses);

	    } catch (Exception e) {
	    	throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
	    }
	}
	
	private String createSimilarQuestionPrompt(
	        CoverLetterQuestion baseQuestion,
	        List<CoverLetterQuestion> candidates) {

	    String candidateText = candidates.stream()
	            .map(question -> """
	                    {
	                      "questionId": %d,
	                      "coverLetterId": %d,
	                      "questionText": "%s",
	                      "answerText": "%s",
	                      "questionType": "%s"
	                    }
	                    """.formatted(
	                    question.getQuestionId(),
	                    question.getCoverLetterId(),
	                    question.getQuestionText(),
	                    question.getAnswerText(),
	                    question.getQuestionType()
	            ))
	            .collect(Collectors.joining(",\n"));

	    return """
	            다음 기준 문항과 후보 문항들의 유사도를 판단하세요.

	            반환은 반드시 JSON 배열만 하세요.
	            설명 문장, 마크다운, 코드블록은 쓰지 마세요.

	            유사도 점수는 0부터 100 사이의 정수로 작성하세요.
	            기준 문항과 의미적으로 유사한 문항만 반환하세요.
	            유사도 점수가 60 미만인 문항은 제외하세요.

	            반환 형식:
	            [
	              {
	                "questionId": 1,
	                "coverLetterId": 2,
	                "questionText": "지원동기와 입사 후 포부를 작성해주세요.",
	                "answerText": "작성된 답변 내용",
	                "questionType": "MOTIVATION",
	                "similarityScore": 85,
	                "reason": "지원동기와 입사 후 계획을 함께 묻는 복합 문항입니다."
	              }
	            ]

	            기준 문항:
	            {
	              "questionId": %d,
	              "coverLetterId": %d,
	              "questionType": "%s",
	              "questionText": "%s"
	            }

	            후보 문항:
	            [
	            %s
	            ]
	            """.formatted(
	            baseQuestion.getQuestionId(),
	            baseQuestion.getCoverLetterId(),
	            baseQuestion.getQuestionType(),
	            baseQuestion.getQuestionText(),
	            candidateText
	    );
	}

}
