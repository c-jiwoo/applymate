package com.ssafy.applymate.domain.file.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ssafy.applymate.domain.file.dto.request.FileTypeUpdateRequest;
import com.ssafy.applymate.domain.file.dto.response.FileResourceResponse;
import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.file.entity.File;
import com.ssafy.applymate.domain.file.entity.FileType;

public interface FileService {

    FileResponse uploadFile(Long userId, MultipartFile file, FileType fileType);
    List<FileResponse> getFileList(Long userId);
    FileResourceResponse getFileResource(Long userId, Long fileId);
    void deleteFile(Long userId, Long fileId);
    File getFile(Long userId, Long fileId);
    void validateFileType(Long userId, Long fileId, FileType fileType);
    void updateFileType(Long userId, Long fileId, FileTypeUpdateRequest request);

}
