package com.ssafy.applymate.global.gms.dto;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class GmsEmbeddingResponse {

    private List<EmbeddingData> data;

    @Getter
    @NoArgsConstructor
    public static class EmbeddingData {
        private List<Double> embedding;
    }
}