package kr.ac.knue.common.auth;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface AuthMapper {
    @Select("""
            SELECT ua.user_id AS "userId", ua.login_id AS "loginId", ua.password_hash AS "passwordHash",
                   ua.staff_no AS "staffNo", ua.status, ks.name
            FROM user_account ua
            LEFT JOIN korus_staff_snapshot ks ON ks.staff_no = ua.staff_no
            WHERE ua.login_id = #{loginId} AND ua.status = 'ACTIVE'
            """)
    Map<String, Object> findUserForLogin(@Param("loginId") String loginId);

    @Insert("""
            INSERT INTO session(session_id, user_id, status, expires_at, created_at, updated_at)
            VALUES (#{sessionId}, #{userId}, 'ACTIVE', #{expiresAt}, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """)
    void createSession(@Param("sessionId") UUID sessionId, @Param("userId") UUID userId, @Param("expiresAt") OffsetDateTime expiresAt);

    @Select("""
            SELECT s.session_id AS "sessionId", s.user_id AS "userId", ua.login_id AS "loginId",
                   ua.staff_no AS "staffNo", ua.status, ks.name
            FROM session s
            JOIN user_account ua ON ua.user_id = s.user_id
            LEFT JOIN korus_staff_snapshot ks ON ks.staff_no = ua.staff_no
            WHERE s.session_id = #{sessionId} AND s.status = 'ACTIVE' AND s.expires_at > CURRENT_TIMESTAMP
            """)
    Map<String, Object> findSessionUser(@Param("sessionId") UUID sessionId);

    @Select("""
            SELECT r.role_code AS "roleCode", r.role_name AS "roleName"
            FROM user_role_assignment ura
            JOIN role r ON r.role_code = ura.role_code
            WHERE ura.user_id = #{userId} AND ura.status = 'ACTIVE'
              AND (ura.valid_from IS NULL OR ura.valid_from <= CURRENT_DATE)
              AND (ura.valid_to IS NULL OR ura.valid_to >= CURRENT_DATE)
            ORDER BY r.role_code
            """)
    List<Map<String, Object>> findRoles(@Param("userId") UUID userId);

    @Update("UPDATE session SET status = 'REVOKED', updated_at = CURRENT_TIMESTAMP WHERE session_id = #{sessionId}")
    int revokeSession(@Param("sessionId") UUID sessionId);
}
