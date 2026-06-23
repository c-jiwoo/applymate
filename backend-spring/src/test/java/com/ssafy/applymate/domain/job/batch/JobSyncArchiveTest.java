package com.ssafy.applymate.domain.job.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.applymate.domain.job.dto.external.PublicRecruitmentItem;
import com.ssafy.applymate.domain.job.dto.external.PublicRecruitmentListResponse;
import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobSource;
import com.ssafy.applymate.domain.job.entity.JobSyncChange;
import com.ssafy.applymate.domain.job.mapper.JobMapper;
import com.ssafy.applymate.domain.job.mapper.JobSyncChangeMapper;

@ExtendWith(MockitoExtension.class)
class JobSyncArchiveTest {

    @Mock
    private JobOpenApiClient jobOpenApiClient;
    @Mock
    private PublicRecruitmentJobConverter converter;
    @Mock
    private JobMapper jobMapper;
    @Mock
    private JobSyncChangeMapper jobSyncChangeMapper;

    private JobSyncService jobSyncService;

    @BeforeEach
    void setUp() {
        jobSyncService = new JobSyncService(
                jobOpenApiClient,
                converter,
                jobMapper,
                jobSyncChangeMapper,
                new ObjectMapper());
    }

    @Test
    void 보관_공고의_외부_변경은_jobs를_덮어쓰지_않고_이력으로_저장한다() {
        PublicRecruitmentItem item = validItem();
        PublicRecruitmentListResponse response = response(item);
        Job archived = job("기존 제목");
        archived.setJobId(1L);
        archived.setDeletedAt(LocalDateTime.now());
        Job incoming = job("변경된 제목");

        when(jobOpenApiClient.fetchList(1, 10)).thenReturn(response);
        when(converter.toJob(item)).thenReturn(incoming);
        when(jobMapper.findBySourceSiteAndExternalJobId(JobSource.PUBLIC_DATA_RECRUITMENT, "100")).thenReturn(archived);

        JobSyncResult result = jobSyncService.syncJobsOnce(1, 10);

        ArgumentCaptor<JobSyncChange> captor = ArgumentCaptor.forClass(JobSyncChange.class);
        verify(jobSyncChangeMapper).insert(captor.capture());
        verify(jobMapper, never()).updateFromOpenApi(any());
        assertThat(captor.getValue().getTitle()).isEqualTo("변경된 제목");
        assertThat(captor.getValue().getChangedFields()).contains("title");
        assertThat(result.updateCount()).isEqualTo(1);
    }

    @Test
    void 보관_공고의_최신_변경과_같으면_중복_이력을_저장하지_않는다() {
        PublicRecruitmentItem item = validItem();
        Job archived = job("삭제 당시 제목");
        archived.setJobId(1L);
        archived.setDeletedAt(LocalDateTime.now());
        Job incoming = job("최신 제목");
        JobSyncChange latest = JobSyncChange.from(1L, incoming, "[\"title\"]");

        when(jobOpenApiClient.fetchList(1, 10)).thenReturn(response(item));
        when(converter.toJob(item)).thenReturn(incoming);
        when(jobMapper.findBySourceSiteAndExternalJobId(JobSource.PUBLIC_DATA_RECRUITMENT, "100")).thenReturn(archived);
        when(jobSyncChangeMapper.findLatestByJobId(1L)).thenReturn(latest);

        JobSyncResult result = jobSyncService.syncJobsOnce(1, 10);

        verify(jobSyncChangeMapper, never()).insert(any());
        assertThat(result.skipCount()).isEqualTo(1);
    }

    private PublicRecruitmentItem validItem() {
        PublicRecruitmentItem item = new PublicRecruitmentItem();
        item.setRecrutPblntSn(100L);
        item.setInstNm("회사");
        item.setRecrutPbancTtl("공고");
        return item;
    }

    private PublicRecruitmentListResponse response(PublicRecruitmentItem item) {
        PublicRecruitmentListResponse response = new PublicRecruitmentListResponse();
        response.setResult(List.of(item));
        return response;
    }

    private Job job(String title) {
        Job job = new Job();
        job.setExternalJobId("100");
        job.setSourceSite(JobSource.PUBLIC_DATA_RECRUITMENT);
        job.setCompanyName("회사");
        job.setTitle(title);
        return job;
    }
}
