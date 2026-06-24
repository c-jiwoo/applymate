package com.ssafy.applymate.domain.experience.controller;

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

import com.ssafy.applymate.domain.experience.dto.request.ExperienceRequest;
import com.ssafy.applymate.domain.experience.dto.request.TagRequest;
import com.ssafy.applymate.domain.experience.dto.response.ExperienceCreateResponse;
import com.ssafy.applymate.domain.experience.dto.response.ExperienceResponse;
import com.ssafy.applymate.domain.experience.dto.response.TagCreateResponse;
import com.ssafy.applymate.domain.experience.dto.response.TagResponse;
import com.ssafy.applymate.domain.experience.service.ExperienceService;
import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.file.entity.FileType;
import com.ssafy.applymate.global.security.CustomUserDetails;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Experience", description = "사용자 경험 API")
@RestController
@RequestMapping("/experiences")
@RequiredArgsConstructor
public class ExperienceController {

	private final ExperienceService experienceService;

	@Operation(summary = "경험 목록 조회")
	@GetMapping
	public ResponseEntity<List<ExperienceResponse>> getExperienceList(
			@AuthenticationPrincipal CustomUserDetails userDetails) {
		Long userId = userDetails.getUserId();
		return ResponseEntity.ok(experienceService.getExperienceList(userId));
	}

	@Operation(summary = "경험 상세 조회")
	@GetMapping("/{experienceId}")
	public ResponseEntity<ExperienceResponse> getExperience(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable Long experienceId) {
		Long userId = userDetails.getUserId();
		return ResponseEntity.ok(experienceService.getExperience(userId, experienceId));
	}

	@Operation(summary = "경험 등록")
	@PostMapping
	public ResponseEntity<ExperienceCreateResponse> createExperience(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@RequestBody ExperienceRequest request) {
		Long userId = userDetails.getUserId();
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(experienceService.createExperience(userId, request));
	}

	@Operation(summary = "경험 수정")
	@PatchMapping("/{experienceId}")
	public ResponseEntity<Void> updateExperience(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable Long experienceId,
			@RequestBody ExperienceRequest request) {
		Long userId = userDetails.getUserId();
		experienceService.updateExperience(userId, experienceId, request);
		return ResponseEntity.noContent().build();
	}

	@Operation(summary = "경험 삭제")
	@DeleteMapping("/{experienceId}")
	public ResponseEntity<Void> deleteExperience(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable Long experienceId) {
		Long userId = userDetails.getUserId();
		experienceService.deleteExperience(userId, experienceId);
		return ResponseEntity.noContent().build();
	}

	@Operation(summary = "경험 증빙자료 업로드 및 연결")
	@PostMapping(value = "/{experienceId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<FileResponse> uploadAndLinkExperienceFile(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable Long experienceId,
			@RequestParam("file") MultipartFile file,
			@RequestParam("fileType") FileType fileType) {
		Long userId = userDetails.getUserId();
		FileResponse response = experienceService.uploadAndLinkExperienceFile(userId, experienceId, file, fileType);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@Operation(summary = "경험 증빙자료 연결")
	@PostMapping("/{experienceId}/files/{fileId}")
	public ResponseEntity<Void> linkExperienceFile(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable Long experienceId,
			@PathVariable Long fileId) {
		Long userId = userDetails.getUserId();
		experienceService.linkExperienceFile(userId, experienceId, fileId);
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}

	@Operation(summary = "경험 증빙자료 연결 해제")
	@DeleteMapping("/{experienceId}/files/{fileId}")
	public ResponseEntity<Void> unlinkExperienceFile(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable Long experienceId,
			@PathVariable Long fileId) {
		Long userId = userDetails.getUserId();
		experienceService.unlinkExperienceFile(userId, experienceId, fileId);
		return ResponseEntity.noContent().build();
	}

	@Operation(summary = "경험 태그 연결")
	@PostMapping("/{experienceId}/tags/{tagId}")
	public ResponseEntity<Void> createExperienceTag(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable Long experienceId,
			@PathVariable Long tagId) {
		Long userId = userDetails.getUserId();
		experienceService.createExperienceTag(userId, experienceId, tagId);
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}

	@Operation(summary = "경험 태그 연결 해제")
	@DeleteMapping("/{experienceId}/tags/{tagId}")
	public ResponseEntity<Void> deleteExperienceTag(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable Long experienceId,
			@PathVariable Long tagId) {
		Long userId = userDetails.getUserId();
		experienceService.deleteExperienceTag(userId, experienceId, tagId);
		return ResponseEntity.noContent().build();
	}
	
	@Operation(summary = "태그 목록 조회")
	@GetMapping("/tags")
	public ResponseEntity<List<TagResponse>> getTagList(
	        @AuthenticationPrincipal CustomUserDetails userDetails
	) {
	    Long userId = userDetails.getUserId();
	    return ResponseEntity.ok(experienceService.getTagList(userId));
	}

	@Operation(summary = "태그 등록")
	@PostMapping("/tags")
	public ResponseEntity<TagCreateResponse> createTag(
	        @AuthenticationPrincipal CustomUserDetails userDetails,
	        @RequestBody TagRequest request
	) {
	    Long userId = userDetails.getUserId();

	    return ResponseEntity
	            .status(HttpStatus.CREATED)
	            .body(experienceService.createTag(userId, request));
	}

	@Operation(summary = "태그 수정")
	@PatchMapping("/tags/{tagId}")
	public ResponseEntity<Void> updateTag(
	        @AuthenticationPrincipal CustomUserDetails userDetails,
	        @PathVariable Long tagId,
	        @RequestBody TagRequest request
	) {
	    Long userId = userDetails.getUserId();
	    experienceService.updateTag(userId, tagId, request);

	    return ResponseEntity.noContent().build();
	}

	@Operation(summary = "태그 삭제")
	@DeleteMapping("/tags/{tagId}")
	public ResponseEntity<Void> deleteTag(
	        @AuthenticationPrincipal CustomUserDetails userDetails,
	        @PathVariable Long tagId
	) {
	    Long userId = userDetails.getUserId();
	    experienceService.deleteTag(userId, tagId);

	    return ResponseEntity.noContent().build();
	}

}
