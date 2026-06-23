package com.ssafy.applymate.domain.coverletter.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterCreateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterDraftUpdateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterQuestionCreateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterQuestionUpdateRequest;
import com.ssafy.applymate.domain.coverletter.dto.request.CoverLetterUpdateRequest;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterDetailResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterDraftResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterExperienceRecommendationResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterQuestionAnalyzeResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterQuestionResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterSimilarQuestionResponse;
import com.ssafy.applymate.domain.coverletter.service.CoverLetterService;
import com.ssafy.applymate.domain.file.entity.FileType;
import com.ssafy.applymate.global.security.CustomUserDetails;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "CoverLetter", description = "자기소개서 관리 API")
@RestController
@RequestMapping("/cover-letters")
@RequiredArgsConstructor
public class CoverLetterController {

    private final CoverLetterService coverLetterService;

    @Operation(summary = "자기소개서 생성", description = "새로운 자기소개서를 생성합니다.")
    @PostMapping
    public ResponseEntity<Long> createCoverLetter(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
    		@RequestParam(required = false) Long applicationId,
    		@RequestBody CoverLetterCreateRequest request) {

        if (request.getStatus() == null) {
            return ResponseEntity.badRequest().build();
        }
        
        Long coverLetterId = coverLetterService.createCoverLetter(userDetails.getUserId(), applicationId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(coverLetterId);  // 201 Created + coverLetterId 반환
    }

    @Operation(summary = "자기소개서 목록 조회", description = "사용자 ID 기준으로 자기소개서 목록을 조회합니다.")
    @GetMapping
    public ResponseEntity<List<CoverLetterResponse>> getCoverLetterList(
    		@AuthenticationPrincipal CustomUserDetails userDetails) {

        List<CoverLetterResponse> coverLetters = coverLetterService.getCoverLetterList(userDetails.getUserId());

        return ResponseEntity.ok(coverLetters);
    }

    @Operation(summary = "자기소개서 상세 조회", description = "자기소개서 ID로 자기소개서 상세 정보를 조회합니다.")
    @GetMapping("/{coverLetterId}")
    public ResponseEntity<CoverLetterDetailResponse> getCoverLetter(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
    		@PathVariable Long coverLetterId) {

        CoverLetterDetailResponse coverLetter = coverLetterService.getCoverLetter(userDetails.getUserId(), coverLetterId);

        return ResponseEntity.ok(coverLetter);
    }

    @Operation(summary = "자기소개서 수정", description = "자기소개서 ID로 자기소개서 정보를 수정합니다.")
    @PatchMapping("/{coverLetterId}")
    public ResponseEntity<Void> updateCoverLetter(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long coverLetterId,
            @RequestBody CoverLetterUpdateRequest request) {

        coverLetterService.updateCoverLetter(userDetails.getUserId(), coverLetterId, request);

        return ResponseEntity.noContent().build();  // 204 No Content
    }

    @Operation(summary = "자기소개서 삭제", description = "자기소개서 ID로 자기소개서를 논리 삭제합니다.")
    @DeleteMapping("/{coverLetterId}")
    public ResponseEntity<Void> deleteCoverLetter(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
    		@PathVariable Long coverLetterId) {

        coverLetterService.deleteCoverLetter(userDetails.getUserId(), coverLetterId);

        return ResponseEntity.noContent().build();  // 204 No Content
    }

    @Operation(summary = "문항 추가", description = "자기소개서에 문항과 답변을 추가합니다.")
    @PostMapping("/{coverLetterId}/questions")
    public ResponseEntity<Long> addQuestion(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long coverLetterId,
            @RequestBody CoverLetterQuestionCreateRequest request) {

        if (request.getQuestionText() == null || request.getQuestionText().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Long questionId = coverLetterService.addQuestion(userDetails.getUserId(), coverLetterId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(questionId);  // 201 Created + questionId 반환
    }

    @Operation(summary = "문항 목록 조회", description = "자기소개서 ID 기준으로 문항 목록을 조회합니다.")
    @GetMapping("/{coverLetterId}/questions")
    public ResponseEntity<List<CoverLetterQuestionResponse>> getQuestionList(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
    		@PathVariable Long coverLetterId) {

        List<CoverLetterQuestionResponse> questions = coverLetterService.getQuestionList(userDetails.getUserId(), coverLetterId);

        return ResponseEntity.ok(questions);
    }

    @Operation(summary = "문항 수정", description = "문항 ID로 문항 내용과 답변 정보를 수정합니다.")
    @PatchMapping("/{coverLetterId}/questions/{questionId}")
    public ResponseEntity<Void> updateQuestion(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long coverLetterId,
            @PathVariable Long questionId,
            @RequestBody CoverLetterQuestionUpdateRequest request) {

        coverLetterService.updateQuestion(userDetails.getUserId(), coverLetterId, questionId, request);

        return ResponseEntity.noContent().build();  // 204 No Content
    }

    @Operation(summary = "문항 삭제", description = "문항 ID로 자기소개서 문항을 논리 삭제합니다.")
    @DeleteMapping("/{coverLetterId}/questions/{questionId}")
    public ResponseEntity<Void> deleteQuestion(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long coverLetterId,
            @PathVariable Long questionId) {

        coverLetterService.deleteQuestion(userDetails.getUserId(), coverLetterId, questionId);

        return ResponseEntity.noContent().build();  // 204 No Content
    }
    
    @Operation(summary = "문항 유형 분석", description = "AI를 활용해 자기소개서 문항 유형을 분석합니다.")
    @PostMapping("/{coverLetterId}/questions/{questionId}/analyze")
    public ResponseEntity<CoverLetterQuestionAnalyzeResponse> analyzeQuestion(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long coverLetterId,
            @PathVariable Long questionId) {
    	
        CoverLetterQuestionAnalyzeResponse response =
                coverLetterService.analyzeQuestion(userDetails.getUserId(), coverLetterId, questionId);

        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "유사 문항 조회", description = "AI를 활용해 기준 문항과 유사한 문항을 조회합니다.")
    @GetMapping("/{coverLetterId}/questions/{questionId}/similar")
    public ResponseEntity<List<CoverLetterSimilarQuestionResponse>> getSimilarQuestions(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long coverLetterId,
            @PathVariable Long questionId) {

        List<CoverLetterSimilarQuestionResponse> response =
                coverLetterService.getSimilarQuestions(userDetails.getUserId(), coverLetterId, questionId);

        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "문항 기반 경험 추천", description = "자기소개서 문항 내용과 사용자의 경험 목록을 기반으로 해당 문항에 활용하기 좋은 경험을 AI로 추천합니다.")
    @PostMapping("/{coverLetterId}/questions/{questionId}/recommendations")
    public ResponseEntity<List<CoverLetterExperienceRecommendationResponse>> recommendExperiences(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
    		@PathVariable Long coverLetterId,
    		@PathVariable Long questionId
    ) {
    	List<CoverLetterExperienceRecommendationResponse> responses =
    			coverLetterService.recommendExperiences(
    					userDetails.getUserId(),
    					coverLetterId,
    					questionId
    			);

    	return ResponseEntity.ok(responses);
    }
    
    @Operation(summary = "문항 초안 생성", description = "유사 문항 추천 결과와 추천 경험을 기반으로 자기소개서 문항 초안을 생성합니다.")
    @PostMapping("/{coverLetterId}/questions/{questionId}/drafts")
    public ResponseEntity<CoverLetterDraftResponse> generateDraft(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long coverLetterId,
            @PathVariable Long questionId
    ) {
        CoverLetterDraftResponse response = coverLetterService.generateDraft(
                userDetails.getUserId(),
                coverLetterId,
                questionId
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @Operation(summary = "문항 초안 목록 조회", description = "특정 자기소개서 문항에 생성된 초안 목록을 조회합니다.")
    @GetMapping("/{coverLetterId}/questions/{questionId}/drafts")
    public ResponseEntity<List<CoverLetterDraftResponse>> getDraftList(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long coverLetterId,
            @PathVariable Long questionId
    ) {
        List<CoverLetterDraftResponse> responses = coverLetterService.getDraftList(
                userDetails.getUserId(),
                coverLetterId,
                questionId
        );

        return ResponseEntity.ok(responses);
    }
    
    @Operation(summary = "문항 초안 수정/재생성", description = "기존 자기소개서 초안을 사용자의 요청에 맞게 수정하거나 재생성합니다.")
    @PatchMapping("/{coverLetterId}/questions/{questionId}/drafts/{draftId}")
    public ResponseEntity<CoverLetterDraftResponse> updateDraft(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long coverLetterId,
            @PathVariable Long questionId,
            @PathVariable Long draftId,
            @RequestBody CoverLetterDraftUpdateRequest request
    ) {
        CoverLetterDraftResponse response = coverLetterService.updateDraft(
                userDetails.getUserId(),
                coverLetterId,
                questionId,
                draftId,
                request
        );

        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "초안을 답변으로 적용", description = "선택한 자기소개서 초안 내용을 해당 문항의 답변으로 저장합니다.")
    @PatchMapping("/{coverLetterId}/questions/{questionId}/drafts/{draftId}/apply")
    public ResponseEntity<Void> applyDraftToAnswer(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long coverLetterId,
            @PathVariable Long questionId,
            @PathVariable Long draftId
    ) {
        coverLetterService.applyDraftToAnswer(
                userDetails.getUserId(),
                coverLetterId,
                questionId,
                draftId
        );

        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "문항 초안 삭제", description = "특정 자기소개서 문항의 초안을 삭제합니다.")
    @DeleteMapping("/{coverLetterId}/questions/{questionId}/drafts/{draftId}")
    public ResponseEntity<Void> deleteDraft(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long coverLetterId,
            @PathVariable Long questionId,
            @PathVariable Long draftId
    ) {
        coverLetterService.deleteDraft(
                userDetails.getUserId(),
                coverLetterId,
                questionId,
                draftId
        );

        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "자기소개서 증빙자료 업로드 및 연결", description = "파일을 업로드한 뒤 해당 자기소개서의 증빙자료로 연결합니다.")
    @PostMapping(value = "/{coverLetterId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Long> uploadAndConnectFile(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
    		@PathVariable Long coverLetterId,
    		@RequestParam("file") MultipartFile file,
    		@RequestParam("fileType") FileType fileType) {
    	
    	Long fileId = coverLetterService.uploadAndConnectFile(
    			userDetails.getUserId(),
    			coverLetterId,
    			file,
    			fileType
    	);

    	return ResponseEntity.status(HttpStatus.CREATED).body(fileId);
    }

    @Operation(summary = "자기소개서 증빙자료 연결", description = "이미 업로드된 파일을 해당 자기소개서의 증빙자료로 연결합니다.")
    @PostMapping("/{coverLetterId}/files/{fileId}")
    public ResponseEntity<Void> connectFile(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
    		@PathVariable Long coverLetterId,
    		@PathVariable Long fileId) {
    	
    	coverLetterService.connectFile(
    			userDetails.getUserId(),
    			coverLetterId,
    			fileId
    	);

    	return ResponseEntity.noContent().build();
    }

    @Operation(summary = "자기소개서 증빙자료 연결 해제", description = "해당 자기소개서와 파일의 연결만 해제합니다.")
    @DeleteMapping("/{coverLetterId}/files/{fileId}")
    public ResponseEntity<Void> disconnectFile(
    		@AuthenticationPrincipal CustomUserDetails userDetails,
    		@PathVariable Long coverLetterId,
    		@PathVariable Long fileId) {
    	
    	coverLetterService.disconnectFile(
    			userDetails.getUserId(),
    			coverLetterId,
    			fileId
    	);

    	return ResponseEntity.noContent().build();
    }
    
}