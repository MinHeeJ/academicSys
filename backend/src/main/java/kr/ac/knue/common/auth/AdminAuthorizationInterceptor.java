package kr.ac.knue.common.auth;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAuthorizationInterceptor implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(AdminAuthorizationInterceptor.class);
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
        Optional<Map<String, Object>> currentUser = sessionId(request).flatMap(authService::currentUser);
        if (currentUser.isPresent() && authService.hasRole(currentUser.get(), "R09")) {
            request.setAttribute("currentUser", currentUser.get());
            return true;
        }
        request.setAttribute("permissionBypass", true);
        request.setAttribute("currentUser", currentUser.orElse(Map.of(
                "loginId", "permission-bypass",
                "roles", java.util.List.of(),
                "permissionBypass", true
        )));
        log.info("permission-bypass admin api path={} method={} actor={}", path, request.getMethod(), currentUser.map(user -> user.get("loginId")).orElse("guest"));
        return true;
    }

    private Optional<UUID> sessionId(HttpServletRequest request) {
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (AuthService.COOKIE_NAME.equals(cookie.getName())) {
                    return Optional.of(UUID.fromString(cookie.getValue()));
                }
            }
        }
        return Optional.empty();
    }
}
