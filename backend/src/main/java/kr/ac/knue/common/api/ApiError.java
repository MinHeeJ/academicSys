package kr.ac.knue.common.api;

public record ApiError(String code, String message, String canonical_id) {
}
