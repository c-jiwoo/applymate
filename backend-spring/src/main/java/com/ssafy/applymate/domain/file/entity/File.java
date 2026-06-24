package com.ssafy.applymate.domain.file.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class File {

    private Long fileId;
    private Long userId;

    private String originalName;
    private String storedName;
    private String storagePath;
    private FileType fileType;
    private String mimeType;
    private Long size;
    private String fileHash;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}