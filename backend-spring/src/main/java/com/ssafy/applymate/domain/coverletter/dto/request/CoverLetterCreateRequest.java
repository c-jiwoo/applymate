package com.ssafy.applymate.domain.coverletter.dto.request;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetter;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "자기소개서 생성 요청")
public class CoverLetterCreateRequest {

    @Schema(description = "사용자 ID", example = "1")
    private Long userId; // TODO: Auth 기능 연결 후 제거하고 로그인 사용자 정보에서 가져오기

    @Schema(description = "채용공고 ID", example = "null")
    private Long jobId;

    @Schema(description = "기업명", example = "네이버")
    private String companyName;

    @Schema(description = "지원 직무", example = "백엔드 개발")
    private String position;

    @Schema(description = "마감일", example = "2026-06-30T23:59:00")
    private LocalDateTime deadline;

    @Schema(description = "자기소개서 상태", example = "DRAFT")
    private CoverLetterStatus status;

    public CoverLetter toEntity() {
    	
        CoverLetter coverLetter = new CoverLetter();

        coverLetter.setUserId(userId);
        coverLetter.setJobId(jobId);
        coverLetter.setCompanyName(companyName);
        coverLetter.setPosition(position);
        coverLetter.setDeadline(deadline);
        coverLetter.setStatus(status);

        return coverLetter;
    }
}