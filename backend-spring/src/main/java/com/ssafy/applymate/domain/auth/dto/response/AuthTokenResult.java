package com.ssafy.applymate.domain.auth.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthTokenResult {

    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private String role;
}