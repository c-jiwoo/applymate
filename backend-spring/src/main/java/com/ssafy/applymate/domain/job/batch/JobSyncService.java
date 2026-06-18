package com.ssafy.applymate.domain.job.batch;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.applymate.domain.job.dto.external.PublicRecruitmentItem;
import com.ssafy.applymate.domain.job.dto.external.PublicRecruitmentListResponse;
import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.mapper.JobMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobSyncService {
	
	private final JobOpenApiClient jobOpenApiClient;
	private final PublicRecruitmentJobConverter converter;
	private final JobMapper jobMapper;

	@Value("${job.api.public-data-recruitment.max-page}")
	private int maxPage;

	@Value("${job.api.public-data-recruitment.page-size}")
	private int pageSize;
	
	public PublicRecruitmentListResponse fetchPublicRecruitments(int pageNo, int numOfRows) {
		PublicRecruitmentListResponse response = jobOpenApiClient.fetchList(pageNo, numOfRows);
		logFetchResult(response);
		return response;
	}

	public void logFetchResult(PublicRecruitmentListResponse response) {
        log.info("resultCode = {}", response.getResultCode());
        log.info("resultMsg = {}", response.getResultMsg());
        log.info("totalCount = {}", response.getTotalCount());
        log.info("result size = {}", response.getResult() != null ? response.getResult().size() : 0);

        if (response.getResult() != null && !response.getResult().isEmpty()) {
            log.info("first title = {}", response.getResult().get(0).getRecrutPbancTtl());
        }
    }
	
	@Transactional
	public JobSyncResult syncJobsOnce(int pageNo, int numOfRows) {
	    PublicRecruitmentListResponse response = jobOpenApiClient.fetchList(pageNo, numOfRows);

	    if (response.getResult() == null || response.getResult().isEmpty()) {
	        log.info("동기화할 공고가 없습니다.");
	        return new JobSyncResult(0, 0, 0);
	    }

	    int insertCount = 0;
	    int updateCount = 0;
	    int skipCount = 0;

	    for (PublicRecruitmentItem item : response.getResult()) {
	        if (isInvalidItem(item)) {
	            skipCount++;
	            log.warn("필수값 누락으로 공고 저장 스킵 - recrutPblntSn: {}", item.getRecrutPblntSn());
	            continue;
	        }

	        Job job = converter.toJob(item);

	        Job existingJob = jobMapper.findBySourceSiteAndExternalJobId(
	                job.getSourceSite(),
	                job.getExternalJobId()
	        );

	        if (existingJob == null) {
	            jobMapper.insertJob(job);
	            insertCount++;
	        } else {
	            jobMapper.updateFromOpenApi(job);
	            updateCount++;
	        }
	    }

	    log.debug("채용공고 페이지 동기화 완료 - pageNo: {}, insert: {}, update: {}, skip: {}",
	            pageNo, insertCount, updateCount, skipCount);

	    return new JobSyncResult(insertCount, updateCount, skipCount);
	}
	
	@Transactional
	public JobSyncResult syncJobs() {
	    return syncJobs(1, maxPage, pageSize);
	}
	
	@Transactional
	public JobSyncResult syncJobs(int startPage, int maxPage, int numOfRows) {
	    int totalInsertCount = 0;
	    int totalUpdateCount = 0;
	    int totalSkipCount = 0;

	    for (int pageNo = startPage; pageNo < startPage + maxPage; pageNo++) {
	        JobSyncResult result = syncJobsOnce(pageNo, numOfRows);

	        totalInsertCount += result.insertCount();
	        totalUpdateCount += result.updateCount();
	        totalSkipCount += result.skipCount();
	    }

	    log.info("전체 채용공고 동기화 완료 - insert: {}, update: {}, skip: {}",
	            totalInsertCount, totalUpdateCount, totalSkipCount);

	    return new JobSyncResult(totalInsertCount, totalUpdateCount, totalSkipCount);
	}
	
	private boolean isInvalidItem(PublicRecruitmentItem item) {
	    return item == null
	            || item.getRecrutPblntSn() == null
	            || item.getInstNm() == null || item.getInstNm().isBlank()
	            || item.getRecrutPbancTtl() == null || item.getRecrutPbancTtl().isBlank();
	}
	
}
