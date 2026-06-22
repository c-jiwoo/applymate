package com.ssafy.applymate.domain.admin.dto.request;

import lombok.Data;

@Data
public class AdminPasswordResetRequest {
    private String newPassword;
}