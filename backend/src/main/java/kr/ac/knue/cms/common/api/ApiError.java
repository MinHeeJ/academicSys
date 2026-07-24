package kr.ac.knue.cms.common.api;

public record ApiError(String code, String message, String requestId) {
}
