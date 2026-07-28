package kr.ac.knue.common.admin;

import java.util.Map;
import java.util.UUID;
import kr.ac.knue.common.api.ApiResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminController {
    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @GetMapping("/api/admin/navigation")
    public ApiResponse<Object> navigation() {
        return ApiResponse.ok(service.navigation());
    }

    @GetMapping("/api/admin/users")
    public ApiResponse<Map<String, Object>> users(@RequestParam Map<String, String> query) {
        return ApiResponse.ok(service.listUsers(query));
    }

    @PatchMapping("/api/admin/users/{userId}/status")
    public ApiResponse<Object> updateUserStatus(@PathVariable UUID userId, @RequestBody Map<String, Object> body) {
        service.updateUserStatus(userId, body);
        return ApiResponse.ok(Map.of("userId", userId, "updated", true));
    }

    @PutMapping("/api/admin/users/{userId}/roles")
    public ApiResponse<Object> replaceUserRoles(@PathVariable UUID userId, @RequestBody Map<String, Object> body) {
        service.replaceUserRoles(userId, body);
        return ApiResponse.ok(Map.of("userId", userId, "updated", true));
    }

    @GetMapping("/api/admin/organizations")
    public ApiResponse<Map<String, Object>> organizations(@RequestParam Map<String, String> query) {
        return ApiResponse.ok(service.simpleList("organizations", query));
    }

    @GetMapping("/api/admin/organizations/tree")
    public ApiResponse<Object> organizationTree() {
        return ApiResponse.ok(service.simpleList("organizations", Map.of("size", "200")).get("items"));
    }

    @PutMapping("/api/admin/organizations/{organizationCode}/relationship")
    public ApiResponse<Object> updateOrganizationRelationship(@PathVariable String organizationCode, @RequestBody Map<String, Object> body) {
        service.updateOrganizationRelationship(organizationCode, body);
        return ApiResponse.ok(Map.of("organizationCode", organizationCode, "updated", true));
    }

    @GetMapping("/api/admin/roles")
    public ApiResponse<Map<String, Object>> roles(@RequestParam Map<String, String> query) {
        return ApiResponse.ok(service.simpleList("roles", query));
    }

    @PostMapping("/api/admin/roles")
    public ApiResponse<Object> createRole(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.createRole(body));
    }

    @PutMapping("/api/admin/roles/{roleCode}")
    public ApiResponse<Object> updateRole(@PathVariable String roleCode, @RequestBody Map<String, Object> body) {
        service.updateRole(roleCode, body);
        return ApiResponse.ok(Map.of("roleCode", roleCode, "updated", true));
    }

    @GetMapping("/api/admin/user-roles")
    public ApiResponse<Map<String, Object>> userRoles(@RequestParam Map<String, String> query) {
        return ApiResponse.ok(service.simpleList("userRoles", query));
    }

    @PostMapping("/api/admin/user-roles")
    public ApiResponse<Object> assignUserRole(@RequestBody Map<String, Object> body) {
        service.assignUserRole(body);
        return ApiResponse.ok(Map.of("updated", true));
    }

    @DeleteMapping("/api/admin/user-roles/{assignmentId}")
    public ApiResponse<Object> revokeUserRole(@PathVariable UUID assignmentId) {
        service.revokeUserRole(assignmentId);
        return ApiResponse.ok(Map.of("assignmentId", assignmentId, "updated", true));
    }

    @GetMapping("/api/admin/menu-permissions")
    public ApiResponse<Map<String, Object>> permissions(@RequestParam Map<String, String> query) {
        return ApiResponse.ok(service.simpleList("permissions", query));
    }

    @PutMapping("/api/admin/menu-permissions")
    public ApiResponse<Object> savePermissions(@RequestBody Map<String, Object> body) {
        service.saveMenuPermissions(body);
        return ApiResponse.ok(Map.of("updated", true));
    }

    @GetMapping("/api/admin/menu-tree")
    public ApiResponse<Object> menuTree(@RequestParam Map<String, String> query) {
        return ApiResponse.ok(service.menuTree(query));
    }

    @GetMapping("/api/admin/menus")
    public ApiResponse<Map<String, Object>> menus(@RequestParam Map<String, String> query) {
        return ApiResponse.ok(service.simpleList("menus", query));
    }

    @PostMapping("/api/admin/menus")
    public ApiResponse<Object> createMenu(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.createMenu(body));
    }

    @PutMapping("/api/admin/menus/{menuId}")
    public ApiResponse<Object> updateMenu(@PathVariable UUID menuId, @RequestBody Map<String, Object> body) {
        service.updateMenu(menuId, body);
        return ApiResponse.ok(Map.of("menuId", menuId, "updated", true));
    }

    @PutMapping("/api/admin/menus/{menuId}/parent")
    public ApiResponse<Object> updateMenuParent(@PathVariable UUID menuId, @RequestBody Map<String, Object> body) {
        service.updateMenuParent(menuId, body);
        return ApiResponse.ok(Map.of("menuId", menuId, "updated", true));
    }

    @PutMapping("/api/admin/menus/reorder")
    public ApiResponse<Object> reorderMenus(@RequestBody Map<String, Object> body) {
        service.reorderMenus(body);
        return ApiResponse.ok(Map.of("updated", true));
    }

    @GetMapping("/api/admin/code-groups")
    public ApiResponse<Map<String, Object>> codeGroups(@RequestParam Map<String, String> query) {
        return ApiResponse.ok(service.simpleList("codeGroups", query));
    }

    @PostMapping("/api/admin/code-groups")
    public ApiResponse<Object> createCodeGroup(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.createCodeGroup(body));
    }

    @PutMapping("/api/admin/code-groups/{groupId}")
    public ApiResponse<Object> updateCodeGroup(@PathVariable String groupId, @RequestBody Map<String, Object> body) {
        service.updateCodeGroup(groupId, body);
        return ApiResponse.ok(Map.of("groupId", groupId, "updated", true));
    }

    @GetMapping("/api/admin/code-groups/{groupId}/codes")
    public ApiResponse<Map<String, Object>> codes(@PathVariable String groupId, @RequestParam Map<String, String> query) {
        return ApiResponse.ok(service.listCodes(groupId, query));
    }

    @PostMapping("/api/admin/code-groups/{groupId}/codes")
    public ApiResponse<Object> createCode(@PathVariable String groupId, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.createCode(groupId, body));
    }

    @PutMapping("/api/admin/code-groups/{groupId}/codes/{codeValue}")
    public ApiResponse<Object> updateCode(@PathVariable String groupId, @PathVariable String codeValue, @RequestBody Map<String, Object> body) {
        service.updateCode(groupId, codeValue, body);
        return ApiResponse.ok(Map.of("groupId", groupId, "codeValue", codeValue, "updated", true));
    }
}
