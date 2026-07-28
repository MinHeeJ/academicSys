package kr.ac.knue.common.admin;

import java.util.Map;

public class AdminSqlProvider {
    public String listUsers(Map<String, Object> params) {
        StringBuilder sql = new StringBuilder("""
                SELECT ua.user_id AS "userId", ua.login_id AS "loginId", ua.staff_no AS "staffNo", ua.status, ua.updated_at AS "updatedAt",
                       ks.name, ks.organization_code AS "organizationCode", o.organization_name AS "organizationName",
                       ks.position_name AS "positionName", ks.rank_name AS "rankName",
                       ks.employment_status AS "employmentStatus", ks.retired_at AS "retiredAt",
                       ks.last_synced_at AS "lastSyncedAt",
                       COALESCE(string_agg(r.role_code || ':' || r.role_name, ',' ORDER BY r.role_code), '') AS roles
                FROM user_account ua
                LEFT JOIN korus_staff_snapshot ks ON ks.staff_no = ua.staff_no
                LEFT JOIN organization o ON o.organization_code = ks.organization_code
                LEFT JOIN user_role_assignment ura ON ura.user_id = ua.user_id AND ura.status = 'ACTIVE'
                LEFT JOIN role r ON r.role_code = ura.role_code
                WHERE ua.status <> 'DELETED'
                """);
        appendKeyword(sql, params, "ua.login_id", "ks.name", "ks.organization_code", "ks.rank_name", "ks.employment_status", "r.role_code", "ua.status");
        appendText(sql, params, "userId", "CAST(ua.user_id AS TEXT)");
        appendText(sql, params, "name", "ks.name");
        appendText(sql, params, "email", "ua.login_id");
        appendText(sql, params, "role", "r.role_code");
        appendText(sql, params, "status", "ua.status");
        sql.append(" GROUP BY ua.user_id, ua.login_id, ua.staff_no, ua.status, ua.updated_at, ks.name, ks.organization_code, o.organization_name, ks.position_name, ks.rank_name, ks.employment_status, ks.retired_at, ks.last_synced_at ORDER BY ua.login_id LIMIT #{size} OFFSET #{offset}");
        return sql.toString();
    }

    public String simpleList(Map<String, Object> params) {
        String type = String.valueOf(params.get("type"));
        StringBuilder sql = switch (type) {
            case "organizations" -> new StringBuilder(withKeyword("SELECT organization_code AS \"organizationCode\", parent_organization_code AS \"parentOrganizationCode\", organization_name AS \"organizationName\", organization_type AS \"organizationType\", status, valid_from AS \"validFrom\", valid_to AS \"validTo\", updated_at AS \"updatedAt\" FROM organization WHERE status <> 'DELETED'", params, "organization_code", "organization_name", "organization_type"));
            case "roles" -> new StringBuilder(withKeyword("SELECT role_code AS \"roleCode\", role_name AS \"roleName\", purpose, assignment_basis AS \"assignmentBasis\", data_scope_default AS \"dataScopeDefault\", status, updated_at AS \"updatedAt\" FROM role WHERE status <> 'DELETED'", params, "role_code", "role_name", "purpose", "status"));
            case "userRoles" -> new StringBuilder(withKeyword("SELECT ura.assignment_id AS \"assignmentId\", ua.user_id AS \"userId\", ua.login_id AS \"loginId\", ks.name, ura.role_code AS \"roleCode\", r.role_name AS \"roleName\", ura.assignment_type AS \"assignmentType\", ura.status, ura.valid_from AS \"validFrom\", ura.valid_to AS \"validTo\", ura.approved_by AS \"approvedBy\", ura.updated_at AS \"updatedAt\" FROM user_role_assignment ura JOIN user_account ua ON ua.user_id = ura.user_id LEFT JOIN korus_staff_snapshot ks ON ks.staff_no = ua.staff_no JOIN role r ON r.role_code = ura.role_code WHERE ura.status <> 'DELETED'", params, "ua.login_id", "ks.name", "ura.role_code", "r.role_name", "ura.status"));
            case "permissions" -> new StringBuilder(withKeyword("SELECT mp.permission_id AS \"permissionId\", m.menu_id AS \"menuId\", m.menu_name AS \"menuName\", m.url, mp.target_type AS \"targetType\", mp.target_id AS \"targetId\", mp.can_access AS \"canAccess\", mp.status, mp.updated_at AS \"updatedAt\" FROM menu_permission mp JOIN menu m ON m.menu_id = mp.menu_id WHERE mp.status <> 'DELETED'", params, "m.menu_name", "m.url", "mp.target_type", "mp.target_id", "mp.status"));
            case "menus" -> new StringBuilder(withKeyword("SELECT menu_id AS \"menuId\", parent_menu_id AS \"parentMenuId\", menu_code AS \"menuCode\", menu_name AS \"menuName\", screen_id AS \"screenId\", url, icon, business_domain AS \"businessDomain\", description, sort_order AS \"sortOrder\", status, updated_at AS \"updatedAt\" FROM menu WHERE status <> 'DELETED'", params, "menu_code", "menu_name", "screen_id", "url", "status"));
            case "codeGroups" -> new StringBuilder(withKeyword("SELECT group_id AS \"groupId\", group_name AS \"groupName\", description, managing_department AS \"managingDepartment\", status, updated_at AS \"updatedAt\" FROM code_group WHERE status <> 'DELETED'", params, "group_id", "group_name", "description", "managing_department", "status"));
            default -> throw new IllegalArgumentException("unsupported type");
        };
        if ("userRoles".equals(type)) {
            appendText(sql, params, "status", "ura.status");
        } else if ("permissions".equals(type)) {
            appendText(sql, params, "status", "mp.status");
        } else {
            appendText(sql, params, "status", "status");
        }
        if ("menus".equals(type)) {
            appendText(sql, params, "menuName", "menu_name");
            appendText(sql, params, "route", "url");
            appendEnabled(sql, params);
            sql.append(" ORDER BY sort_order LIMIT #{size} OFFSET #{offset}");
        } else if ("roles".equals(type)) {
            sql.append(" ORDER BY role_code LIMIT #{size} OFFSET #{offset}");
        } else if ("organizations".equals(type)) {
            sql.append(" ORDER BY organization_code LIMIT #{size} OFFSET #{offset}");
        } else if ("userRoles".equals(type)) {
            sql.append(" ORDER BY ua.login_id, ura.role_code LIMIT #{size} OFFSET #{offset}");
        } else if ("permissions".equals(type)) {
            sql.append(" ORDER BY m.sort_order LIMIT #{size} OFFSET #{offset}");
        } else {
            sql.append(" ORDER BY group_id LIMIT #{size} OFFSET #{offset}");
        }
        return sql.toString();
    }

    public String listCodes(Map<String, Object> params) {
        String sql = "SELECT code_id AS \"codeId\", group_id AS \"groupId\", code_value AS \"codeValue\", code_name AS \"codeName\", parent_code_id AS \"parentCodeId\", sort_order AS \"sortOrder\", attributes, status, valid_from AS \"validFrom\", valid_to AS \"validTo\", updated_at AS \"updatedAt\" FROM code_detail WHERE group_id = #{groupId} AND status <> 'DELETED'";
        sql = withKeyword(sql, params, "code_value", "code_name", "attributes", "status");
        StringBuilder builder = new StringBuilder(sql);
        appendText(builder, params, "codeId", "CAST(code_id AS TEXT)");
        appendText(builder, params, "codeName", "code_name");
        appendEnabled(builder, params);
        return builder + " ORDER BY sort_order, code_value LIMIT #{size} OFFSET #{offset}";
    }

    public String menuTree(Map<String, Object> params) {
        StringBuilder sql = new StringBuilder("SELECT menu_id AS \"menuId\", parent_menu_id AS \"parentMenuId\", menu_code AS \"menuCode\", menu_name AS \"menuName\", screen_id AS \"screenId\", url, sort_order AS \"sortOrder\", status FROM menu WHERE status <> 'DELETED'");
        appendKeyword(sql, params, "menu_code", "menu_name", "screen_id", "url", "status");
        appendText(sql, params, "menuName", "menu_name");
        appendText(sql, params, "route", "url");
        appendEnabled(sql, params);
        sql.append(" ORDER BY parent_menu_id NULLS FIRST, sort_order, menu_name LIMIT #{size} OFFSET #{offset}");
        return sql.toString();
    }

    private String withKeyword(String base, Map<String, Object> params, String... columns) {
        StringBuilder sql = new StringBuilder(base);
        appendKeyword(sql, params, columns);
        return sql.toString();
    }

    private void appendKeyword(StringBuilder sql, Map<String, Object> params, String... columns) {
        Object keyword = params.get("keyword");
        if (keyword != null && !String.valueOf(keyword).isBlank()) {
            sql.append(" AND (");
            for (int i = 0; i < columns.length; i++) {
                if (i > 0) {
                    sql.append(" OR ");
                }
                sql.append("LOWER(CAST(").append(columns[i]).append(" AS TEXT)) LIKE LOWER(#{keywordLike})");
            }
            sql.append(')');
        }
    }

    private void appendText(StringBuilder sql, Map<String, Object> params, String key, String column) {
        Object value = params.get(key);
        if (value != null && !String.valueOf(value).isBlank()) {
            sql.append(" AND LOWER(CAST(").append(column).append(" AS TEXT)) LIKE LOWER(#{").append(key).append("Like})");
        }
    }

    private void appendEnabled(StringBuilder sql, Map<String, Object> params) {
        Object enabled = params.get("enabled");
        if (enabled != null && !String.valueOf(enabled).isBlank()) {
            if (Boolean.parseBoolean(String.valueOf(enabled))) {
                sql.append(" AND status = 'ACTIVE'");
            } else {
                sql.append(" AND status <> 'ACTIVE'");
            }
        }
    }
}