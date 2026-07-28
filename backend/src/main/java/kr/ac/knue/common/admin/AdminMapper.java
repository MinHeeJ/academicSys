package kr.ac.knue.common.admin;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

public interface AdminMapper {
    @SelectProvider(type = AdminSqlProvider.class, method = "listUsers")
    List<Map<String, Object>> listUsers(Map<String, Object> params);

    @SelectProvider(type = AdminSqlProvider.class, method = "simpleList")
    List<Map<String, Object>> simpleList(Map<String, Object> params);

    @SelectProvider(type = AdminSqlProvider.class, method = "listCodes")
    List<Map<String, Object>> listCodes(Map<String, Object> params);

    @Select("SELECT menu_id AS \"menuId\", parent_menu_id AS \"parentMenuId\", menu_code AS \"menuCode\", menu_name AS \"menuName\", screen_id AS \"screenId\", url, sort_order AS \"sortOrder\", status FROM menu WHERE status = 'ACTIVE' ORDER BY sort_order")
    List<Map<String, Object>> menuTree();

    @Select("SELECT menu_id AS \"menuId\", parent_menu_id AS \"parentMenuId\", menu_code AS \"menuCode\", menu_name AS \"menuName\", screen_id AS \"screenId\", url, sort_order AS \"sortOrder\", status FROM menu WHERE status = 'ACTIVE' AND url IS NOT NULL ORDER BY sort_order")
    List<Map<String, Object>> navigation();

    @Update("UPDATE user_account SET status = #{status}, updated_at = CURRENT_TIMESTAMP, updated_by = #{actor}, change_reason = #{reason} WHERE user_id = #{userId}")
    int updateUserStatus(@Param("userId") UUID userId, @Param("status") String status, @Param("actor") String actor, @Param("reason") String reason);

    @Update("UPDATE user_role_assignment SET status = 'REVOKED', updated_at = CURRENT_TIMESTAMP, updated_by = #{actor}, change_reason = #{reason} WHERE user_id = #{userId} AND status = 'ACTIVE'")
    int revokeUserRoles(@Param("userId") UUID userId, @Param("actor") String actor, @Param("reason") String reason);

    @Update("UPDATE user_role_assignment SET status = 'REVOKED', updated_at = CURRENT_TIMESTAMP, updated_by = #{actor}, change_reason = #{reason} WHERE assignment_id = #{assignmentId} AND status = 'ACTIVE'")
    int revokeUserRoleAssignment(@Param("assignmentId") UUID assignmentId, @Param("actor") String actor, @Param("reason") String reason);

    @Insert("INSERT INTO user_role_assignment(assignment_id, user_id, role_code, assignment_type, status, valid_from, valid_to, approved_by, change_reason, created_by, updated_by) VALUES (#{assignmentId}, #{userId}, #{roleCode}, #{assignmentType}, 'ACTIVE', CURRENT_DATE, #{validTo}, #{approvedBy}, #{reason}, #{actor}, #{actor})")
    void insertUserRole(@Param("assignmentId") UUID assignmentId, @Param("userId") UUID userId, @Param("roleCode") String roleCode, @Param("assignmentType") String assignmentType, @Param("validTo") String validTo, @Param("approvedBy") String approvedBy, @Param("reason") String reason, @Param("actor") String actor);

    @Update("UPDATE organization SET parent_organization_code = #{parentCode}, valid_from = CAST(#{validFrom} AS DATE), valid_to = CAST(#{validTo} AS DATE), updated_at = CURRENT_TIMESTAMP, updated_by = #{actor}, change_reason = #{reason} WHERE organization_code = #{organizationCode}")
    int updateOrganizationRelationship(@Param("organizationCode") String organizationCode, @Param("parentCode") String parentCode, @Param("validFrom") String validFrom, @Param("validTo") String validTo, @Param("actor") String actor, @Param("reason") String reason);

    @Insert("INSERT INTO role(role_code, role_name, purpose, assignment_basis, data_scope_default, status, created_by, updated_by, change_reason) VALUES (#{roleCode}, #{roleName}, #{purpose}, #{assignmentBasis}, #{dataScopeDefault}, 'ACTIVE', #{actor}, #{actor}, #{reason})")
    void insertRole(Map<String, Object> body);

    @Update("UPDATE role SET role_name = #{roleName}, purpose = #{purpose}, assignment_basis = #{assignmentBasis}, data_scope_default = #{dataScopeDefault}, updated_at = CURRENT_TIMESTAMP, updated_by = #{actor}, change_reason = #{reason} WHERE role_code = #{roleCode}")
    int updateRole(Map<String, Object> body);

    @Insert("INSERT INTO menu_permission(permission_id, menu_id, target_type, target_id, can_access, status, created_by, updated_by, change_reason) VALUES (#{permissionId}, #{menuId}, #{targetType}, #{targetId}, #{canAccess}, 'ACTIVE', #{actor}, #{actor}, #{reason})")
    void insertMenuPermission(Map<String, Object> body);

    @Delete("DELETE FROM menu_permission WHERE target_type = #{targetType} AND target_id = #{targetId}")
    int deleteMenuPermissions(@Param("targetType") String targetType, @Param("targetId") String targetId);

    @Insert("INSERT INTO menu(menu_id, parent_menu_id, menu_code, menu_name, screen_id, url, icon, business_domain, description, sort_order, status, created_by, updated_by, change_reason) VALUES (#{menuId}, #{parentMenuId}, #{menuCode}, #{menuName}, #{screenId}, #{url}, #{icon}, #{businessDomain}, #{description}, #{sortOrder}, 'ACTIVE', #{actor}, #{actor}, #{reason})")
    void insertMenu(Map<String, Object> body);

    @Update("UPDATE menu SET parent_menu_id = #{parentMenuId}, menu_name = #{menuName}, screen_id = #{screenId}, url = #{url}, icon = #{icon}, business_domain = #{businessDomain}, description = #{description}, status = #{status}, updated_at = CURRENT_TIMESTAMP, updated_by = #{actor}, change_reason = #{reason} WHERE menu_id = #{menuId}")
    int updateMenu(Map<String, Object> body);

    @Update("UPDATE menu SET parent_menu_id = #{parentMenuId}, updated_at = CURRENT_TIMESTAMP, updated_by = #{actor}, change_reason = #{reason} WHERE menu_id = #{menuId}")
    int updateMenuParent(Map<String, Object> body);

    @Update("UPDATE menu SET sort_order = #{sortOrder}, updated_at = CURRENT_TIMESTAMP, updated_by = #{actor}, change_reason = #{reason} WHERE menu_id = #{menuId}")
    int updateMenuOrder(Map<String, Object> body);

    @Insert("INSERT INTO code_group(group_id, group_name, description, managing_department, status, created_by, updated_by, change_reason) VALUES (#{groupId}, #{groupName}, #{description}, #{managingDepartment}, 'ACTIVE', #{actor}, #{actor}, #{reason})")
    void insertCodeGroup(Map<String, Object> body);

    @Update("UPDATE code_group SET group_name = #{groupName}, description = #{description}, managing_department = #{managingDepartment}, status = #{status}, updated_at = CURRENT_TIMESTAMP, updated_by = #{actor}, change_reason = #{reason} WHERE group_id = #{groupId}")
    int updateCodeGroup(Map<String, Object> body);

    @Insert("INSERT INTO code_detail(code_id, group_id, code_value, code_name, parent_code_id, sort_order, attributes, status, valid_from, valid_to, created_by, updated_by, change_reason) VALUES (#{codeId}, #{groupId}, #{codeValue}, #{codeName}, #{parentCodeId}, #{sortOrder}, #{attributes}, 'ACTIVE', CAST(#{validFrom} AS DATE), CAST(#{validTo} AS DATE), #{actor}, #{actor}, #{reason})")
    void insertCode(Map<String, Object> body);

    @Update("UPDATE code_detail SET code_name = #{codeName}, parent_code_id = #{parentCodeId}, sort_order = #{sortOrder}, attributes = #{attributes}, status = #{status}, valid_from = CAST(#{validFrom} AS DATE), valid_to = CAST(#{validTo} AS DATE), updated_at = CURRENT_TIMESTAMP, updated_by = #{actor}, change_reason = #{reason} WHERE group_id = #{groupId} AND code_value = #{codeValue}")
    int updateCode(Map<String, Object> body);
}
