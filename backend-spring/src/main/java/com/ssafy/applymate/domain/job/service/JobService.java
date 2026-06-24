package com.ssafy.applymate.domain.job.service;

import java.util.List;

import com.ssafy.applymate.domain.job.dto.request.JobSearchRequest;
import com.ssafy.applymate.domain.job.dto.response.JobDetailResponse;
import com.ssafy.applymate.domain.job.dto.response.JobListResponse;

public interface JobService {

	List<JobListResponse> getJobList(JobSearchRequest request);

	JobDetailResponse getJobDetail(Long jobId);

	JobDetailResponse getJobDetail(Long jobId, Long userId);
	
}
