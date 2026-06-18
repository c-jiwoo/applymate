package com.ssafy.applymate.domain.job.batch;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.ssafy.applymate.domain.job.dto.external.PublicRecruitmentListResponse;

@Component
public class JobOpenApiClient {

	private final RestClient restClient;
	private final String serviceKey;

	public JobOpenApiClient(
			RestClient publicRecruitmentRestClient,
			@Value("${job.api.public-data-recruitment.service-key}") String serviceKey
	) {
		this.restClient = publicRecruitmentRestClient;
		this.serviceKey = serviceKey;
	}

	public PublicRecruitmentListResponse fetchList(int pageNo, int numOfRows) {
		return restClient.get()
				.uri(uriBuilder -> uriBuilder
						.path("/list")
						.queryParam("serviceKey", serviceKey)
						.queryParam("pageNo", pageNo)
						.queryParam("numOfRows", numOfRows)
						.build())
				.retrieve()
				.body(PublicRecruitmentListResponse.class);
	}
}