package com.ssafy.applymate.domain.job.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ssafy.applymate.domain.job.dto.response.JobAiBatchResponse;
import com.ssafy.applymate.domain.job.dto.response.JobAiResultResponse;
import com.ssafy.applymate.domain.job.mapper.JobMapper;
import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;

@ExtendWith(MockitoExtension.class)
class AdminJobBatchAnalysisServiceTest {

    @Mock
    private JobMapper jobMapper;

    @Mock
    private AdminJobService adminJobService;

    private AdminJobBatchAnalysisService batchAnalysisService;

    @BeforeEach
    void setUp() {
        batchAnalysisService = new AdminJobBatchAnalysisService(jobMapper, adminJobService);
    }

    @Test
    void 한_공고의_AI_분석이_실패해도_나머지_공고를_계속_처리한다() {
        when(jobMapper.findJobIdsForAiAnalysis(20)).thenReturn(List.of(1L, 2L, 3L));
        when(adminJobService.analyzeJob(1L)).thenReturn(
                JobAiResultResponse.builder().jobId(1L).build());
        when(adminJobService.analyzeJob(3L)).thenReturn(
                JobAiResultResponse.builder().jobId(3L).build());
        doThrow(new ApplyMateException(ErrorCode.GMS_REQUEST_FAILED))
                .when(adminJobService).analyzeJob(2L);

        JobAiBatchResponse response = batchAnalysisService.analyzePendingJobs(20);

        verify(adminJobService).analyzeJob(1L);
        verify(adminJobService).analyzeJob(2L);
        verify(adminJobService).analyzeJob(3L);
        assertThat(response.getRequestedCount()).isEqualTo(3);
        assertThat(response.getSuccessCount()).isEqualTo(2);
        assertThat(response.getFailureCount()).isEqualTo(1);
        assertThat(response.getResults().get(1).getCode()).isEqualTo("GMS_999");
    }

    @Test
    void limit은_1에서_100_사이여야_한다() {
        assertThatThrownBy(() -> batchAnalysisService.analyzePendingJobs(0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> batchAnalysisService.analyzePendingJobs(101))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
