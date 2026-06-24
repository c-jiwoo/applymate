package com.ssafy.applymate.domain.file.dto.request;

import com.ssafy.applymate.domain.file.entity.FileType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "파일 유형 수정 요청")
public class FileTypeUpdateRequest {

    @Schema(description = "파일 유형", example = "RESUME")
    private FileType fileType;
}