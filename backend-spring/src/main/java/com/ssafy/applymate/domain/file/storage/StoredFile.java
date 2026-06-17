package com.ssafy.applymate.domain.file.storage;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StoredFile {

    private String originalName;
    private String storedName;
    private String storagePath;
    private String mimeType;
    private Long size;
    
}