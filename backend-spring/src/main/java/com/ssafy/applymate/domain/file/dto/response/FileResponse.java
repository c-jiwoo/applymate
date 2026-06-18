package com.ssafy.applymate.domain.file.dto.response;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.file.entity.File;
import com.ssafy.applymate.domain.file.entity.FileType;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FileResponse {

    private Long fileId;
    
    private String originalName;
    private FileType fileType;
    private Long size;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FileResponse from(File file) {
        return FileResponse.builder()
                .fileId(file.getFileId())
                .originalName(file.getOriginalName())
                .fileType(file.getFileType())
                .size(file.getSize())
                .createdAt(file.getCreatedAt())
                .updatedAt(file.getUpdatedAt())
                .build();
    }
}