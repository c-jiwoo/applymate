package com.ssafy.applymate.domain.job.dto.external;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PublicRecruitmentListResponse {
	
    private int resultCode;
    private String resultMsg;
    private int totalCount;
    private List<PublicRecruitmentItem> result;
    
}
