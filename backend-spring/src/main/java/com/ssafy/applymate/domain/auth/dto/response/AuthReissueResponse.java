package com.ssafy.applymate.domain.auth.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthReissueResponse {
    private String accessToken;
    private String tokenType;
}