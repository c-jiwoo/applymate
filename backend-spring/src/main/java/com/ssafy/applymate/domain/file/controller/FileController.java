package com.ssafy.applymate.domain.file.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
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

import com.ssafy.applymate.domain.file.dto.request.FileTypeUpdateRequest;
import com.ssafy.applymate.domain.file.dto.response.FileResourceResponse;
import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.file.entity.FileType;
import com.ssafy.applymate.domain.file.service.FileService;
import com.ssafy.applymate.global.security.CustomUserDetails;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "File", description = "파일 보관함 API")
@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @Operation(summary = "파일 업로드", description = "현재 로그인한 사용자의 파일을 업로드합니다.")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileResponse> uploadFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam("file") MultipartFile file,
            @RequestParam("fileType") FileType fileType) {

        FileResponse response = fileService.uploadFile(userDetails.getUserId(), file, fileType);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "파일 목록 조회", description = "현재 로그인한 사용자의 파일 목록을 조회합니다.")
    @GetMapping
    public ResponseEntity<List<FileResponse>> getFileList(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        List<FileResponse> response = fileService.getFileList(userDetails.getUserId());

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "파일 내용 확인", description = "파일을 브라우저에서 확인할 수 있도록 반환합니다.")
    @GetMapping("/{fileId}")
    public ResponseEntity<Resource> getFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long fileId) {

        FileResourceResponse response = fileService.getFileResource(userDetails.getUserId(), fileId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(response.getMimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(encodeFileName(response.getOriginalName()))
                                .build()
                                .toString())
                .body(response.getResource());
    }

    @Operation(summary = "파일 다운로드", description = "파일을 첨부파일 형태로 다운로드합니다.")
    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> downloadFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long fileId) {

        FileResourceResponse response = fileService.getFileResource(userDetails.getUserId(), fileId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(response.getMimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(encodeFileName(response.getOriginalName()))
                                .build()
                                .toString())
                .body(response.getResource());
    }

    @Operation(summary = "파일 삭제", description = "파일 ID를 기준으로 현재 로그인한 사용자의 파일을 삭제합니다.")
    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> deleteFile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long fileId) {

        fileService.deleteFile(userDetails.getUserId(), fileId);

        return ResponseEntity.noContent().build();
    }

    private String encodeFileName(String fileName) {
        return URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
    }
    
    @Operation(summary = "파일 유형 수정", description = "파일 보관함에 등록된 파일의 유형을 수정합니다.")
    @PatchMapping("/{fileId}/type")
    public ResponseEntity<Void> updateFileType(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long fileId,
            @RequestBody FileTypeUpdateRequest request
    ) {
        fileService.updateFileType(userDetails.getUserId(), fileId, request);

        return ResponseEntity.noContent().build();
    }
}