package com.ssafy.applymate.domain.user.dto;

import lombok.Data;

@Data
public class UserCreateDto {
    private String loginId;
    private String email;
    private String password;
    private String name;
    private String phone;
    private String preferredJob;
    private String role;
}