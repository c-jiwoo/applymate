package com.ssafy.applymate.domain.auth.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefreshToken {

    private Long refreshTokenId;
    private Long userId;
    private String refreshToken;
    private LocalDateTime expiredAt;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
    
}