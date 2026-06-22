package com.ssafy.applymate.domain.application.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ssafy.applymate.domain.application.dto.request.ApplicationCreateRequest;
import com.ssafy.applymate.domain.application.dto.request.ApplicationFileConnectRequest;
import com.ssafy.applymate.domain.application.dto.request.ApplicationStatusUpdateRequest;
import com.ssafy.applymate.domain.application.dto.response.ApplicationResponse;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterDetailResponse;
import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.file.entity.FileType;

public interface ApplicationService {

    Long createApplication(Long userId, ApplicationCreateRequest request);
    List<ApplicationResponse> getApplicationList(Long userId);
    void updateApplicationStatus(Long userId, Long applicationId, ApplicationStatusUpdateRequest request);
    void deleteApplication(Long userId, Long applicationId);
    
    CoverLetterDetailResponse getApplicationCoverLetter(Long userId, Long applicationId);
    
    FileResponse uploadAndConnectApplicationFile(
            Long userId,
            Long applicationId,
            MultipartFile multipartFile,
            FileType fileType
    );
    void connectApplicationFile(Long userId, Long applicationId, ApplicationFileConnectRequest request);
    void disconnectApplicationFile(Long userId, Long applicationId, Long fileId);
    List<FileResponse> getApplicationFileList(Long userId, Long applicationId);
    
}