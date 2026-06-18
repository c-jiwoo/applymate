package com.ssafy.applymate.domain.job.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ssafy.applymate.domain.job.entity.Job;
import com.ssafy.applymate.domain.job.entity.JobAiResult;

@Mapper
public interface JobMapper {

    List<Job> findApprovedJobs(@Param("recruitmentStatus") String recruitmentStatus);
    Job findApprovedJobById(Long jobId);
    
    JobAiResult findAiResultByJobId(Long jobId);
    List<JobAiResult> findAiResultsByJobIds(@Param("jobIds") List<Long> jobIds);
    
    Job findBySourceSiteAndExternalJobId(
            @Param("sourceSite") String sourceSite,
            @Param("externalJobId") String externalJobId
    );
    int insertJob(Job job);
    int updateFromOpenApi(Job job);
}