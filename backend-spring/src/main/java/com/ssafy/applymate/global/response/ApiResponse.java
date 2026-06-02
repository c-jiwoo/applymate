package com.ssafy.applymate.global.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiResponse<T> {

    private final boolean success;
    private final String message;
    private final T data;

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<T>(true, "요청이 성공했습니다.", data);
    }

    public static ApiResponse<Void> success() {
        return new ApiResponse<Void>(true, "요청이 성공했습니다.", null);
    }

    public static ApiResponse<Void> fail(String message) {
        return new ApiResponse<Void>(false, message, null);
    }
}