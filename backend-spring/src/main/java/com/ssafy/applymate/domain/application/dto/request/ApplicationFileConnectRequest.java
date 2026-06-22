package com.ssafy.applymate.domain.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "지원 제출 파일 연결 요청")
public class ApplicationFileConnectRequest {

    @Schema(description = "연결할 파일 ID", example = "1")
    private Long fileId;
}