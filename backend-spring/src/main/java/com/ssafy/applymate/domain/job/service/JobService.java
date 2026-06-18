package com.ssafy.applymate.domain.job.service;

import java.util.List;

import com.ssafy.applymate.domain.job.dto.response.JobDetailResponse;
import com.ssafy.applymate.domain.job.dto.response.JobListResponse;
import com.ssafy.applymate.domain.job.entity.RecruitmentStatus;

public interface JobService {

	List<JobListResponse> getJobList(RecruitmentStatus recruitmentStatus);

	JobDetailResponse getJobDetail(Long jobId);
	
}
