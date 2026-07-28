package kr.ac.knue.common.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.UUID;
import kr.ac.knue.common.api.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAuthorizationInterceptor implements HandlerInterceptor {
    private final AuthService authService;

    public AdminAuthorizationInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();
        if (!path.startsWith("/api/admin")) {
            return true;
        }
        UUID sessionId = AuthController.requireSessionId(request);
        Map<String, Object> user = authService.currentUser(sessionId)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "AUTH_REQUIRED", "인증이 필요합니다.", "REQ-013"));
        if (!authService.hasRole(user, "R09")) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "FORBIDDEN", "관리 권한이 없습니다.", "REQ-005");
        }
        request.setAttribute("currentUser", user);
        return true;
    }
}
