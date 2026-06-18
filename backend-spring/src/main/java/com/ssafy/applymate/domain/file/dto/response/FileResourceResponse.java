package com.ssafy.applymate.domain.file.dto.response;

import org.springframework.core.io.Resource;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FileResourceResponse {

    private String originalName;
    private String mimeType;
    
    private Resource resource;
    
}