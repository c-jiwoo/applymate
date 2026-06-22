package com.ssafy.applymate.domain.job.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ssafy.applymate.domain.job.dto.response.JobAiBatchItemResponse;
import com.ssafy.applymate.domain.job.dto.response.JobAiBatchResponse;
import com.ssafy.applymate.domain.job.mapper.JobMapper;
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminJobBatchAnalysisService {

    private final JobMapper jobMapper;
    private final AdminJobService adminJobService;

    public JobAiBatchResponse analyzePendingJobs(int limit) {
        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException("limit은 1 이상 100 이하여야 합니다.");
        }

        List<Long> jobIds = jobMapper.findJobIdsForAiAnalysis(limit);
        List<JobAiBatchItemResponse> results = new ArrayList<>();
        int successCount = 0;

        for (Long jobId : jobIds) {
            try {
                adminJobService.analyzeJob(jobId);
                successCount++;
                results.add(JobAiBatchItemResponse.builder()
                        .jobId(jobId)
                        .success(true)
                        .build());
            } catch (ApplyMateException e) {
                results.add(JobAiBatchItemResponse.builder()
                        .jobId(jobId)
                        .success(false)
                        .code(e.getErrorCode().getCode())
                        .message(e.getErrorCode().getMessage())
                        .build());
            } catch (RuntimeException e) {
                results.add(JobAiBatchItemResponse.builder()
                        .jobId(jobId)
                        .success(false)
                        .code(ErrorCode.INTERNAL_SERVER_ERROR.getCode())
                        .message(ErrorCode.INTERNAL_SERVER_ERROR.getMessage())
                        .build());
            }
        }

        return JobAiBatchResponse.builder()
                .requestedCount(jobIds.size())
                .successCount(successCount)
                .failureCount(jobIds.size() - successCount)
                .results(results)
                .build();
    }
}
