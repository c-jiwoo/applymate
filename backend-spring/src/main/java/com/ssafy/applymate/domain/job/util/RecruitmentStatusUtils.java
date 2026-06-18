package com.ssafy.applymate.domain.job.util;

import java.time.LocalDateTime;

public final class RecruitmentStatusUtils {

	private RecruitmentStatusUtils() {
    }
	
	public static String calculateRecruitmentStatus(LocalDateTime endDate) {
		if (endDate == null) {
            return "UNKNOWN";
        }

        return endDate.isBefore(LocalDateTime.now()) ? "CLOSED" : "OPEN";
    }
}
