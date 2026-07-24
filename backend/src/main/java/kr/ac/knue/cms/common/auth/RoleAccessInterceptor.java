package kr.ac.knue.cms.common.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.Set;
import kr.ac.knue.cms.common.api.ApiResponse;
import kr.ac.knue.cms.common.api.RequestIdFilter;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RoleAccessInterceptor implements HandlerInterceptor {
    private static final Map<String, Set<String>> ROLE_RULES = Map.of(
        "/api/evaluation/input-periods", Set.of("R03", "R04", "R09"),
        "/api/evaluation/performance-dates", Set.of("R03", "R04", "R09"),
        "/api/evaluation/edit-periods", Set.of("R03", "R04", "R09"),
        "/api/evaluation/appeal-periods", Set.of("R03", "R04", "R09"),
        "/api/evaluation/result-periods", Set.of("R03", "R04", "R09"),
        "/api/evaluation/department-chair-periods", Set.of("R03", "R04", "R09")
    );
    private final ObjectMapper objectMapper;

    public RoleAccessInterceptor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        if (path.equals("/api/health") || path.equals("/api/auth/login") || path.startsWith("/api/mock/korus/v1/")) {
            return true;
        }
        String role = request.getHeader("X-User-Role");
        Set<String> allowed = ROLE_RULES.getOrDefault(path, Set.of("R04", "R09"));
        if (path.startsWith("/api/admin/") && !path.equals("/api/admin/users") && !path.equals("/api/admin/base-years")) {
            allowed = Set.of("R09");
        }
        if (role == null || !allowed.contains(role)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            Object requestId = request.getAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE);
            objectMapper.writeValue(response.getWriter(), ApiResponse.fail("ACCESS_DENIED", "권한이 없습니다.", String.valueOf(requestId)));
            return false;
        }
        return true;
    }
}
