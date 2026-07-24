package kr.ac.knue.cms.common.domain;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final CommonRecordMapper mapper;

    public AuthService(CommonRecordMapper mapper) {
        this.mapper = mapper;
    }

    @Transactional
    public Map<String, Object> login(String loginId, String requestedRole, String requestId) {
        String role = requestedRole == null || requestedRole.isBlank() ? "R09" : requestedRole;
        mapper.insertAudit("LOGIN", "auth-login", loginId, "{\"loginId\":\"" + sanitize(loginId) + "\"}", loginId, requestId);
        return Map.of("userId", loginId, "roles", List.of(role), "landingPath", "/admin/dashboard");
    }

    private String sanitize(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
