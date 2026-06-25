package com.ssafy.applymate.domain.application.dto.request;

import java.time.LocalDateTime;

import com.ssafy.applymate.domain.application.entity.Application;
import com.ssafy.applymate.domain.application.entity.ApplicationStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "지원 이력 등록 요청")
public class ApplicationCreateRequest {

    @Schema(description = "채용공고 ID", example = "null")
    private Long jobId;

    @Schema(description = "자기소개서 ID", example = "null")
    private Long coverLetterId;

    @Schema(description = "회사명", example = "네이버")
    private String companyName;

    @Schema(description = "지원 직무", example = "백엔드 개발")
    private String position;

    @Schema(description = "지원 상태", example = "PREPARING")
    private ApplicationStatus applicationStatus;

    @Schema(description = "지원일", example = "2026-06-22T10:00:00")
    private LocalDateTime appliedAt;

    @Schema(description = "서류 마감일", example = "2026-06-30T23:59:00")
    private LocalDateTime deadline;

    @Schema(description = "메모", example = "자기소개서 작성 후 제출 예정")
    private String memo;

    public Application toEntity(Long userId) {
    	
        Application application = new Application();

        application.setUserId(userId);
        application.setJobId(jobId);
        application.setCoverLetterId(coverLetterId);
        application.setCompanyName(companyName);
        application.setPosition(position);
        application.setApplicationStatus(applicationStatus);
        application.setAppliedAt(appliedAt);
        application.setDeadline(deadline);
        application.setMemo(memo);

        return application;
    }
}
