package com.ssafy.applymate.global.exception;

import lombok.Getter;

@Getter
public class ApplyMateException extends RuntimeException {

    private static final long serialVersionUID = 1L;
	private final ErrorCode errorCode;

    public ApplyMateException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}