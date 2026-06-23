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
import com.ssafy.applymate.global.gms.dto.GmsEmbeddingRequest;
import com.ssafy.applymate.global.gms.dto.GmsEmbeddingResponse;

@Component
public class GmsClient {

    private final RestClient restClient;

    @Value("${gms.api.key}")
    private String apiKey;

    @Value("${gms.api.base-url}")
    private String baseUrl;

    @Value("${gms.chat.model}")
    private String chatModel;
    
    @Value("${gms.embedding.model}")
    private String embeddingModel;

    public GmsClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    public String chat(String developerMessage, String userMessage) {
        GmsChatRequest request = new GmsChatRequest(
                chatModel,
                List.of(
                        new GmsChatRequest.Message("developer", developerMessage),
                        new GmsChatRequest.Message("user", userMessage)
                )
        );

        try {
            GmsChatResponse response = restClient.post()
                    .uri(baseUrl + "/chat/completions")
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
    
    public List<Double> createEmbedding(String input) {
        GmsEmbeddingRequest request = new GmsEmbeddingRequest(
                embeddingModel,
                input
        );

        try {
            GmsEmbeddingResponse response = restClient.post()
                    .uri(baseUrl + "/embeddings")
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .body(request)
                    .retrieve()
                    .body(GmsEmbeddingResponse.class);

            if (response == null ||
                    response.getData() == null ||
                    response.getData().isEmpty() ||
                    response.getData().get(0).getEmbedding() == null) {
                return null;
            }

            return response.getData().get(0).getEmbedding();

        } catch (HttpClientErrorException.Unauthorized e) {
            throw new ApplyMateException(ErrorCode.GMS_UNAUTHORIZED);

        } catch (RestClientException e) {
            throw new ApplyMateException(ErrorCode.GMS_REQUEST_FAILED);
        }
    }
}