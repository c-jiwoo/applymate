package com.ssafy.applymate.domain.auth.dto.request;

import lombok.Getter;

@Getter
public class AuthReissueRequest {
    private String refreshToken;
}