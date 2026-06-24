package com.ssafy.applymate.domain.job.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.applymate.domain.job.dto.request.JobSearchRequest;
import com.ssafy.applymate.domain.job.dto.response.JobDetailResponse;
import com.ssafy.applymate.domain.job.dto.response.JobListResponse;
import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobAiResult;
import com.ssafy.applymate.domain.job.mapper.JobMapper;
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JobServiceImpl implements JobService {

	private final JobMapper jobMapper;
	private final JobQualificationMatchService qualificationMatchService;

	@Override
	public List<JobListResponse> getJobList(JobSearchRequest request) {
		if (request == null) {
			request = new JobSearchRequest();
		}

		List<Job> jobs = jobMapper.findApprovedJobs(request);
			
		if (jobs.isEmpty()) {
			return List.of();
		}
			
		List<Long> jobIds = jobs.stream()
				.map(Job::getJobId)
				.toList();
			
		List<JobAiResult> aiResults = jobMapper.findAiResultsByJobIds(jobIds);
			
		Map<Long, JobAiResult> aiResultMap = aiResults.stream()
				.collect(Collectors.toMap(
						JobAiResult::getJobId,
						aiResult -> aiResult
						));
			
		return jobs.stream()
				.map(job -> JobListResponse.from(job, aiResultMap.get(job.getJobId())))
				.toList();
	}


	@Override
	public JobDetailResponse getJobDetail(Long jobId) {
		return getJobDetail(jobId, null);
	}

	@Override
	public JobDetailResponse getJobDetail(Long jobId, Long userId) {
		Job job = jobMapper.findApprovedJobById(jobId);
		
		if (job == null) {
			throw new ApplyMateException(ErrorCode.JOB_NOT_FOUND);
		}
		
		JobAiResult aiResult = jobMapper.findAiResultByJobId(jobId);
		
		return JobDetailResponse.from(job, aiResult, qualificationMatchService.match(userId, job, aiResult));
	}
	
}
