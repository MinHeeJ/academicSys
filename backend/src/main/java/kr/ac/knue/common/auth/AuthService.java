package kr.ac.knue.common.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import kr.ac.knue.common.api.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    public static final String COOKIE_NAME = "SESSION";
    private final AuthMapper authMapper;

    public AuthService(AuthMapper authMapper) {
        this.authMapper = authMapper;
    }

    @Transactional
    public Map<String, Object> login(String loginId, String password) {
        if (loginId == null || loginId.isBlank() || password == null || password.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "아이디와 비밀번호를 입력해 주세요.", "REQ-013");
        }
        Map<String, Object> user = authMapper.findUserForLogin(loginId);
        if (user == null || !hash(password).equals(user.get("passwordHash"))) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "AUTH_FAILED", "인증에 실패했습니다.", "REQ-013");
        }
        UUID sessionId = UUID.randomUUID();
        authMapper.createSession(sessionId, asUuid(user.get("userId")), OffsetDateTime.now().plusHours(8));
        Map<String, Object> current = currentUser(sessionId).orElseThrow();
        current.put("sessionId", sessionId.toString());
        return current;
    }

    public Optional<Map<String, Object>> currentUser(UUID sessionId) {
        Map<String, Object> user = authMapper.findSessionUser(sessionId);
        if (user == null) {
            return Optional.empty();
        }
        List<Map<String, Object>> roles = authMapper.findRoles(asUuid(user.get("userId")));
        Map<String, Object> result = new LinkedHashMap<>(user);
        result.put("roles", roles);
        return Optional.of(result);
    }

    @Transactional
    public void logout(UUID sessionId) {
        authMapper.revokeSession(sessionId);
    }

    public boolean hasRole(Map<String, Object> user, String roleCode) {
        Object roles = user.get("roles");
        if (!(roles instanceof List<?> list)) {
            return false;
        }
        return list.stream().filter(Map.class::isInstance).map(Map.class::cast)
                .anyMatch(role -> roleCode.equals(role.get("roleCode")));
    }

    public static String hash(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }

    public static UUID asUuid(Object value) {
        if (value instanceof UUID uuid) {
            return uuid;
        }
        return UUID.fromString(String.valueOf(value));
    }
}
