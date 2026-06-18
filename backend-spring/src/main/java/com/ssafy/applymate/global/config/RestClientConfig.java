package com.ssafy.applymate.global.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

	@Bean
	RestClient publicRecruitmentRestClient(
			@Value("${job.api.public-data-recruitment.base-url}") String baseUrl
	) {
		return RestClient.builder()
				.baseUrl(baseUrl)
				.build();
	}
}