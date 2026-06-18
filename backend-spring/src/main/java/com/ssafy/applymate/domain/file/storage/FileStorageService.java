package com.ssafy.applymate.domain.file.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    StoredFile store(MultipartFile file);
    Resource loadAsResource(String storagePath);
    void delete(String storagePath);
    
}