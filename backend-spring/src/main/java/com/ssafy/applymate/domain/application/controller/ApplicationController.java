package com.ssafy.applymate.domain.application.controller;

import java.net.URI;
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

import com.ssafy.applymate.domain.application.dto.request.ApplicationCreateRequest;
import com.ssafy.applymate.domain.application.dto.request.ApplicationFileConnectRequest;
import com.ssafy.applymate.domain.application.dto.request.ApplicationStatusUpdateRequest;
import com.ssafy.applymate.domain.application.dto.response.ApplicationResponse;
import com.ssafy.applymate.domain.application.service.ApplicationService;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterDetailResponse;
import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.file.entity.FileType;
import com.ssafy.applymate.global.security.CustomUserDetails;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Application", description = "지원 API")
@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @Operation(summary = "지원 이력 등록", description = "로그인한 사용자의 지원 이력을 등록합니다.")
    @PostMapping
    public ResponseEntity<Long> createApplication(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody ApplicationCreateRequest request) {
    	
        Long applicationId = applicationService.createApplication(userDetails.getUserId(), request);

        return ResponseEntity
                .created(URI.create("/applications/" + applicationId))
                .body(applicationId);
    }

    @Operation(summary = "지원 이력 목록 조회", description = "로그인한 사용자의 지원 이력 목록을 조회합니다.")
    @GetMapping
    public ResponseEntity<List<ApplicationResponse>> getApplicationList(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
    	
        List<ApplicationResponse> response = applicationService.getApplicationList(userDetails.getUserId());

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "지원 상태 변경", description = "지원 이력의 상태를 변경합니다.")
    @PatchMapping("/{applicationId}/status")
    public ResponseEntity<Void> updateApplicationStatus(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long applicationId,
            @RequestBody ApplicationStatusUpdateRequest request) {
    	
        applicationService.updateApplicationStatus(userDetails.getUserId(), applicationId, request);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "지원 이력 삭제", description = "지원 이력을 삭제합니다.")
    @DeleteMapping("/{applicationId}")
    public ResponseEntity<Void> deleteApplication(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long applicationId) {
    	
        applicationService.deleteApplication(userDetails.getUserId(), applicationId);

        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "지원 이력 자기소개서 조회", description = "지원 이력에 연결된 자기소개서를 조회합니다.")
    @GetMapping("/{applicationId}/cover-letter")
    public ResponseEntity<CoverLetterDetailResponse> getApplicationCoverLetter(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long applicationId
    ) {
    	
        CoverLetterDetailResponse response = applicationService.getApplicationCoverLetter(
                userDetails.getUserId(),
                applicationId
        );

        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "지원 제출 파일 연결", description = "파일 보관함에 등록된 파일을 지원 이력에 연결합니다.")
    @PostMapping("/{applicationId}/files")
    public ResponseEntity<Void> connectApplicationFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long applicationId,
            @RequestBody ApplicationFileConnectRequest request
    ) {
    	
        applicationService.connectApplicationFile(userDetails.getUserId(), applicationId, request);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "지원 제출 파일 업로드 및 연결", description = "파일을 업로드한 뒤 해당 지원 이력에 제출 파일로 연결합니다.")
    @PostMapping(value = "/{applicationId}/files/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileResponse> uploadAndConnectApplicationFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long applicationId,
            @RequestParam("file") MultipartFile multipartFile,
            @RequestParam FileType fileType
    ) {
    	
        FileResponse response = applicationService.uploadAndConnectApplicationFile(
                userDetails.getUserId(),
                applicationId,
                multipartFile,
                fileType
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "지원 제출 파일 연결 해제", description = "지원 이력과 제출 파일의 연결을 해제합니다. 파일 자체는 삭제하지 않습니다.")
    @DeleteMapping("/{applicationId}/files/{fileId}")
    public ResponseEntity<Void> disconnectApplicationFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long applicationId,
            @PathVariable Long fileId
    ) {
    	
        applicationService.disconnectApplicationFile(userDetails.getUserId(), applicationId, fileId);

        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "지원 제출 파일 목록 조회", description = "지원 이력에 연결된 제출 파일 목록을 조회합니다.")
    @GetMapping("/{applicationId}/files")
    public ResponseEntity<List<FileResponse>> getApplicationFileList(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long applicationId
    ) {
    	
        List<FileResponse> response = applicationService.getApplicationFileList(
                userDetails.getUserId(),
                applicationId
        );

        return ResponseEntity.ok(response);
    }
}