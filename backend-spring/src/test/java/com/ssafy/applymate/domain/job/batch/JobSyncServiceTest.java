package com.ssafy.applymate.domain.job.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.applymate.domain.job.dto.external.PublicRecruitmentItem;
import com.ssafy.applymate.domain.job.dto.external.PublicRecruitmentListResponse;
import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobApprovalStatus;
import com.ssafy.applymate.domain.job.entity.JobSource;

@SpringBootTest
class JobSyncServiceTest {

	@Autowired
	private JobSyncService jobSyncService;
	
	@Autowired
	private PublicRecruitmentJobConverter converter;

	@Test
	void fetchPublicRecruitments_공공채용공고_목록_조회() {
		PublicRecruitmentListResponse response = jobSyncService.fetchPublicRecruitments(1, 10);

		assertThat(response).isNotNull();
		assertThat(response.getResultCode()).isEqualTo(200);
		assertThat(response.getResultMsg()).contains("성공");
		assertThat(response.getTotalCount()).isGreaterThan(0);
		assertThat(response.getResult()).isNotEmpty();
		assertThat(response.getResult()).hasSize(10);
	}
	
	@Test
	void toJob_공공채용공고_item을_job으로_변환() {
	    // given
	    PublicRecruitmentItem item = new PublicRecruitmentItem();
	    item.setRecrutPblntSn(301770L);
	    item.setInstNm("한국장애인개발원");
	    item.setRecrutPbancTtl("2026년도 채용 공고");
	    item.setPbancBgngYmd("20260617");
	    item.setPbancEndYmd("20260701");

	    // when
	    Job job = converter.toJob(item);

	    // then
	    assertThat(job.getExternalJobId()).isEqualTo("301770");
	    assertThat(job.getCompanyName()).isEqualTo("한국장애인개발원");
	    assertThat(job.getTitle()).isEqualTo("2026년도 채용 공고");
	    assertThat(job.getStartDate()).isEqualTo(LocalDateTime.of(2026, 6, 17, 0, 0));
	    assertThat(job.getEndDate()).isEqualTo(LocalDateTime.of(2026, 7, 1, 23, 59, 59));
	    assertThat(job.getSourceSite()).isEqualTo(JobSource.PUBLIC_DATA_RECRUITMENT);
	    assertThat(job.getApprovalStatus()).isEqualTo(JobApprovalStatus.PENDING);
	}
	
	@Test
	void toJob_날짜가_null이면_startDate와_endDate가_null이다() {
	    PublicRecruitmentItem item = new PublicRecruitmentItem();
	    item.setRecrutPblntSn(301770L);
	    item.setInstNm("한국장애인개발원");
	    item.setRecrutPbancTtl("2026년도 채용 공고");

	    Job job = converter.toJob(item);

	    assertThat(job.getStartDate()).isNull();
	    assertThat(job.getEndDate()).isNull();
	}
	
	@Test
	@Transactional
	void syncJobsOnce_공공채용공고를_DB에_저장하고_중복이면_업데이트() {
	    // given
	    int pageNo = 1;
	    int numOfRows = 10;

	    // when
	    jobSyncService.syncJobsOnce(pageNo, numOfRows);

	    // then
	    PublicRecruitmentListResponse response = jobSyncService.fetchPublicRecruitments(pageNo, numOfRows);

	    assertThat(response).isNotNull();
	    assertThat(response.getResult()).isNotEmpty();
	    assertThat(response.getResult()).hasSize(numOfRows);

	    // when
	    // 같은 데이터를 한 번 더 동기화해도 unique key 중복 오류 없이 update 로직을 타야 함
	    jobSyncService.syncJobsOnce(pageNo, numOfRows);

	    // then
	    // 예외 없이 통과하면 1차 성공
	}
	
	@Test
	@Transactional
	void syncJobs_여러_페이지_공공채용공고를_동기화() {
	    // given
	    int startPage = 1;
	    int maxPage = 2;
	    int numOfRows = 10;

	    // when
	    JobSyncResult firstResult = jobSyncService.syncJobs(startPage, maxPage, numOfRows);

	    // then
	    assertThat(firstResult).isNotNull();
	    assertThat(firstResult.insertCount() + firstResult.updateCount() + firstResult.skipCount())
	            .isEqualTo(maxPage * numOfRows);

	    // when
	    JobSyncResult secondResult = jobSyncService.syncJobs(startPage, maxPage, numOfRows);

	    // then
	    assertThat(secondResult).isNotNull();
	    assertThat(secondResult.insertCount() + secondResult.updateCount() + secondResult.skipCount())
	            .isEqualTo(maxPage * numOfRows);
	}
	
	@Test
	@Transactional
	@Commit
	void syncJobs_설정값으로_공공채용공고를_동기화() {
	    // when
	    JobSyncResult result = jobSyncService.syncJobs();

	    // then
	    assertThat(result).isNotNull();
	    assertThat(result.insertCount() + result.updateCount() + result.skipCount())
	            .isGreaterThan(0);
	}
	
}
