package com.ssafy.applymate.global.gms.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GmsEmbeddingRequest {

    private String model;
    private String input;
}