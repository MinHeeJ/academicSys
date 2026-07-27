package kr.ac.knue.common.auth;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.UUID;
import kr.ac.knue.common.api.ApiResponse;
import kr.ac.knue.common.api.BusinessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.GetMapping;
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
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, Object> body, HttpServletResponse response) {
        Map<String, Object> user = authService.login(string(body.get("loginId")), string(body.get("password")));
        ResponseCookie cookie = ResponseCookie.from(AuthService.COOKIE_NAME, string(user.remove("sessionId")))
                .httpOnly(true).sameSite("Lax").path("/").maxAge(8 * 60 * 60).build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ApiResponse.ok(user);
    }

    @PostMapping("/api/auth/logout")
    public ApiResponse<Map<String, Object>> logout(HttpServletRequest request, HttpServletResponse response) {
        UUID sessionId = requireSessionId(request);
        authService.logout(sessionId);
        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(AuthService.COOKIE_NAME, "").path("/").maxAge(0).httpOnly(true).sameSite("Lax").build().toString());
        return ApiResponse.ok(Map.of("status", "loggedOut"));
    }

    @GetMapping("/api/me")
    public ApiResponse<Map<String, Object>> me(HttpServletRequest request) {
        return ApiResponse.ok(authService.currentUser(requireSessionId(request))
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "AUTH_REQUIRED", "인증이 필요합니다.", "REQ-013")));
    }

    static UUID requireSessionId(HttpServletRequest request) {
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (AuthService.COOKIE_NAME.equals(cookie.getName())) {
                    return UUID.fromString(cookie.getValue());
                }
            }
        }
        throw new BusinessException(HttpStatus.UNAUTHORIZED, "AUTH_REQUIRED", "인증이 필요합니다.", "REQ-013");
    }

    private String string(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
