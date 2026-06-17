package com.ssafy.applymate.domain.experience.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "태그 등록/수정 요청")
public class TagRequest {

    @NotBlank
    @Schema(description = "태그명", example = "금융권")
    private String tagName;
}