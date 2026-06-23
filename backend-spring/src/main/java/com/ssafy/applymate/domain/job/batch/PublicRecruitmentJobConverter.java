package com.ssafy.applymate.domain.job.batch;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

import com.ssafy.applymate.domain.job.dto.external.PublicRecruitmentItem;
import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobAiStatus;
import com.ssafy.applymate.domain.job.entity.JobApprovalStatus;
import com.ssafy.applymate.domain.job.entity.JobSource;

@Component
public class PublicRecruitmentJobConverter {

    public Job toJob(PublicRecruitmentItem item) {
        Job job = new Job();

        job.setExternalJobId(String.valueOf(item.getRecrutPblntSn()));
        job.setSourceSite(JobSource.PUBLIC_DATA_RECRUITMENT);

        job.setCompanyName(item.getInstNm());
        job.setTitle(item.getRecrutPbancTtl());
        job.setPosition(item.getNcsCdNmLst());
        job.setEmploymentType(item.getHireTypeNmLst());
        job.setCareerLevel(item.getRecrutSeNm());
        job.setLocation(item.getWorkRgnNmLst());

        job.setStartDate(parseStartDate(item.getPbancBgngYmd()));
        job.setEndDate(parseEndDate(item.getPbancEndYmd()));

        job.setOriginalUrl(item.getSrcUrl());
        job.setQualificationText(item.getAplyQlfcCn());
        job.setPreferenceText(item.getPrefCn());
        job.setProcessText(item.getScrnprcdrMthdExpln());

        job.setApprovalStatus(JobApprovalStatus.PENDING);
        job.setAiStatus(JobAiStatus.NOT_STARTED);

        return job;
    }

    private LocalDateTime parseStartDate(String ymd) {
        if (ymd == null || ymd.isBlank()) {
            return null;
        }

        return LocalDate.parse(ymd, DateTimeFormatter.ofPattern("yyyyMMdd"))
                .atStartOfDay();
    }

    private LocalDateTime parseEndDate(String ymd) {
        if (ymd == null || ymd.isBlank()) {
            return null;
        }

        return LocalDate.parse(ymd, DateTimeFormatter.ofPattern("yyyyMMdd"))
                .atTime(23, 59, 59);
    }
}
