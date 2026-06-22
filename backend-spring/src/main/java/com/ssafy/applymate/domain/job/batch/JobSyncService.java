package com.ssafy.applymate.domain.job.batch;

import java.util.Objects;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.applymate.domain.job.dto.external.PublicRecruitmentItem;
import com.ssafy.applymate.domain.job.dto.external.PublicRecruitmentListResponse;
import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobSyncChange;
import com.ssafy.applymate.domain.job.mapper.JobMapper;
import com.ssafy.applymate.domain.job.mapper.JobSyncChangeMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobSyncService {
	
	private final JobOpenApiClient jobOpenApiClient;
	private final PublicRecruitmentJobConverter converter;
	private final JobMapper jobMapper;
	private final JobSyncChangeMapper jobSyncChangeMapper;
	private final ObjectMapper objectMapper;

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
	        } else if (existingJob.getDeletedAt() != null) {
	            JobSyncChange latestChange = jobSyncChangeMapper.findLatestByJobId(existingJob.getJobId());
	            Job comparisonTarget = latestChange == null ? existingJob : latestChange.toJob();
	            List<String> changedFields = findChangedFields(comparisonTarget, job);

	            if (changedFields.isEmpty()) {
	                skipCount++;
	            } else {
	                JobSyncChange syncChange = JobSyncChange.from(
	                        existingJob.getJobId(),
	                        job,
	                        writeChangedFields(changedFields));
	                jobSyncChangeMapper.insert(syncChange);
	                updateCount++;
	            }
	        } else {
	            boolean analysisSourceChanged =
	                    !Objects.equals(existingJob.getQualificationText(), job.getQualificationText())
	                    || !Objects.equals(existingJob.getPreferenceText(), job.getPreferenceText())
	                    || !Objects.equals(existingJob.getProcessText(), job.getProcessText());
	            jobMapper.updateFromOpenApi(job);
	            if (analysisSourceChanged) {
	                jobMapper.invalidateAiResult(existingJob.getJobId());
	                jobMapper.resetReviewState(existingJob.getJobId());
	            }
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

	private List<String> findChangedFields(Job previous, Job current) {
	    List<String> changedFields = new ArrayList<>();
	    addIfChanged(changedFields, "companyName", previous.getCompanyName(), current.getCompanyName());
	    addIfChanged(changedFields, "title", previous.getTitle(), current.getTitle());
	    addIfChanged(changedFields, "position", previous.getPosition(), current.getPosition());
	    addIfChanged(changedFields, "employmentType", previous.getEmploymentType(), current.getEmploymentType());
	    addIfChanged(changedFields, "careerLevel", previous.getCareerLevel(), current.getCareerLevel());
	    addIfChanged(changedFields, "location", previous.getLocation(), current.getLocation());
	    addIfChanged(changedFields, "startDate", previous.getStartDate(), current.getStartDate());
	    addIfChanged(changedFields, "endDate", previous.getEndDate(), current.getEndDate());
	    addIfChanged(changedFields, "originalUrl", previous.getOriginalUrl(), current.getOriginalUrl());
	    addIfChanged(changedFields, "rawContent", previous.getRawContent(), current.getRawContent());
	    addIfChanged(changedFields, "qualificationText",
	            previous.getQualificationText(), current.getQualificationText());
	    addIfChanged(changedFields, "preferenceText",
	            previous.getPreferenceText(), current.getPreferenceText());
	    addIfChanged(changedFields, "processText", previous.getProcessText(), current.getProcessText());
	    return changedFields;
	}

	private void addIfChanged(List<String> changedFields, String field, Object previous, Object current) {
	    if (!Objects.equals(previous, current)) {
	        changedFields.add(field);
	    }
	}

	private String writeChangedFields(List<String> changedFields) {
	    try {
	        return objectMapper.writeValueAsString(changedFields);
	    } catch (JsonProcessingException e) {
	        throw new IllegalStateException("공고 동기화 변경 필드 직렬화에 실패했습니다.", e);
	    }
	}
	
}
