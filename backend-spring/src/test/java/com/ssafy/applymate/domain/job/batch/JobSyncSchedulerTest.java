package com.ssafy.applymate.domain.job.batch;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JobSyncSchedulerTest {

    @Mock
    private JobSyncService jobSyncService;

    @InjectMocks
    private JobSyncScheduler jobSyncScheduler;

    @Test
    void syncPublicRecruitmentJobs_스케줄러가_동기화_서비스를_호출() {
        // given
        when(jobSyncService.syncJobs())
                .thenReturn(new JobSyncResult(1, 2, 0));

        // when
        jobSyncScheduler.syncPublicRecruitmentJobs();

        // then
        verify(jobSyncService).syncJobs();
    }
}