package com.ssafy.applymate.domain.user.dto;

import lombok.Data;

@Data
public class UserUpdateDto {
    private String email;
    private String name;
    private String phone;
    private String preferredJob;
}
