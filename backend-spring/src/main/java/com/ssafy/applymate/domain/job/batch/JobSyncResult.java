package com.ssafy.applymate.domain.job.batch;

public record JobSyncResult(
        int insertCount,
        int updateCount,
        int skipCount
) {
}