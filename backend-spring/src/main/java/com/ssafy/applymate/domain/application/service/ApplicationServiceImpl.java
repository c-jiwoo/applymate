package com.ssafy.applymate.domain.application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ssafy.applymate.domain.application.dto.request.ApplicationCreateRequest;
import com.ssafy.applymate.domain.application.dto.request.ApplicationFileConnectRequest;
import com.ssafy.applymate.domain.application.dto.request.ApplicationStatusUpdateRequest;
import com.ssafy.applymate.domain.application.dto.response.ApplicationResponse;
import com.ssafy.applymate.domain.application.entity.Application;
import com.ssafy.applymate.domain.application.mapper.ApplicationFileMapper;
import com.ssafy.applymate.domain.application.mapper.ApplicationMapper;
import com.ssafy.applymate.domain.coverletter.dto.response.CoverLetterDetailResponse;
import com.ssafy.applymate.domain.coverletter.service.CoverLetterService;
import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.file.entity.File;
import com.ssafy.applymate.domain.file.entity.FileType;
import com.ssafy.applymate.domain.file.mapper.FileMapper;
import com.ssafy.applymate.domain.file.service.FileService;
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationMapper applicationMapper;
    private final CoverLetterService coverLetterService;
    private final ApplicationFileMapper applicationFileMapper;
    private final FileMapper fileMapper;
    private final FileService fileService;

    @Override
    @Transactional
    public Long createApplication(Long userId, ApplicationCreateRequest request) {

        if (request.getCompanyName() == null || request.getCompanyName().isBlank()) {
            throw new ApplyMateException(ErrorCode.INVALID_APPLICATION_COMPANY_NAME);
        }

        if (request.getApplicationStatus() == null) {
            throw new ApplyMateException(ErrorCode.INVALID_APPLICATION_STATUS);
        }

        Application application = request.toEntity(userId);

        int result = applicationMapper.insertApplication(application);

        if (result == 0) {
            throw new ApplyMateException(ErrorCode.APPLICATION_CREATE_FAILED);
        }

        return application.getApplicationId();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplicationList(Long userId) {

        return applicationMapper.selectApplicationList(userId)
                .stream()
                .map(ApplicationResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public void updateApplicationStatus(Long userId, Long applicationId, ApplicationStatusUpdateRequest request) {
    	
    	if (request.getApplicationStatus() == null) {
    	    throw new ApplyMateException(ErrorCode.INVALID_APPLICATION_STATUS);
    	}

        Application application = applicationMapper.selectApplication(userId, applicationId);

        if (application == null) {
            throw new ApplyMateException(ErrorCode.APPLICATION_NOT_FOUND);
        }

        applicationMapper.updateApplicationStatus(
                userId,
                applicationId,
                request.getApplicationStatus()
        );
    }

    @Override
    @Transactional
    public void deleteApplication(Long userId, Long applicationId) {

        Application application = applicationMapper.selectApplication(userId, applicationId);

        if (application == null) {
            throw new ApplyMateException(ErrorCode.APPLICATION_NOT_FOUND);
        }
        
        applicationFileMapper.deleteApplicationFilesByApplicationId(applicationId);

        applicationMapper.deleteApplication(userId, applicationId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public CoverLetterDetailResponse getApplicationCoverLetter(Long userId, Long applicationId) {

        Application application = applicationMapper.selectApplication(userId, applicationId);

        if (application == null) {
            throw new ApplyMateException(ErrorCode.APPLICATION_NOT_FOUND);
        }

        if (application.getCoverLetterId() == null) {
            throw new ApplyMateException(ErrorCode.COVER_LETTER_NOT_FOUND);
        }

        return coverLetterService.getCoverLetter(userId, application.getCoverLetterId());
    }
    
    @Override
    @Transactional
    public void connectApplicationFile(Long userId, Long applicationId, ApplicationFileConnectRequest request) {

        Application application = applicationMapper.selectApplication(userId, applicationId);

        if (application == null) {
            throw new ApplyMateException(ErrorCode.APPLICATION_NOT_FOUND);
        }

        File file = fileMapper.selectFile(userId, request.getFileId());

        if (file == null) {
            throw new ApplyMateException(ErrorCode.FILE_NOT_FOUND);
        }

        int exists = applicationFileMapper.existsApplicationFile(applicationId, request.getFileId());

        if (exists > 0) {
            throw new ApplyMateException(ErrorCode.APPLICATION_FILE_ALREADY_EXISTS);
        }

        int result = applicationFileMapper.insertApplicationFile(applicationId, request.getFileId());

        if (result == 0) {
            throw new ApplyMateException(ErrorCode.APPLICATION_FILE_CONNECT_FAILED);
        }
    }

    @Override
    @Transactional
    public FileResponse uploadAndConnectApplicationFile(
            Long userId,
            Long applicationId,
            MultipartFile multipartFile,
            FileType fileType
    ) {
        Application application = applicationMapper.selectApplication(userId, applicationId);

        if (application == null) {
            throw new ApplyMateException(ErrorCode.APPLICATION_NOT_FOUND);
        }

        FileResponse fileResponse = fileService.uploadFile(userId, multipartFile, fileType);

        int result = applicationFileMapper.insertApplicationFile(applicationId, fileResponse.getFileId());

        if (result == 0) {
            throw new ApplyMateException(ErrorCode.APPLICATION_FILE_CONNECT_FAILED);
        }

        return fileResponse;
    }

    @Override
    @Transactional
    public void disconnectApplicationFile(Long userId, Long applicationId, Long fileId) {

        Application application = applicationMapper.selectApplication(userId, applicationId);

        if (application == null) {
            throw new ApplyMateException(ErrorCode.APPLICATION_NOT_FOUND);
        }

        File file = fileMapper.selectFile(userId, fileId);

        if (file == null) {
            throw new ApplyMateException(ErrorCode.FILE_NOT_FOUND);
        }

        int result = applicationFileMapper.deleteApplicationFile(applicationId, fileId);

        if (result == 0) {
            throw new ApplyMateException(ErrorCode.APPLICATION_FILE_NOT_FOUND);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<FileResponse> getApplicationFileList(Long userId, Long applicationId) {

        Application application = applicationMapper.selectApplication(userId, applicationId);

        if (application == null) {
            throw new ApplyMateException(ErrorCode.APPLICATION_NOT_FOUND);
        }

        return applicationFileMapper.selectApplicationFileList(userId, applicationId)
                .stream()
                .map(FileResponse::from)
                .toList();
    }
}