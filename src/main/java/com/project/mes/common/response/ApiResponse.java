package com.project.mes.common.response;

import com.project.mes.common.exception.BaseErrorCode;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        String code
) {

    // 성공 응답 생성
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "요청이 성공했습니다.", data, null);
    }

    // 공동 및 도메인 에러코드 이용한 실패 응답
    public static ApiResponse<Void> fail(BaseErrorCode errorCode) {
        return fail(errorCode.getCode(), errorCode.getMessage());
    }

    public static ApiResponse<Void> fail(String code, String message) {
        return new ApiResponse<>(false, message, null, code);
    }
}
