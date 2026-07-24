package kr.ac.knue.cms.common.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CommonRecord(UUID recordId, String recordType, String naturalKey, String payloadJson, String statusCode, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
}
