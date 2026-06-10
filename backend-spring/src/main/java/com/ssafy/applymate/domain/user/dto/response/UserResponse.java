package com.ssafy.applymate.domain.user.dto.response;

import com.ssafy.applymate.domain.user.entity.User;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponse {

    private String loginId;
    private String email;
    private String name;
    private String phone;
    private String preferredJob;
    private String role;

    public static UserResponse from(User user) {
        return UserResponse.builder()
                .loginId(user.getLoginId())
                .email(user.getEmail())
                .name(user.getName())
                .phone(user.getPhone())
                .preferredJob(user.getPreferredJob())
                .role(user.getRole())
                .build();
    }
}