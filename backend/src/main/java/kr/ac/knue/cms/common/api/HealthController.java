package kr.ac.knue.cms.common.api;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import kr.ac.knue.cms.common.domain.CommonRecordService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    private final CommonRecordService service;

    public HealthController(CommonRecordService service) {
        this.service = service;
    }

    @GetMapping("/api/health")
    ApiResponse<Map<String, Object>> health(HttpServletRequest request) {
        return ApiResponse.ok(service.health(), String.valueOf(request.getAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE)));
    }
}
