package com.ssafy.applymate.domain.resume.dto.request;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "자격증 등록/수정 요청")
public class ResumeCertificationRequest {

    @Schema(description = "자격증명", example = "SQLD")
    @NotBlank(message = "자격증명은 필수입니다.")
    @Size(max = 100, message = "자격증명은 100자 이하로 입력해주세요.")
    private String name;

    @Schema(description = "발급기관", example = "한국데이터산업진흥원")
    @Size(max = 100, message = "발급기관은 100자 이하로 입력해주세요.")
    private String issuer;

    @Schema(description = "취득일", example = "2025-05-30")
    private LocalDate acquiredDate;

    @Schema(description = "만료일", example = "2027-05-30")
    private LocalDate expirationDate;

    @Schema(description = "자격증 번호", example = "SQLD-2025-000001")
    @Size(max = 100, message = "자격증 번호는 100자 이하로 입력해주세요.")
    private String certificationNo;

}
