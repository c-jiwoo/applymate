package com.ssafy.applymate.domain.job.controller;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.applymate.domain.job.dto.request.JobSearchRequest;
import com.ssafy.applymate.domain.job.dto.response.JobDetailResponse;
import com.ssafy.applymate.domain.job.dto.response.JobListResponse;
import com.ssafy.applymate.domain.job.service.JobService;
import com.ssafy.applymate.global.security.CustomUserDetails;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Job", description = "채용공고 API")
@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

	private final JobService jobService;
	
	@Operation(summary = "공고 목록 조회")
	@GetMapping
	public ResponseEntity<List<JobListResponse>> getJobList(@ParameterObject JobSearchRequest request) {
	    List<JobListResponse> list = jobService.getJobList(request);
	    return ResponseEntity.ok(list);
	}

	
	@Operation(summary = "공고 상세 조회")
	@GetMapping("/{jobId}")
	public ResponseEntity<JobDetailResponse> getJobDetail(
	        @Parameter(description = "채용공고 ID", example = "1")
	        @PathVariable Long jobId,
	        @AuthenticationPrincipal CustomUserDetails userDetails) {
		Long userId = userDetails != null ? userDetails.getUserId() : null;
		return ResponseEntity.ok(jobService.getJobDetail(jobId, userId));
	}
	
}
