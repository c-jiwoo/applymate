package com.ssafy.applymate.domain.file.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ssafy.applymate.domain.file.dto.response.FileResourceResponse;
import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.file.entity.FileType;

public interface FileService {

    FileResponse uploadFile(Long userId, MultipartFile file, FileType fileType);
    List<FileResponse> getFileList(Long userId);
    FileResourceResponse getFileResource(Long userId, Long fileId);  // 파일 상세 조회/다운로드
    void deleteFile(Long userId, Long fileId);
    
}