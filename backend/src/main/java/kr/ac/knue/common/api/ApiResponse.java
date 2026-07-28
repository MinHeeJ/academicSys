package kr.ac.knue.common.api;

import java.util.Map;

public record ApiResponse<T>(boolean success, T data, ApiError error, Map<String, Object> page) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, null);
    }

    public static <T> ApiResponse<T> paged(T data, Map<String, Object> page) {
        return new ApiResponse<>(true, data, null, page);
    }

    public static ApiResponse<Void> fail(String code, String message, String canonicalId) {
        return new ApiResponse<>(false, null, new ApiError(code, message, canonicalId), null);
    }
}
