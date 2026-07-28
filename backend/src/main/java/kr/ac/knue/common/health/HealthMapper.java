package kr.ac.knue.common.health;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Select;

public interface HealthMapper {
    @Select("""
            SELECT component_key AS "componentKey", stack_area AS "stackArea", component_name AS "componentName",
                   required_version AS "requiredVersion", status, source_document AS "sourceDocument",
                   updated_at AS "updatedAt"
            FROM version_b_o_m
            WHERE status = 'ACTIVE'
            ORDER BY stack_area, component_key
            """)
    List<Map<String, Object>> findActiveVersionBom();
}
