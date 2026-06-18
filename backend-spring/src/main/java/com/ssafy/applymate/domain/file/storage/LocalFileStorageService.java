package com.ssafy.applymate.domain.file.storage;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;

@Service
public class LocalFileStorageService implements FileStorageService {

    private final Path uploadPath;

    public LocalFileStorageService(@Value("${file.upload-dir:uploads/files}") String uploadDir) {
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public StoredFile store(MultipartFile file) {
    	
        if (file.isEmpty()) {
            throw new ApplyMateException(ErrorCode.EMPTY_FILE);
        }

        try {
            Files.createDirectories(uploadPath);

            String originalName = StringUtils.cleanPath(file.getOriginalFilename());
            
            if (originalName.contains("..")
                    || originalName.contains("/")
                    || originalName.contains("\\")) {
                throw new ApplyMateException(ErrorCode.INVALID_FILE_NAME);
            }
            
            String storedName = UUID.randomUUID() + "_" + originalName;

            Path targetPath = uploadPath.resolve(storedName).normalize();
            
            if (!targetPath.startsWith(uploadPath)) {
                throw new ApplyMateException(ErrorCode.INVALID_FILE_PATH);
            }

            file.transferTo(targetPath);

            return StoredFile.builder()
                    .originalName(originalName)
                    .storedName(storedName)
                    .storagePath(targetPath.toString())
                    .mimeType(file.getContentType())
                    .size(file.getSize())
                    .build();

        } catch (IOException e) {
            throw new ApplyMateException(ErrorCode.FILE_UPLOAD_FAILED);
        }
    }

    @Override
    public Resource loadAsResource(String storagePath) {
    	
        try {
            Path path = Paths.get(storagePath).toAbsolutePath().normalize();
            Resource resource = new UrlResource(path.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new ApplyMateException(ErrorCode.FILE_NOT_FOUND);
            }

            return resource;

        } catch (MalformedURLException e) {
            throw new ApplyMateException(ErrorCode.FILE_READ_FAILED);
        }
    }

    @Override
    public void delete(String storagePath) {
    	
        try {
            Path path = Paths.get(storagePath).toAbsolutePath().normalize();
            Files.deleteIfExists(path);

        } catch (IOException e) {
            throw new ApplyMateException(ErrorCode.FILE_DELETE_FAILED);
        }
    }
}