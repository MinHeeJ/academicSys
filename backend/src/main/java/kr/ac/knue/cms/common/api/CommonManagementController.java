package kr.ac.knue.cms.common.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Map;
import kr.ac.knue.cms.common.domain.CommonRecordService;
import kr.ac.knue.cms.common.domain.PageResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
public class CommonManagementController {
    private final CommonRecordService service;

    public CommonManagementController(CommonRecordService service) {
        this.service = service;
    }

    @GetMapping("/api/admin/users")
    ApiResponse<PageResult<Map<String, Object>>> users(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("users", page, size, filter, request);
    }

    @GetMapping("/api/admin/organizations")
    ApiResponse<PageResult<Map<String, Object>>> organizations(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("organizations", page, size, filter, request);
    }

    @GetMapping("/api/admin/appointments")
    ApiResponse<PageResult<Map<String, Object>>> appointments(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("appointments", page, size, filter, request);
    }

    @GetMapping("/api/admin/roles")
    ApiResponse<PageResult<Map<String, Object>>> roles(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("roles", page, size, filter, request);
    }

    @GetMapping("/api/admin/code-groups")
    ApiResponse<PageResult<Map<String, Object>>> codeGroups(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("code-groups", page, size, filter, request);
    }

    @GetMapping("/api/admin/code-groups/{groupId}/codes")
    ApiResponse<PageResult<Map<String, Object>>> codeDetails(@PathVariable String groupId, @RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("codes-" + groupId, page, size, filter, request);
    }

    @GetMapping("/api/admin/user-roles")
    ApiResponse<PageResult<Map<String, Object>>> adminUserRoles(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("admin-user-roles", page, size, filter, request);
    }

    @GetMapping("/api/admin/menu-permissions")
    ApiResponse<PageResult<Map<String, Object>>> adminMenuPermissions(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("admin-menu-permissions", page, size, filter, request);
    }

    @GetMapping("/api/admin/function-permissions")
    ApiResponse<PageResult<Map<String, Object>>> adminFunctionPermissions(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("admin-function-permissions", page, size, filter, request);
    }

    @GetMapping("/api/admin/data-scopes")
    ApiResponse<PageResult<Map<String, Object>>> adminDataScopes(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("admin-data-scopes", page, size, filter, request);
    }

    @GetMapping("/api/admin/period-permissions")
    ApiResponse<PageResult<Map<String, Object>>> adminPeriodPermissions(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("admin-period-permissions", page, size, filter, request);
    }

    @GetMapping("/api/admin/menu-tree")
    ApiResponse<PageResult<Map<String, Object>>> adminMenuTree(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("admin-menu-tree", page, size, filter, request);
    }

    @GetMapping("/api/admin/settings")
    ApiResponse<PageResult<Map<String, Object>>> adminSettings(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("admin-settings", page, size, filter, request);
    }

    @GetMapping("/api/admin/base-years")
    ApiResponse<PageResult<Map<String, Object>>> adminBaseYears(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("admin-base-years", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/areas")
    ApiResponse<PageResult<Map<String, Object>>> evaluationAreas(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-areas", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/items")
    ApiResponse<PageResult<Map<String, Object>>> evaluationItems(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-items", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/elements")
    ApiResponse<PageResult<Map<String, Object>>> evaluationElements(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-elements", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/managed-items")
    ApiResponse<PageResult<Map<String, Object>>> evaluationManagedItems(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-managed-items", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/scores")
    ApiResponse<PageResult<Map<String, Object>>> evaluationScores(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-scores", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/allocation-rates")
    ApiResponse<PageResult<Map<String, Object>>> evaluationAllocationRates(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-allocation-rates", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/formulas")
    ApiResponse<PageResult<Map<String, Object>>> evaluationFormulas(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-formulas", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/performance-dates")
    ApiResponse<PageResult<Map<String, Object>>> evaluationPerformanceDates(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-performance-dates", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/input-periods")
    ApiResponse<PageResult<Map<String, Object>>> evaluationInputPeriods(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-input-periods", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/edit-periods")
    ApiResponse<PageResult<Map<String, Object>>> evaluationEditPeriods(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-edit-periods", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/appeal-periods")
    ApiResponse<PageResult<Map<String, Object>>> evaluationAppealPeriods(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-appeal-periods", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/result-periods")
    ApiResponse<PageResult<Map<String, Object>>> evaluationResultPeriods(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-result-periods", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/department-chair-periods")
    ApiResponse<PageResult<Map<String, Object>>> evaluationDepartmentChairPeriods(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-department-chair-periods", page, size, filter, request);
    }

    @GetMapping("/api/evaluation/exception-periods")
    ApiResponse<PageResult<Map<String, Object>>> evaluationExceptionPeriods(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("evaluation-exception-periods", page, size, filter, request);
    }

    @GetMapping("/api/workflow/status-codes")
    ApiResponse<PageResult<Map<String, Object>>> workflowStatusCodes(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("workflow-status-codes", page, size, filter, request);
    }

    @GetMapping("/api/workflow/transitions")
    ApiResponse<PageResult<Map<String, Object>>> workflowTransitions(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size, @RequestParam(required = false) String sort, @RequestParam(required = false) String filter, HttpServletRequest request) {
        return list("workflow-transitions", page, size, filter, request);
    }

    @PostMapping("/api/admin/user-roles")
    ApiResponse<Map<String, Object>> saveUserRoles(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("admin-user-roles", body, request);
    }

    @PutMapping("/api/admin/menu-permissions")
    ApiResponse<Map<String, Object>> saveAdminMenuPermissions(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("admin-menu-permissions", body, request);
    }

    @PutMapping("/api/admin/function-permissions")
    ApiResponse<Map<String, Object>> saveAdminFunctionPermissions(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("admin-function-permissions", body, request);
    }

    @PutMapping("/api/admin/data-scopes")
    ApiResponse<Map<String, Object>> saveAdminDataScopes(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("admin-data-scopes", body, request);
    }

    @PutMapping("/api/admin/period-permissions")
    ApiResponse<Map<String, Object>> saveAdminPeriodPermissions(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("admin-period-permissions", body, request);
    }

    @PutMapping("/api/admin/menu-tree")
    ApiResponse<Map<String, Object>> saveAdminMenuTree(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("admin-menu-tree", body, request);
    }

    @PutMapping("/api/admin/settings")
    ApiResponse<Map<String, Object>> saveAdminSettings(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("admin-settings", body, request);
    }

    @PutMapping("/api/admin/base-years")
    ApiResponse<Map<String, Object>> saveAdminBaseYears(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("admin-base-years", body, request);
    }

    @PutMapping("/api/evaluation/areas")
    ApiResponse<Map<String, Object>> saveEvaluationAreas(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-areas", body, request);
    }

    @PutMapping("/api/evaluation/items")
    ApiResponse<Map<String, Object>> saveEvaluationItems(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-items", body, request);
    }

    @PutMapping("/api/evaluation/elements")
    ApiResponse<Map<String, Object>> saveEvaluationElements(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-elements", body, request);
    }

    @PutMapping("/api/evaluation/managed-items")
    ApiResponse<Map<String, Object>> saveEvaluationManagedItems(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-managed-items", body, request);
    }

    @PutMapping("/api/evaluation/scores")
    ApiResponse<Map<String, Object>> saveEvaluationScores(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-scores", body, request);
    }

    @PutMapping("/api/evaluation/allocation-rates")
    ApiResponse<Map<String, Object>> saveEvaluationAllocationRates(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-allocation-rates", body, request);
    }

    @PutMapping("/api/evaluation/formulas")
    ApiResponse<Map<String, Object>> saveEvaluationFormulas(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-formulas", body, request);
    }

    @PutMapping("/api/evaluation/performance-dates")
    ApiResponse<Map<String, Object>> saveEvaluationPerformanceDates(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-performance-dates", body, request);
    }

    @PutMapping("/api/evaluation/input-periods")
    ApiResponse<Map<String, Object>> saveEvaluationInputPeriods(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-input-periods", body, request);
    }

    @PutMapping("/api/evaluation/edit-periods")
    ApiResponse<Map<String, Object>> saveEvaluationEditPeriods(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-edit-periods", body, request);
    }

    @PutMapping("/api/evaluation/appeal-periods")
    ApiResponse<Map<String, Object>> saveEvaluationAppealPeriods(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-appeal-periods", body, request);
    }

    @PutMapping("/api/evaluation/result-periods")
    ApiResponse<Map<String, Object>> saveEvaluationResultPeriods(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-result-periods", body, request);
    }

    @PutMapping("/api/evaluation/department-chair-periods")
    ApiResponse<Map<String, Object>> saveEvaluationDepartmentChairPeriods(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-department-chair-periods", body, request);
    }

    @PutMapping("/api/evaluation/exception-periods")
    ApiResponse<Map<String, Object>> saveEvaluationExceptionPeriods(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("evaluation-exception-periods", body, request);
    }

    @PutMapping("/api/workflow/status-codes")
    ApiResponse<Map<String, Object>> saveWorkflowStatusCodes(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("workflow-status-codes", body, request);
    }

    @PutMapping("/api/workflow/transitions")
    ApiResponse<Map<String, Object>> saveWorkflowTransitions(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return saved("workflow-transitions", body, request);
    }

    @PutMapping("/api/admin/menus/{menuId}")
    ApiResponse<Map<String, Object>> saveMenu(@PathVariable String menuId, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        body.putIfAbsent("naturalKey", menuId);
        return saved("admin-menus", body, request);
    }

    @GetMapping("/api/mock/korus/v1/faculty")
    ApiResponse<List<Map<String, Object>>> faculty(HttpServletRequest request) {
        return ok(service.findKorusFaculty(), request);
    }

    @GetMapping("/api/mock/korus/v1/organizations")
    ApiResponse<List<Map<String, Object>>> korusOrganizations(HttpServletRequest request) {
        return ok(service.findKorusOrganizations(), request);
    }

    @GetMapping("/api/mock/korus/v1/appointments")
    ApiResponse<List<Map<String, Object>>> korusAppointments(HttpServletRequest request) {
        return ok(service.findKorusAppointments(), request);
    }

    private ApiResponse<PageResult<Map<String, Object>>> list(String type, int page, int size, String filter, HttpServletRequest request) {
        return ok(service.find(type, page, size, filter), request);
    }

    private ApiResponse<Map<String, Object>> saved(String type, Map<String, Object> body, HttpServletRequest request) {
        return ok(service.save(type, body, actor(request), requestId(request)), request);
    }

    private <T> ApiResponse<T> ok(T data, HttpServletRequest request) {
        return ApiResponse.ok(data, requestId(request));
    }

    private String requestId(HttpServletRequest request) {
        return String.valueOf(request.getAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE));
    }

    private String actor(HttpServletRequest request) {
        String actor = request.getHeader("X-User-Id");
        return actor == null || actor.isBlank() ? "system" : actor;
    }
}
