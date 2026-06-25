package com.ssafy.applymate.domain.file.service;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import com.ssafy.applymate.domain.file.dto.request.FileTypeUpdateRequest;
import com.ssafy.applymate.domain.file.dto.response.FileLinkedItemResponse;
import com.ssafy.applymate.domain.file.dto.response.FileResourceResponse;
import com.ssafy.applymate.domain.file.dto.response.FileResponse;
import com.ssafy.applymate.domain.file.entity.File;
import com.ssafy.applymate.domain.file.entity.FileType;
import com.ssafy.applymate.domain.file.mapper.FileMapper;
import com.ssafy.applymate.domain.file.storage.FileStorageService;
import com.ssafy.applymate.domain.file.storage.StoredFile;
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final FileMapper fileMapper;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public FileResponse uploadFile(Long userId, MultipartFile multipartFile, FileType fileType) {
    	
        byte[] fileBytes;

        try {
            fileBytes = multipartFile.getBytes();
        } catch (IOException e) {
            throw new ApplyMateException(ErrorCode.FILE_UPLOAD_FAILED);
        }

        String fileHash = generateSha256Hash(fileBytes);

        File existingFile = fileMapper.selectFileByUserIdAndFileHash(userId, fileHash);

        if (existingFile != null) {
            if (existingFile.getDeletedAt() != null) {
                StoredFile restoredStoredFile = fileStorageService.store(multipartFile);

                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_ROLLED_BACK) {
                            fileStorageService.delete(restoredStoredFile.getStoragePath());
                        }
                    }
                });

                existingFile.setOriginalName(restoredStoredFile.getOriginalName());
                existingFile.setStoredName(restoredStoredFile.getStoredName());
                existingFile.setStoragePath(restoredStoredFile.getStoragePath());
                existingFile.setFileType(fileType);
                existingFile.setMimeType(restoredStoredFile.getMimeType());
                existingFile.setSize(restoredStoredFile.getSize());
                existingFile.setFileHash(fileHash);
                existingFile.setDeletedAt(null);

                int result = fileMapper.restoreDeletedFile(existingFile);

                if (result == 0) {
                    throw new ApplyMateException(ErrorCode.FILE_UPLOAD_FAILED);
                }

                return FileResponse.from(existingFile);
            }

            if (fileType != null && existingFile.getFileType() != fileType) {
                int result = fileMapper.updateFileType(
                        userId,
                        existingFile.getFileId(),
                        fileType
                );

                if (result == 0) {
                    throw new ApplyMateException(ErrorCode.FILE_UPDATE_FAILED);
                }

                existingFile.setFileType(fileType);
            }

            return FileResponse.from(existingFile);
        }
    	
        StoredFile storedFile = fileStorageService.store(multipartFile);

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    fileStorageService.delete(storedFile.getStoragePath());
                }
            }
        });
        
        File file = new File();
        file.setUserId(userId);
        file.setOriginalName(storedFile.getOriginalName());
        file.setStoredName(storedFile.getStoredName());
        file.setStoragePath(storedFile.getStoragePath());
        file.setFileType(fileType);
        file.setMimeType(storedFile.getMimeType());
        file.setSize(storedFile.getSize());
        file.setFileHash(fileHash);

        int result = fileMapper.insertFile(file);

        if (result == 0) {
            throw new ApplyMateException(ErrorCode.FILE_UPLOAD_FAILED);
        }

        return FileResponse.from(file);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileResponse> getFileList(Long userId) {
        Map<Long, List<FileLinkedItemResponse>> linkedItemsByFileId = fileMapper.selectFileLinkedItems(userId)
                .stream()
                .collect(Collectors.groupingBy(FileLinkedItemResponse::getFileId));

        return fileMapper.selectFileList(userId)
                .stream()
                .map(file -> FileResponse.from(
                        file,
                        linkedItemsByFileId.getOrDefault(file.getFileId(), List.of())
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FileResourceResponse getFileResource(Long userId, Long fileId) {
    	
        File file = findFile(userId, fileId);

        return FileResourceResponse.builder()
                .originalName(file.getOriginalName())
                .mimeType(file.getMimeType())
                .resource(fileStorageService.loadAsResource(file.getStoragePath()))
                .build();
    }

    @Override
    @Transactional
    public void deleteFile(Long userId, Long fileId) {
    	
        File file = findFile(userId, fileId);

        int result = fileMapper.deleteFile(userId, fileId);

        if (result == 0) {
            throw new ApplyMateException(ErrorCode.FILE_DELETE_FAILED);
        }

        fileStorageService.delete(file.getStoragePath());
    }

    @Override
    @Transactional(readOnly = true)
    public File getFile(Long userId, Long fileId) {
        return findFile(userId, fileId);
    }

    @Override
    @Transactional(readOnly = true)
    public void validateFileType(Long userId, Long fileId, FileType fileType) {
        File file = findFile(userId, fileId);

        if (file.getFileType() != fileType) {
            throw new ApplyMateException(ErrorCode.INVALID_FILE_TYPE);
        }
    }

    private File findFile(Long userId, Long fileId) {
    	
        File file = fileMapper.selectFile(userId, fileId);

        if (file == null) {
            throw new ApplyMateException(ErrorCode.FILE_NOT_FOUND);
        }

        return file;
    }
    
    private String generateSha256Hash(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(bytes);

            StringBuilder sb = new StringBuilder();
            for (byte hashByte : hashBytes) {
                sb.append(String.format("%02x", hashByte));
            }

            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new ApplyMateException(ErrorCode.FILE_UPLOAD_FAILED);
        }
    }
    
    @Override
    @Transactional
    public void updateFileType(Long userId, Long fileId, FileTypeUpdateRequest request) {

        if (request.getFileType() == null) {
            throw new ApplyMateException(ErrorCode.INVALID_FILE_TYPE);
        }

        File file = findFile(userId, fileId);

        int result = fileMapper.updateFileType(
                userId,
                file.getFileId(),
                request.getFileType()
        );

        if (result == 0) {
        	throw new ApplyMateException(ErrorCode.FILE_UPDATE_FAILED);
        }
    }
    
}
