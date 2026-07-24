package kr.ac.knue.cms.common.api;

import java.time.OffsetDateTime;

public record ApiResponse<T>(boolean success, T data, ApiError error, String requestId, OffsetDateTime timestamp) {
    public static <T> ApiResponse<T> ok(T data, String requestId) {
        return new ApiResponse<>(true, data, null, requestId, OffsetDateTime.now());
    }

    public static <T> ApiResponse<T> fail(String code, String message, String requestId) {
        return new ApiResponse<>(false, null, new ApiError(code, message, requestId), requestId, OffsetDateTime.now());
    }
}
