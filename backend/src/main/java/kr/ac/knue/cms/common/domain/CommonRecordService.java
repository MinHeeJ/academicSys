package kr.ac.knue.cms.common.domain;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommonRecordService {
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};
    private final CommonRecordMapper mapper;
    private final ObjectMapper objectMapper;

    public CommonRecordService(CommonRecordMapper mapper, ObjectMapper objectMapper) {
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    public PageResult<Map<String, Object>> find(String recordType, int page, int size, String filter) {
        int safeSize = switch (size) { case 20, 50, 100 -> size; default -> 20; };
        int safePage = Math.max(page, 0);
        List<Map<String, Object>> content = mapper.findRecords(recordType, blankToNull(filter), safeSize, safePage * safeSize).stream().map(this::toResponse).toList();
        long total = mapper.countRecords(recordType, blankToNull(filter));
        return new PageResult<>(content, safePage, safeSize, total);
    }

    public List<Map<String, Object>> findKorusFaculty() {
        return mapper.findKorusFaculty();
    }

    public List<Map<String, Object>> findKorusOrganizations() {
        return mapper.findKorusOrganizations();
    }

    public List<Map<String, Object>> findKorusAppointments() {
        return mapper.findKorusAppointments();
    }

    public Map<String, Object> health() {
        Integer databaseOk = mapper.healthCheck();
        Integer migrationCount = mapper.countSuccessfulMigrations();
        return Map.of("status", "UP", "database", databaseOk == 1 ? "UP" : "DOWN", "flywayMigrations", migrationCount);
    }

    @Transactional
    public Map<String, Object> save(String recordType, Map<String, Object> body, String actor, String requestId) {
        if (body == null || body.isEmpty()) {
            throw new IllegalArgumentException("저장할 입력값이 없습니다.");
        }
        String naturalKey = requiredNaturalKey(body);
        String statusCode = String.valueOf(body.getOrDefault("statusCode", "DRAFT"));
        String payloadJson = writeJson(body);
        mapper.upsertRecord(recordType, naturalKey, payloadJson, statusCode, actor);
        mapper.insertAudit("SAVE", recordType, naturalKey, payloadJson, actor, requestId);
        return Map.of("recordType", recordType, "naturalKey", naturalKey, "statusCode", statusCode);
    }

    private Map<String, Object> toResponse(CommonRecord record) {
        Map<String, Object> payload = readJson(record.payloadJson());
        Map<String, Object> response = new LinkedHashMap<>(payload);
        response.put("recordId", record.recordId());
        response.put("recordType", record.recordType());
        response.put("naturalKey", record.naturalKey());
        response.put("statusCode", record.statusCode());
        response.put("createdAt", record.createdAt());
        response.put("updatedAt", record.updatedAt());
        return response;
    }

    private String requiredNaturalKey(Map<String, Object> body) {
        Object value = body.get("naturalKey");
        if (value == null || value.toString().isBlank()) {
            value = body.get("code");
        }
        if (value == null || value.toString().isBlank()) {
            value = body.get("id");
        }
        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException("naturalKey 또는 code는 필수입니다.");
        }
        return value.toString();
    }

    private String writeJson(Map<String, Object> body) {
        try {
            return objectMapper.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("JSON 변환에 실패했습니다.");
        }
    }

    private Map<String, Object> readJson(String payloadJson) {
        try {
            return objectMapper.readValue(payloadJson, MAP_TYPE);
        } catch (JsonProcessingException e) {
            return Map.of("rawPayload", payloadJson);
        }
    }

    private String blankToNull(String filter) {
        return filter == null || filter.isBlank() ? null : filter;
    }
}
