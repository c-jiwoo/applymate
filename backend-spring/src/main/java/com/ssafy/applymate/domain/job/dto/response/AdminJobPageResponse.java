package com.ssafy.applymate.domain.job.dto.response;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminJobPageResponse {

    private List<AdminJobListResponse> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}
