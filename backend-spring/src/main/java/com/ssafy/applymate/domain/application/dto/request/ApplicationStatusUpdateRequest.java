package com.ssafy.applymate.domain.application.dto.request;

import com.ssafy.applymate.domain.application.entity.ApplicationStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "지원 상태 변경 요청")
public class ApplicationStatusUpdateRequest {

    @Schema(description = "변경할 지원 상태", example = "SUBMITTED")
    private ApplicationStatus applicationStatus;
}