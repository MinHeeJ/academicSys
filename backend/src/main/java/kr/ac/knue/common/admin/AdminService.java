package kr.ac.knue.common.admin;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kr.ac.knue.common.api.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {
    private static final List<String> USER_STATUSES = List.of("ACTIVE", "INACTIVE", "LOCKED");
    private final AdminMapper mapper;

    public AdminService(AdminMapper mapper) {
        this.mapper = mapper;
    }

    public Map<String, Object> listUsers(String keyword, int page, int size) {
        return page(mapper.listUsers(params(keyword, page, size)), page, size);
    }

    public Map<String, Object> simpleList(String type, String keyword, int page, int size) {
        Map<String, Object> params = params(keyword, page, size);
        params.put("type", type);
        return page(mapper.simpleList(params), page, size);
    }

    public Map<String, Object> listCodes(String groupId, String keyword, int page, int size) {
        Map<String, Object> params = params(keyword, page, size);
        params.put("groupId", groupId);
        return page(mapper.listCodes(params), page, size);
    }

    public List<Map<String, Object>> menuTree() {
        return mapper.menuTree();
    }

    public List<Map<String, Object>> navigation() {
        return mapper.navigation();
    }

    @Transactional
    public void updateUserStatus(UUID userId, Map<String, Object> body) {
        String status = required(body, "status");
        if (!USER_STATUSES.contains(status)) {
            throw validation("허용되지 않은 사용자 상태입니다.");
        }
        ensureUpdated(mapper.updateUserStatus(userId, status, actor(body), reason(body)));
    }

    @Transactional
    public void replaceUserRoles(UUID userId, Map<String, Object> body) {
        Object rolesValue = body.get("roleCodes");
        if (!(rolesValue instanceof List<?> roleCodes) || roleCodes.isEmpty()) {
            throw validation("하나 이상의 역할을 선택해 주세요.");
        }
        mapper.revokeUserRoles(userId, actor(body), reason(body));
        for (Object roleCode : roleCodes) {
            mapper.insertUserRole(UUID.randomUUID(), userId, String.valueOf(roleCode), string(body.getOrDefault("assignmentType", "MANUAL")), string(body.get("validTo")), string(body.get("approvedBy")), reason(body), actor(body));
        }
    }

    @Transactional
    public void updateOrganizationRelationship(String organizationCode, Map<String, Object> body) {
        ensureUpdated(mapper.updateOrganizationRelationship(organizationCode, string(body.get("parentOrganizationCode")), required(body, "validFrom"), string(body.get("validTo")), actor(body), reason(body)));
    }

    @Transactional
    public Map<String, Object> createRole(Map<String, Object> body) {
        body = mutable(body);
        body.put("actor", actor(body));
        body.put("reason", reason(body));
        required(body, "roleCode");
        required(body, "roleName");
        mapper.insertRole(body);
        return body;
    }

    @Transactional
    public void updateRole(String roleCode, Map<String, Object> body) {
        body = mutable(body);
        body.put("roleCode", roleCode);
        body.put("actor", actor(body));
        body.put("reason", reason(body));
        required(body, "roleName");
        ensureUpdated(mapper.updateRole(body));
    }

    @Transactional
    public void assignUserRole(Map<String, Object> body) {
        UUID userId = UUID.fromString(required(body, "userId"));
        mapper.insertUserRole(UUID.randomUUID(), userId, required(body, "roleCode"), string(body.getOrDefault("assignmentType", "MANUAL")), string(body.get("validTo")), string(body.get("approvedBy")), reason(body), actor(body));
    }

    @Transactional
    public void revokeUserRole(UUID assignmentId) {
        ensureUpdated(mapper.revokeUserRoleAssignment(assignmentId, "admin", "사용자 역할 회수"));
    }

    @Transactional
    public void saveMenuPermissions(Map<String, Object> body) {
        String targetType = required(body, "targetType");
        String targetId = required(body, "targetId");
        Object menusValue = body.get("menuIds");
        if (!(menusValue instanceof List<?> menuIds)) {
            throw validation("메뉴 목록을 입력해 주세요.");
        }
        mapper.deleteMenuPermissions(targetType, targetId);
        for (Object menuId : menuIds) {
            Map<String, Object> row = mutable(body);
            row.put("permissionId", UUID.randomUUID());
            row.put("menuId", UUID.fromString(String.valueOf(menuId)));
            row.put("canAccess", true);
            row.put("actor", actor(body));
            row.put("reason", reason(body));
            mapper.insertMenuPermission(row);
        }
    }

    @Transactional
    public Map<String, Object> createMenu(Map<String, Object> body) {
        body = mutable(body);
        body.put("menuId", UUID.randomUUID());
        body.put("parentMenuId", uuidOrNull(body.get("parentMenuId")));
        body.put("actor", actor(body));
        body.put("reason", reason(body));
        required(body, "menuCode");
        required(body, "menuName");
        mapper.insertMenu(body);
        return body;
    }

    @Transactional
    public void updateMenu(UUID menuId, Map<String, Object> body) {
        body = mutable(body);
        body.put("menuId", menuId);
        body.put("parentMenuId", uuidOrNull(body.get("parentMenuId")));
        body.put("actor", actor(body));
        body.put("reason", reason(body));
        if (body.get("status") == null) {
            body.put("status", "ACTIVE");
        }
        required(body, "menuName");
        ensureUpdated(mapper.updateMenu(body));
    }

    @Transactional
    public void updateMenuParent(UUID menuId, Map<String, Object> body) {
        body = mutable(body);
        body.put("menuId", menuId);
        body.put("parentMenuId", uuidOrNull(body.get("parentMenuId")));
        body.put("actor", actor(body));
        body.put("reason", reason(body));
        ensureUpdated(mapper.updateMenuParent(body));
    }

    @Transactional
    public void reorderMenus(Map<String, Object> body) {
        Object items = body.get("items");
        if (!(items instanceof List<?> list)) {
            throw validation("정렬 항목을 입력해 주세요.");
        }
        for (Object item : list) {
            if (!(item instanceof Map<?, ?> raw)) {
                throw validation("정렬 항목 형식이 올바르지 않습니다.");
            }
            Map<String, Object> row = new LinkedHashMap<>();
            raw.forEach((k, v) -> row.put(String.valueOf(k), v));
            row.put("menuId", UUID.fromString(required(row, "menuId")));
            row.put("actor", actor(body));
            row.put("reason", reason(body));
            ensureUpdated(mapper.updateMenuOrder(row));
        }
    }

    @Transactional
    public Map<String, Object> createCodeGroup(Map<String, Object> body) {
        body = mutable(body);
        body.put("actor", actor(body));
        body.put("reason", reason(body));
        required(body, "groupId");
        required(body, "groupName");
        mapper.insertCodeGroup(body);
        return body;
    }

    @Transactional
    public void updateCodeGroup(String groupId, Map<String, Object> body) {
        body = mutable(body);
        body.put("groupId", groupId);
        body.put("actor", actor(body));
        body.put("reason", reason(body));
        if (body.get("status") == null) {
            body.put("status", "ACTIVE");
        }
        required(body, "groupName");
        ensureUpdated(mapper.updateCodeGroup(body));
    }

    @Transactional
    public Map<String, Object> createCode(String groupId, Map<String, Object> body) {
        body = mutable(body);
        body.put("groupId", groupId);
        body.put("codeId", UUID.randomUUID());
        body.put("parentCodeId", uuidOrNull(body.get("parentCodeId")));
        body.put("actor", actor(body));
        body.put("reason", reason(body));
        if (body.get("sortOrder") == null) {
            body.put("sortOrder", 0);
        }
        required(body, "codeValue");
        required(body, "codeName");
        mapper.insertCode(body);
        return body;
    }

    @Transactional
    public void updateCode(String groupId, String codeValue, Map<String, Object> body) {
        body = mutable(body);
        body.put("groupId", groupId);
        body.put("codeValue", codeValue);
        body.put("parentCodeId", uuidOrNull(body.get("parentCodeId")));
        body.put("actor", actor(body));
        body.put("reason", reason(body));
        if (body.get("status") == null) {
            body.put("status", "ACTIVE");
        }
        if (body.get("sortOrder") == null) {
            body.put("sortOrder", 0);
        }
        required(body, "codeName");
        ensureUpdated(mapper.updateCode(body));
    }

    private Map<String, Object> params(String keyword, int page, int size) {
        int safeSize = Math.max(1, Math.min(size, 100));
        int safePage = Math.max(0, page);
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("keyword", keyword);
        if (keyword != null && !keyword.isBlank()) {
            params.put("keywordLike", "%" + keyword + "%");
        }
        params.put("size", safeSize);
        params.put("offset", safePage * safeSize);
        return params;
    }

    private Map<String, Object> page(List<Map<String, Object>> rows, int page, int size) {
        return Map.of("items", rows, "page", page, "size", size, "count", rows.size());
    }

    private String required(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (value == null || String.valueOf(value).isBlank()) {
            throw validation(key + " 값은 필수입니다.");
        }
        return String.valueOf(value);
    }

    private String actor(Map<String, Object> body) {
        return string(body.getOrDefault("actor", "admin"));
    }

    private String reason(Map<String, Object> body) {
        return string(body.getOrDefault("reason", "관리자 변경"));
    }

    private String string(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private UUID uuidOrNull(Object value) {
        if (value == null || String.valueOf(value).isBlank()) {
            return null;
        }
        return UUID.fromString(String.valueOf(value));
    }

    private void ensureUpdated(int count) {
        if (count == 0) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "NOT_FOUND", "대상을 찾을 수 없습니다.", "REQ-010");
        }
    }

    private BusinessException validation(String message) {
        return new BusinessException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message, "REQ-010");
    }

    private Map<String, Object> mutable(Map<String, Object> source) {
        return new LinkedHashMap<>(source == null ? Map.of() : source);
    }
}
