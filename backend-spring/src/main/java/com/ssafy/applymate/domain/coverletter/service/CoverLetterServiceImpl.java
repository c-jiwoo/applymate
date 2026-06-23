package com.ssafy.applymate.domain.coverletter.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.applymate.domain.application.mapper.ApplicationMapper;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterCreateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterQuestionCreateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterQuestionUpdateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterUpdateRequest;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterAiResultResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterDetailResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterExperienceRecommendationResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterQuestionAnalyzeResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterQuestionResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterSimilarQuestionResponse;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetter;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterAiResult;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterAiResultStatus;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterAiResultType;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestion;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterQuestionType;
import com.ssafy.applymate.domain.coverletter.mapper.CoverLetterFileMapper;
import com.ssafy.applymate.domain.coverletter.mapper.CoverLetterMapper;
import com.ssafy.applymate.domain.coverletter.mapper.CoverLetterQuestionMapper;
import com.ssafy.applymate.domain.experience.entity.Experience;
import com.ssafy.applymate.domain.experience.mapper.ExperienceMapper;
import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.file.entity.File;
import com.ssafy.applymate.domain.file.entity.FileType;
import com.ssafy.applymate.domain.file.mapper.FileMapper;
import com.ssafy.applymate.domain.file.service.FileService;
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
	private final CoverLetterFileMapper coverLetterFileMapper;
	private final FileMapper fileMapper;
	private final FileService fileService;
	private final ExperienceMapper experienceMapper;
	private final ObjectMapper objectMapper;
	
	@Value("${gms.embedding.model}")
	private String embeddingModel;
	
	@Override
	@Transactional
	public Long createCoverLetter(Long userId, Long applicationId, CoverLetterCreateRequest request) {
		
		CoverLetter coverLetter = request.toEntity(userId);
		
		coverLetterMapper.insertCoverLetter(coverLetter);
		
		if(applicationId != null) {
			int result = applicationMapper.updateApplicationCoverLetter(
					userId,
					applicationId,
					coverLetter.getCoverLetterId()
			);

			if(result == 0) {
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
		
		List<Long> questionIds = questions.stream()
				.map(CoverLetterQuestion::getQuestionId)
				.toList();
		
		List<CoverLetterAiResult> aiResults = questionIds.isEmpty()
				? List.of()
				: questionMapper.selectAiResultsByQuestionIds(questionIds);
		
		Map<Long, List<CoverLetterAiResultResponse>> aiResultMap = createAiResultResponseMap(aiResults);
		
		List<CoverLetterQuestionResponse> questionResponses = questions.stream()
				.map(question -> CoverLetterQuestionResponse.from(
						question,
						aiResultMap.getOrDefault(question.getQuestionId(), List.of())
				))
				.toList();
		
		return CoverLetterDetailResponse.of(coverLetter, questionResponses);
	}

	@Override
	@Transactional
	public void updateCoverLetter(Long userId, Long coverLetterId, CoverLetterUpdateRequest request) {
		
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

		if(coverLetter == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
		}
		
		CoverLetter updateCoverLetter = request.toEntity(coverLetterId);
		
		coverLetterMapper.updateCoverLetter(updateCoverLetter);
	}

	@Override
	@Transactional
	public void deleteCoverLetter(Long userId, Long coverLetterId) {
		
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

		if(coverLetter == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
		}
		
		questionMapper.deleteQuestionsByCoverLetterId(coverLetterId);
		
		coverLetterMapper.deleteCoverLetter(coverLetterId);
	}

	@Override
	@Transactional
	public Long addQuestion(Long userId, Long coverLetterId, CoverLetterQuestionCreateRequest request) {
		
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

		if(coverLetter == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
		}
		
		CoverLetterQuestion question = request.toEntity(coverLetterId);
		
		questionMapper.insertQuestion(question);
		
		CoverLetterQuestionAnalyzeResponse analyzeResult =
				analyzeQuestionAndSaveResult(userId, coverLetterId, question.getQuestionId(), false);
		
		if(analyzeResult == null) {
			saveFailedAiResult(
					question.getQuestionId(),
					CoverLetterAiResultType.SIMILAR_QUESTIONS,
					"문항 유형 분석 실패로 유사 문항 추천을 실행하지 못했습니다."
			);
			
			return question.getQuestionId();
		}
		
		updateQuestionEmbedding(coverLetterId, question.getQuestionId());
		
		saveSimilarQuestionsResult(userId, coverLetterId, question.getQuestionId(), false);
		
		return question.getQuestionId();
	}

	@Override
	@Transactional(readOnly = true)
	public List<CoverLetterQuestionResponse> getQuestionList(Long userId, Long coverLetterId) {
		
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

		if(coverLetter == null) {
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

		if(coverLetter == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
		}

		CoverLetterQuestion originQuestion = questionMapper.selectQuestionByCoverLetterId(coverLetterId, questionId);

		if(originQuestion == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_QUESTION_NOT_FOUND);
		}
		
		CoverLetterQuestion question = request.toEntity(questionId);
		
		questionMapper.updateQuestion(question);
		
		CoverLetterQuestionAnalyzeResponse analyzeResult =
				analyzeQuestionAndSaveResult(userId, coverLetterId, questionId, false);
		
		if(analyzeResult == null) {
	        saveFailedAiResult(
	                questionId,
	                CoverLetterAiResultType.SIMILAR_QUESTIONS,
	                "문항 유형 분석 실패로 유사 문항 추천을 실행하지 못했습니다."
	        );

	        return;
	    }
		
		updateQuestionEmbedding(coverLetterId, questionId);
		
		saveSimilarQuestionsResult(userId, coverLetterId, questionId, false);

	}

	@Override
	@Transactional
	public void deleteQuestion(Long userId, Long coverLetterId, Long questionId) {
		
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

		if(coverLetter == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
		}

		CoverLetterQuestion question = questionMapper.selectQuestionByCoverLetterId(coverLetterId, questionId);

		if(question == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_QUESTION_NOT_FOUND);
		}
		
		questionMapper.deleteQuestion(questionId);
	}
	
	@Override
	@Transactional
	public CoverLetterQuestionAnalyzeResponse analyzeQuestion(Long userId, Long coverLetterId, Long questionId) {

		return analyzeQuestionAndSaveResult(userId, coverLetterId, questionId, true);
	}
	
	@Override
	@Transactional
	public List<CoverLetterSimilarQuestionResponse> getSimilarQuestions(Long userId, Long coverLetterId, Long questionId) {

		return saveSimilarQuestionsResult(userId, coverLetterId, questionId, true);
	}

	private CoverLetterQuestionAnalyzeResponse analyzeQuestionAndSaveResult(
			Long userId,
			Long coverLetterId,
			Long questionId,
			boolean throwOnFail
	) {
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

		if(coverLetter == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
		}

		CoverLetterQuestion question = questionMapper.selectQuestionByCoverLetterId(coverLetterId, questionId);

		if(question == null) {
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

				반환 형식:
				{
				  "questionType": "MOTIVATION"
				}

				문항:
				%s
				""".formatted(question.getQuestionText());

		try {
			String aiResult = gmsClient.chat(developerMessage, userMessage);

			if(aiResult == null || aiResult.isBlank()) {
				throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
			}

			ObjectMapper objectMapper = new ObjectMapper();

			Map<String, Object> resultMap = objectMapper.readValue(aiResult, Map.class);

			String questionTypeValue = (String) resultMap.get("questionType");
			CoverLetterQuestionType questionType = CoverLetterQuestionType.valueOf(questionTypeValue);

			question.setQuestionType(questionType);
			questionMapper.updateQuestionType(question);

			saveAiResult(
					questionId,
					CoverLetterAiResultType.QUESTION_ANALYSIS,
					CoverLetterAiResultStatus.SUCCESS,
					createQuestionAnalysisSuccessJson(questionType)
			);

			return CoverLetterQuestionAnalyzeResponse.builder()
					.questionId(questionId)
					.questionType(questionType)
					.keywords(List.of())
					.reason(null)
					.build();

		} catch (Exception e) {
			saveFailedAiResult(
					questionId,
					CoverLetterAiResultType.QUESTION_ANALYSIS,
					"문항 유형 분석에 실패했습니다."
			);

			if(throwOnFail) {
				throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
			}

			return null;
		}
	}
	
	private List<CoverLetterSimilarQuestionResponse> saveSimilarQuestionsResult(
			Long userId,
			Long coverLetterId,
			Long questionId,
			boolean throwOnFail
	) {
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

		if(coverLetter == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
		}

		CoverLetterQuestion baseQuestion = questionMapper.selectQuestionByCoverLetterId(coverLetterId, questionId);

		if(baseQuestion == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_QUESTION_NOT_FOUND);
		}

		if(baseQuestion.getQuestionType() == null) {
			saveAiResult(
					questionId,
					CoverLetterAiResultType.SIMILAR_QUESTIONS,
					CoverLetterAiResultStatus.EMPTY,
					createSimilarQuestionsEmptyJson()
			);

			return List.of();
		}

		List<CoverLetterQuestion> candidates =
				questionMapper.selectSimilarQuestionCandidates(
						baseQuestion.getQuestionId(),
						baseQuestion.getQuestionType(),
						userId
				);
		
		if(candidates.isEmpty()) {
		    saveAiResult(
		            questionId,
		            CoverLetterAiResultType.SIMILAR_QUESTIONS,
		            CoverLetterAiResultStatus.EMPTY,
		            createSimilarQuestionsEmptyJson()
		    );

		    return List.of();
		}

		try {
			
		    ensureQuestionEmbedding(coverLetterId, baseQuestion);

		    List<Double> baseEmbedding = parseEmbedding(baseQuestion.getEmbeddingJson());

		    List<CoverLetterSimilarQuestionResponse> similarQuestions = new ArrayList<>();

		    for (CoverLetterQuestion candidate : candidates) {
		        ensureQuestionEmbedding(candidate.getCoverLetterId(), candidate);

		        List<Double> candidateEmbedding = parseEmbedding(candidate.getEmbeddingJson());

		        double similarity = cosineSimilarity(baseEmbedding, candidateEmbedding);
		        int similarityScore = (int) Math.round(similarity * 100);

		        if (similarityScore < 60) {
		            continue;
		        }

		        CoverLetterSimilarQuestionResponse response =
		                CoverLetterSimilarQuestionResponse.builder()
		                        .questionId(candidate.getQuestionId())
		                        .coverLetterId(candidate.getCoverLetterId())
		                        .questionText(candidate.getQuestionText())
		                        .answerText(candidate.getAnswerText())
		                        .questionType(candidate.getQuestionType())
		                        .similarityScore(similarityScore)
		                        .reason(null)
		                        .build();

		        similarQuestions.add(response);
		    }

		    similarQuestions.sort((a, b) ->
		            Integer.compare(b.getSimilarityScore(), a.getSimilarityScore())
		    );

		    if (similarQuestions.size() > 5) {
		        similarQuestions = similarQuestions.subList(0, 5);
		    }

		    CoverLetterAiResultStatus status = similarQuestions.isEmpty()
		            ? CoverLetterAiResultStatus.EMPTY
		            : CoverLetterAiResultStatus.SUCCESS;

		    String resultJson = similarQuestions.isEmpty()
		            ? createSimilarQuestionsEmptyJson()
		            : createSimilarQuestionsSuccessJson(similarQuestions);

		    saveAiResult(
		            questionId,
		            CoverLetterAiResultType.SIMILAR_QUESTIONS,
		            status,
		            resultJson
		    );

		    return similarQuestions;

		} catch (Exception e) {
		    saveFailedAiResult(
		            questionId,
		            CoverLetterAiResultType.SIMILAR_QUESTIONS,
		            "유사 문항 추천에 실패했습니다."
		    );

		    if(throwOnFail) {
		        throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
		    }

		    return List.of();
		}
	}
	
	private void ensureQuestionEmbedding(Long coverLetterId, CoverLetterQuestion question) {
	    if(question.getEmbeddingJson() != null && !question.getEmbeddingJson().isBlank()) {
	        return;
	    }

	    updateQuestionEmbedding(coverLetterId, question.getQuestionId());

	    CoverLetterQuestion updatedQuestion =
	            questionMapper.selectQuestionByCoverLetterId(coverLetterId, question.getQuestionId());

	    question.setEmbeddingJson(updatedQuestion.getEmbeddingJson());
	    question.setEmbeddingModel(updatedQuestion.getEmbeddingModel());
	}

	private List<Double> parseEmbedding(String embeddingJson) {
	    try {
	        return objectMapper.readValue(
	                embeddingJson,
	                new TypeReference<List<Double>>() {}
	        );
	    } catch (Exception e) {
	        throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
	    }
	}

	private double cosineSimilarity(List<Double> a, List<Double> b) {
	    if(a == null || b == null || a.isEmpty() || b.isEmpty() || a.size() != b.size()) {
	        return 0.0;
	    }

	    double dot = 0.0;
	    double normA = 0.0;
	    double normB = 0.0;

	    for(int i = 0; i < a.size(); i++) {
	        dot += a.get(i) * b.get(i);
	        normA += a.get(i) * a.get(i);
	        normB += b.get(i) * b.get(i);
	    }

	    if(normA == 0.0 || normB == 0.0) {
	        return 0.0;
	    }

	    return dot / (Math.sqrt(normA) * Math.sqrt(normB));
	}
	
	private void updateQuestionEmbedding(Long coverLetterId, Long questionId) {
		
	    CoverLetterQuestion question = questionMapper.selectQuestionByCoverLetterId(coverLetterId, questionId);

	    if(question == null) {
	        throw new ApplyMateException(ErrorCode.COVER_LETTER_QUESTION_NOT_FOUND);
	    }

	    String input = buildEmbeddingInput(question);

	    List<Double> embedding = gmsClient.createEmbedding(input);

	    if(embedding == null || embedding.isEmpty()) {
	        throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
	    }

	    try {
	        question.setEmbeddingJson(objectMapper.writeValueAsString(embedding));
	        question.setEmbeddingModel(embeddingModel);

	        questionMapper.updateQuestion(question);

	    } catch (Exception e) {
	        throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
	    }
	    
	}

	private String buildEmbeddingInput(CoverLetterQuestion question) {
	    return """
	            문항유형: %s
	            문항: %s
	            답변: %s
	            """.formatted(
	            question.getQuestionType(),
	            question.getQuestionText(),
	            question.getAnswerText() == null ? "" : question.getAnswerText()
	    );
	}
	
	@Override
	@Transactional(readOnly = true)
	public List<CoverLetterExperienceRecommendationResponse> recommendExperiences(
			Long userId,
			Long coverLetterId,
			Long questionId
	) {
		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

		if(coverLetter == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
		}

		CoverLetterQuestion question = questionMapper.selectQuestionByCoverLetterId(coverLetterId, questionId);

		if(question == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_QUESTION_NOT_FOUND);
		}

		List<Experience> experiences = experienceMapper.findAllByUserId(userId);

		if(experiences.isEmpty()) {
			return List.of();
		}

		String developerMessage =
				"당신은 자기소개서 문항에 적합한 경험을 추천하는 전문가입니다. 반드시 JSON 배열만 반환하세요.";

		String userMessage = createExperienceRecommendationPrompt(question, experiences);

		String aiResult = gmsClient.chat(developerMessage, userMessage);

		if(aiResult == null || aiResult.isBlank()) {
			throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
		}

		try {
			ObjectMapper objectMapper = new ObjectMapper();

			CoverLetterExperienceRecommendationResponse[] responses =
					objectMapper.readValue(aiResult, CoverLetterExperienceRecommendationResponse[].class);

			return Arrays.asList(responses);

		} catch (Exception e) {
			throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
		}
	}
	
	private String createExperienceRecommendationPrompt(
			CoverLetterQuestion question,
			List<Experience> experiences
	) {
		String experienceText = experiences.stream()
				.map(experience -> """
						{
						  "experienceId": %d,
						  "title": "%s",
						  "experienceType": "%s",
						  "description": "%s",
						  "startDate": "%s",
						  "endDate": "%s",
						  "isOngoing": "%s"
						}
						""".formatted(
						experience.getExperienceId(),
						experience.getTitle(),
						experience.getExperienceType(),
						experience.getDescription(),
						experience.getStartDate(),
						experience.getEndDate(),
						experience.getOngoing()
				))
				.collect(Collectors.joining(",\n"));

		return """
				다음 자기소개서 문항에 가장 적합한 사용자 경험을 추천하세요.

				반환은 반드시 JSON 배열만 하세요.
				설명 문장, 마크다운, 코드블록은 쓰지 마세요.

				추천 기준:
				1. 문항의 핵심 의도와 직접적으로 관련 있는 경험을 우선 추천하세요.
				2. 경험의 구체성, 직무 관련성, 문제 해결 과정, 성과를 기준으로 판단하세요.
				3. 관련성이 높은 경험만 추천하세요.
				4. 관련성이 낮은 경험은 제외하세요.
				5. 최대 5개까지만 추천하세요.
				6. relevanceScore는 0부터 100 사이의 정수로 작성하세요.

				반환 형식:
				[
				  {
				    "experienceId": 1,
				    "title": "ICT 해커톤",
				    "relevanceScore": 90,
				    "reason": "문제 해결 과정과 프로젝트 경험을 설명하기에 적합합니다.",
				    "usageSuggestion": "문제 상황, 해결 방식, 결과 순서로 답변에 활용하면 좋습니다."
				  }
				]

				자기소개서 문항:
				{
				  "questionId": %d,
				  "questionText": "%s",
				  "questionType": "%s"
				}

				사용자 경험 목록:
				[
				%s
				]
				""".formatted(
				question.getQuestionId(),
				question.getQuestionText(),
				question.getQuestionType(),
				experienceText
		);
	}
	
	@Override
	@Transactional
	public Long uploadAndConnectFile(Long userId, Long coverLetterId, MultipartFile file, FileType fileType) {

		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

		if(coverLetter == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
		}

		FileResponse uploadedFile = fileService.uploadFile(userId, file, fileType);
		
		Long fileId = uploadedFile.getFileId();

		if(coverLetterFileMapper.existsCoverLetterFile(coverLetterId, fileId)) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_FILE_ALREADY_EXISTS);
		}

		coverLetterFileMapper.insertCoverLetterFile(coverLetterId, fileId);

		return fileId;
	}

	@Override
	@Transactional
	public void connectFile(Long userId, Long coverLetterId, Long fileId) {

		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

		if(coverLetter == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
		}

		File file = fileMapper.selectFile(userId, fileId);

		if(file == null) {
			throw new ApplyMateException(ErrorCode.FILE_NOT_FOUND);
		}

		if(coverLetterFileMapper.existsCoverLetterFile(coverLetterId, fileId)) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_FILE_ALREADY_EXISTS);
		}

		coverLetterFileMapper.insertCoverLetterFile(coverLetterId, fileId);
	}

	@Override
	@Transactional
	public void disconnectFile(Long userId, Long coverLetterId, Long fileId) {

		CoverLetter coverLetter = coverLetterMapper.selectCoverLetterByUserId(userId, coverLetterId);

		if(coverLetter == null) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
		}

		File file = fileMapper.selectFile(userId, fileId);

		if(file == null) {
			throw new ApplyMateException(ErrorCode.FILE_NOT_FOUND);
		}

		int result = coverLetterFileMapper.deleteCoverLetterFile(coverLetterId, fileId);

		if(result == 0) {
			throw new ApplyMateException(ErrorCode.COVER_LETTER_FILE_NOT_FOUND);
		}
	}

	private void saveAiResult(
			Long questionId,
			CoverLetterAiResultType resultType,
			CoverLetterAiResultStatus resultStatus,
			String resultJson
	) {
		questionMapper.deleteAiResultByQuestionIdAndType(questionId, resultType);

		CoverLetterAiResult aiResult = new CoverLetterAiResult();
		aiResult.setQuestionId(questionId);
		aiResult.setResultType(resultType);
		aiResult.setResultStatus(resultStatus);
		aiResult.setResultJson(resultJson);

		int result = questionMapper.insertAiResult(aiResult);

		if(result == 0) {
			throw new ApplyMateException(ErrorCode.INTERNAL_SERVER_ERROR);
		}
	}

	private void saveFailedAiResult(
			Long questionId,
			CoverLetterAiResultType resultType,
			String errorMessage
	) {
		saveAiResult(
				questionId,
				resultType,
				CoverLetterAiResultStatus.FAILED,
				createFailedJson(resultType, errorMessage)
		);
	}

	private String createQuestionAnalysisSuccessJson(CoverLetterQuestionType questionType) {
		try {
			ObjectMapper objectMapper = new ObjectMapper();

			Map<String, Object> result = new HashMap<>();
			result.put("questionType", questionType.name());

			return objectMapper.writeValueAsString(result);

		} catch (Exception e) {
			throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
		}
	}

	private String createSimilarQuestionsEmptyJson() {
		try {
			ObjectMapper objectMapper = new ObjectMapper();

			Map<String, Object> result = new HashMap<>();
			result.put("items", List.of());

			return objectMapper.writeValueAsString(result);

		} catch (Exception e) {
			throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
		}
	}

	private String createSimilarQuestionsSuccessJson(List<CoverLetterSimilarQuestionResponse> similarQuestions) {
		try {
			ObjectMapper objectMapper = new ObjectMapper();

			Map<String, Object> result = new HashMap<>();
			result.put("items", similarQuestions);

			return objectMapper.writeValueAsString(result);

		} catch (Exception e) {
			throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
		}
	}

	private String createFailedJson(
			CoverLetterAiResultType resultType,
			String errorMessage
	) {
		try {
			ObjectMapper objectMapper = new ObjectMapper();

			Map<String, Object> result = new HashMap<>();
			result.put("errorMessage", errorMessage);

			return objectMapper.writeValueAsString(result);

		} catch (Exception e) {
			throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
		}
	}

	private Map<Long, List<CoverLetterAiResultResponse>> createAiResultResponseMap(
			List<CoverLetterAiResult> aiResults
	) {
		return aiResults.stream()
				.collect(Collectors.groupingBy(
						CoverLetterAiResult::getQuestionId,
						Collectors.mapping(this::toAiResultResponse, Collectors.toList())
				));
	}

	private CoverLetterAiResultResponse toAiResultResponse(CoverLetterAiResult aiResult) {
		try {
			ObjectMapper objectMapper = new ObjectMapper();

			Map<String, Object> result = aiResult.getResultJson() == null
					? Map.of()
					: objectMapper.readValue(
							aiResult.getResultJson(),
							new TypeReference<Map<String, Object>>() {}
					);

			return CoverLetterAiResultResponse.of(aiResult, result);

		} catch (Exception e) {
			throw new ApplyMateException(ErrorCode.GMS_INVALID_RESPONSE);
		}
	}

}