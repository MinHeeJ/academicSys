package kr.ac.knue.cms.common.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import kr.ac.knue.cms.common.domain.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/api/auth/login")
    ApiResponse<Map<String, Object>> login(@RequestBody Map<String, Object> requestBody, HttpServletRequest request, HttpSession session) {
        Object loginId = requestBody.get("loginId");
        if (loginId == null) {
            loginId = requestBody.get("username");
        }
        if (loginId == null || loginId.toString().isBlank()) {
            throw new IllegalArgumentException("loginId는 필수입니다.");
        }
        Object roleValue = requestBody.get("role");
        String role = roleValue == null ? "R09" : roleValue.toString();
        Map<String, Object> loginResult = authService.login(loginId.toString(), role, String.valueOf(request.getAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE)));
        session.setAttribute("userId", loginId.toString());
        session.setAttribute("role", role);
        return ApiResponse.ok(loginResult, String.valueOf(request.getAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE)));
    }
}
