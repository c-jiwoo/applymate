package com.ssafy.applymate.domain.job.batch;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobSyncScheduler {

	private final JobSyncService jobSyncService;
	
	// 매일 새벽 3시에 실행
	@Scheduled(cron = "0 0 3 * * *")
	public void syncPublicRecruitmentJobs() {
        log.info("공공채용공고 배치 시작");
        JobSyncResult result = jobSyncService.syncJobs();
		log.info("공공채용공고 배치 종료 - {}", result);
	}
}
