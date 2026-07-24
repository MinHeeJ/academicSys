package kr.ac.knue.cms.common.api;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RequestIdFilter extends OncePerRequestFilter {
    public static final String REQUEST_ID_ATTRIBUTE = "requestId";
    public static final String CLIENT_REQUEST_ID_ATTRIBUTE = "clientRequestId";
    private static final int MAX_REQUEST_ID_LENGTH = 64;
    private static final Pattern SAFE_REQUEST_ID = Pattern.compile("^[A-Za-z0-9._~-]{1," + MAX_REQUEST_ID_LENGTH + "}$");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String serverRequestId = UUID.randomUUID().toString();
        String clientRequestId = allowlistedClientRequestId(request.getHeader("X-Request-Id"));
        if (clientRequestId != null) {
            request.setAttribute(CLIENT_REQUEST_ID_ATTRIBUTE, clientRequestId);
        }
        request.setAttribute(REQUEST_ID_ATTRIBUTE, serverRequestId);
        response.setHeader("X-Request-Id", serverRequestId);
        filterChain.doFilter(request, response);
    }

    private String allowlistedClientRequestId(String candidate) {
        if (candidate == null || !SAFE_REQUEST_ID.matcher(candidate).matches()) {
            return null;
        }
        return candidate;
    }
}
