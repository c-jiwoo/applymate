package com.ssafy.applymate.domain.coverletter.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import com.ssafy.applymate.domain.coverletter.entity.CoverLetter;
import com.ssafy.applymate.domain.coverletter.entity.CoverLetterStatus;
import com.ssafy.applymate.domain.file.dto.response.FileResponse;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CoverLetterDetailResponse {

	private Long coverLetterId;
    private Long jobId;

    private String companyName;
    private String position;
    private LocalDateTime deadline;

    private CoverLetterStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<CoverLetterQuestionResponse> questions;
    
    private List<FileResponse> files;
    
    public static CoverLetterDetailResponse of(CoverLetter coverLetter, List<CoverLetterQuestionResponse> questions, List<FileResponse> files) {

        return CoverLetterDetailResponse.builder()
                .coverLetterId(coverLetter.getCoverLetterId())
                .jobId(coverLetter.getJobId())
                .companyName(coverLetter.getCompanyName())
                .position(coverLetter.getPosition())
                .deadline(coverLetter.getDeadline())
                .status(coverLetter.getStatus())
                .createdAt(coverLetter.getCreatedAt())
                .updatedAt(coverLetter.getUpdatedAt())
                .questions(questions)
                .files(files)
                .build();
    }
	
}
