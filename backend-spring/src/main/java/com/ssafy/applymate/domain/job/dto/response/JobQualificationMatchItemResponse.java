package com.ssafy.applymate.domain.job.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JobQualificationMatchItemResponse {

    private String category;
    private String keyword;
    private String evidence;
}
