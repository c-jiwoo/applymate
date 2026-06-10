package com.ssafy.applymate.domain.coverletter.dto.request;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetter;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "자기소개서 수정 요청")
public class CoverLetterUpdateRequest {

    @Schema(description = "채용공고 ID", example = "null")
    private Long jobId;

    @Schema(description = "기업명", example = "카카오")
    private String companyName;

    @Schema(description = "지원 직무", example = "백엔드 개발")
    private String position;

    @Schema(description = "마감일", example = "2026-07-15T23:59:00")
    private LocalDateTime deadline;

    @Schema(description = "자기소개서 상태", example = "COMPLETED")
    private CoverLetterStatus status;

    public CoverLetter toEntity(Long coverLetterId) {
    	
        CoverLetter coverLetter = new CoverLetter();

        coverLetter.setCoverLetterId(coverLetterId);
        coverLetter.setJobId(jobId);
        coverLetter.setCompanyName(companyName);
        coverLetter.setPosition(position);
        coverLetter.setDeadline(deadline);
        coverLetter.setStatus(status);

        return coverLetter;
    }
}