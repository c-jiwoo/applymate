package com.ssafy.applymate.global.exception;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ErrorResponse {

    private boolean success;
    private int status;
    private String code;
    private String message;
    
}