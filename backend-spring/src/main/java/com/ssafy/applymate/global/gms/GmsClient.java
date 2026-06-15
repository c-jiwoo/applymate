package com.ssafy.applymate.global.gms;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.ssafy.applymate.global.exception.ApplyMateException;
import com.ssafy.applymate.global.exception.ErrorCode;
import com.ssafy.applymate.global.gms.dto.GmsChatRequest;
import com.ssafy.applymate.global.gms.dto.GmsChatResponse;

@Component
public class GmsClient {

    private final RestClient restClient;

    @Value("${gms.api.key}")
    private String apiKey;

    @Value("${gms.api.url}")
    private String apiUrl;

    @Value("${gms.model}")
    private String model;

    public GmsClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    public String chat(String developerMessage, String userMessage) {
        GmsChatRequest request = new GmsChatRequest(
                model,
                List.of(
                        new GmsChatRequest.Message("developer", developerMessage),
                        new GmsChatRequest.Message("user", userMessage)
                )
        );

        try {
            GmsChatResponse response = restClient.post()
                    .uri(apiUrl)
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .body(request)
                    .retrieve()
                    .body(GmsChatResponse.class);

            if (response == null ||
                    response.getChoices() == null ||
                    response.getChoices().isEmpty() ||
                    response.getChoices().get(0).getMessage() == null) {
                return null;
            }

            return response.getChoices().get(0).getMessage().getContent();

        } catch (HttpClientErrorException.Unauthorized e) {
            throw new ApplyMateException(ErrorCode.GMS_UNAUTHORIZED);

        } catch (RestClientException e) {
            throw new ApplyMateException(ErrorCode.GMS_REQUEST_FAILED);
        }
    }
}