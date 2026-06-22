package com.ssafy.applymate.domain.job.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.ssafy.applymate.domain.job.entity.JobSyncChange;

@Mapper
public interface JobSyncChangeMapper {

    JobSyncChange findLatestByJobId(Long jobId);
    List<JobSyncChange> findAllByJobId(Long jobId);
    int insert(JobSyncChange change);
    int markApplied(Long syncChangeId);
}
