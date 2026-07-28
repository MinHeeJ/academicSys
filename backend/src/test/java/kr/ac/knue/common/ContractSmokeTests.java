package kr.ac.knue.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class ContractSmokeTests {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void openapi_contract_fixture_is_available_for_contract_tests() throws Exception {
        ClassPathResource resource = new ClassPathResource("contracts/openapi.yaml");
        assertThat(resource.exists()).isTrue();
        assertThat(resource.getContentAsString(java.nio.charset.StandardCharsets.UTF_8)).contains("operationId: login", "/api/admin/users");
    }

    @Test
    void health_returns_api_response_envelope_and_db_backed_version_bom() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(jsonPath("$.data.versionBom.spring_boot.requiredVersion").value("3.3.x"))
                .andExpect(jsonPath("$.data.versionBom.postgres.requiredVersion").value("16.x"));
    }

    @Test
    void auth_contract_login_me_logout_and_validation_errors() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"loginId\":\"admin\",\"password\":\"admin\"}"))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("SESSION"))
                .andExpect(jsonPath("$.data.loginId").value("admin"))
                .andExpect(jsonPath("$.data.roles[0].roleCode").value("R09"))
                .andReturn();

        Cookie session = login.getResponse().getCookie("SESSION");
        mockMvc.perform(get("/api/me").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.loginId").value("admin"));

        mockMvc.perform(post("/api/auth/logout").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("loggedOut"));
    }

    @Test
    void admin_main_api_groups_cover_read_write_validation_and_not_found_contracts() throws Exception {
        Cookie session = adminSession();
        mockMvc.perform(get("/api/admin/navigation").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].url").exists());

        mockMvc.perform(get("/api/admin/users?keyword=admin").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].loginId").value("admin"));

        mockMvc.perform(patch("/api/admin/users/00000000-0000-0000-0000-000000000002/status").cookie(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"INACTIVE\",\"reason\":\"테스트\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updated").value(true));

        mockMvc.perform(patch("/api/admin/users/00000000-0000-0000-0000-000000000001/status").cookie(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"UNKNOWN\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));

        mockMvc.perform(get("/api/admin/organizations").cookie(session)).andExpect(status().isOk()).andExpect(jsonPath("$.data.items").isArray());
        mockMvc.perform(get("/api/admin/organizations/tree").cookie(session)).andExpect(status().isOk());
        mockMvc.perform(put("/api/admin/organizations/EDU/relationship").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"parentOrganizationCode\":\"KNUE\",\"validFrom\":\"2026-01-01\",\"reason\":\"조직개편\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/roles").cookie(session)).andExpect(status().isOk()).andExpect(jsonPath("$.data.items[0].roleCode").exists());
        mockMvc.perform(post("/api/admin/roles").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"roleCode\":\"R10\",\"roleName\":\"검증역할\",\"purpose\":\"계약 테스트\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/admin/roles/R10").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"roleName\":\"검증역할수정\",\"purpose\":\"수정\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/user-roles").cookie(session)).andExpect(status().isOk());
        mockMvc.perform(post("/api/admin/user-roles").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"userId\":\"00000000-0000-0000-0000-000000000002\",\"roleCode\":\"R02\",\"approvedBy\":\"admin\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/menu-permissions").cookie(session)).andExpect(status().isOk());
        mockMvc.perform(put("/api/admin/menu-permissions").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"targetType\":\"ROLE\",\"targetId\":\"R09\",\"menuIds\":[\"20000000-0000-0000-0000-000000000011\"]}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/menu-tree").cookie(session)).andExpect(status().isOk());
        mockMvc.perform(get("/api/admin/menus").cookie(session)).andExpect(status().isOk());
        mockMvc.perform(post("/api/admin/menus").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"menuCode\":\"TEST_MENU\",\"menuName\":\"테스트 메뉴\",\"url\":\"/admin/test\",\"sortOrder\":99}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.menuId").exists());

        mockMvc.perform(get("/api/admin/code-groups").cookie(session)).andExpect(status().isOk());
        mockMvc.perform(post("/api/admin/code-groups").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"groupId\":\"TEST\",\"groupName\":\"테스트그룹\",\"description\":\"계약\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/admin/code-groups/TEST").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"groupName\":\"테스트그룹수정\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/admin/code-groups/STATUS/codes").cookie(session)).andExpect(status().isOk());
        mockMvc.perform(post("/api/admin/code-groups/TEST/codes").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"codeValue\":\"A\",\"codeName\":\"A코드\",\"sortOrder\":1,\"validFrom\":\"2026-01-01\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/admin/code-groups/TEST/codes/A").cookie(session).contentType(MediaType.APPLICATION_JSON).content("{\"codeName\":\"A코드수정\",\"sortOrder\":2,\"status\":\"ACTIVE\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void permission_bypass_allows_guest_and_low_role_admin_contract_flows_to_reach_business_validation() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items").isArray());

        jdbcTemplate.update("""
                UPDATE user_account
                SET status = 'ACTIVE', updated_by = 'contract-test', change_reason = '권한 우회 계약 사전조건'
                WHERE user_id = CAST('00000000-0000-0000-0000-000000000002' AS UUID)
                """);

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"loginId\":\"professor\",\"password\":\"admin\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Cookie lowRoleSession = login.getResponse().getCookie("SESSION");

        mockMvc.perform(get("/api/admin/roles").cookie(lowRoleSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items").isArray());

        mockMvc.perform(patch("/api/admin/users/00000000-0000-0000-0000-000000000002/status").cookie(lowRoleSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"UNKNOWN\",\"reason\":\"권한 우회 검증\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void menu_tree_contract_returns_children_and_reorder_validates_parent_sort_payload() throws Exception {
        Cookie session = adminSession();

        mockMvc.perform(get("/api/admin/menu-tree").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].children").isArray());

        mockMvc.perform(put("/api/admin/menus/reorder").cookie(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"menuId\":\"20000000-0000-0000-0000-000000000031\",\"parentId\":\"20000000-0000-0000-0000-000000000030\",\"sortOrder\":41},{\"menuId\":\"20000000-0000-0000-0000-000000000032\",\"parentId\":\"20000000-0000-0000-0000-000000000030\",\"sortOrder\":42}],\"reason\":\"tree reorder 검증\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updated").value(true));

        mockMvc.perform(put("/api/admin/menus/reorder").cookie(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"menuId\":\"20000000-0000-0000-0000-000000000031\",\"parentId\":\"20000000-0000-0000-0000-000000000031\",\"sortOrder\":1}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void code_detail_group_scope_contract_updates_only_path_group() throws Exception {
        Cookie session = adminSession();

        mockMvc.perform(put("/api/admin/code-groups/AUTH_TYPE/codes/INTERNAL").cookie(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"groupId\":\"STATUS\",\"codeName\":\"내부계정수정\",\"sortOrder\":7,\"status\":\"ACTIVE\",\"reason\":\"group scope 검증\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.groupId").value("AUTH_TYPE"));

        mockMvc.perform(get("/api/admin/code-groups/AUTH_TYPE/codes?codeName=내부계정수정").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].groupId").value("AUTH_TYPE"));

        mockMvc.perform(get("/api/admin/code-groups/STATUS/codes?codeName=내부계정수정").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items").isEmpty());
    }

    @Test
    void delete_user_role_assignment_contract_revokes_assignment_and_changes_list_state() throws Exception {
        jdbcTemplate.update("""
                UPDATE user_role_assignment
                SET status = 'ACTIVE', updated_by = 'contract-test', change_reason = '삭제 계약 사전조건'
                WHERE assignment_id = CAST('10000000-0000-0000-0000-000000000002' AS UUID)
                """);
        Cookie session = adminSession();

        mockMvc.perform(delete("/api/admin/user-roles/10000000-0000-0000-0000-000000000002").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.assignmentId").value("10000000-0000-0000-0000-000000000002"))
                .andExpect(jsonPath("$.data.updated").value(true));

        mockMvc.perform(delete("/api/admin/user-roles/99999999-9999-9999-9999-999999999999").cookie(session))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));

        mockMvc.perform(get("/api/admin/user-roles?keyword=professor").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].assignmentId").value("10000000-0000-0000-0000-000000000002"))
                .andExpect(jsonPath("$.data.items[0].status").value("REVOKED"));
    }

    @Test
    void put_admin_menus_reorder_contract_persists_sort_order_and_validates_body() throws Exception {
        Cookie session = adminSession();

        mockMvc.perform(put("/api/admin/menus/reorder").cookie(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"menuId\":\"20000000-0000-0000-0000-000000000032\",\"sortOrder\":77}],\"reason\":\"정렬 계약 테스트\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.updated").value(true));

        mockMvc.perform(get("/api/admin/menus?keyword=CMN-FR-014").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].menuId").value("20000000-0000-0000-0000-000000000032"))
                .andExpect(jsonPath("$.data.items[0].sortOrder").value(77));

        mockMvc.perform(put("/api/admin/menus/reorder").cookie(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":\"bad\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void put_admin_menus_menu_id_contract_updates_body_and_reports_not_found() throws Exception {
        Cookie session = adminSession();

        mockMvc.perform(put("/api/admin/menus/20000000-0000-0000-0000-000000000032").cookie(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"menuName\":\"메뉴 정보 관리 수정\",\"url\":\"/admin/menus\",\"sortOrder\":42,\"status\":\"ACTIVE\",\"reason\":\"메뉴 수정 계약 테스트\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.menuId").value("20000000-0000-0000-0000-000000000032"))
                .andExpect(jsonPath("$.data.updated").value(true));

        mockMvc.perform(get("/api/admin/menus?keyword=메뉴 정보 관리 수정").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].menuName").value("메뉴 정보 관리 수정"))
                .andExpect(jsonPath("$.data.items[0].url").value("/admin/menus"));

        mockMvc.perform(put("/api/admin/menus/99999999-9999-9999-9999-999999999999").cookie(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"menuName\":\"없는 메뉴\",\"url\":\"/admin/missing\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }

    @Test
    void put_admin_menus_menu_id_parent_contract_updates_parent_and_validates_target() throws Exception {
        Cookie session = adminSession();

        mockMvc.perform(put("/api/admin/menus/20000000-0000-0000-0000-000000000032/parent").cookie(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"parentMenuId\":\"20000000-0000-0000-0000-000000000030\",\"reason\":\"부모 메뉴 계약 테스트\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.menuId").value("20000000-0000-0000-0000-000000000032"))
                .andExpect(jsonPath("$.data.updated").value(true));

        mockMvc.perform(get("/api/admin/menus?keyword=CMN-FR-014").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].parentMenuId").value("20000000-0000-0000-0000-000000000030"));

        mockMvc.perform(put("/api/admin/menus/99999999-9999-9999-9999-999999999999/parent").cookie(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"parentMenuId\":\"20000000-0000-0000-0000-000000000030\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }

    @Test
    void put_admin_users_user_id_roles_contract_replaces_role_set_and_validates_body() throws Exception {
        Cookie session = adminSession();

        mockMvc.perform(put("/api/admin/users/00000000-0000-0000-0000-000000000002/roles").cookie(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roleCodes\":[\"R01\",\"R02\"],\"assignmentType\":\"MANUAL\",\"approvedBy\":\"admin\",\"reason\":\"역할 교체 계약 테스트\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.userId").value("00000000-0000-0000-0000-000000000002"))
                .andExpect(jsonPath("$.data.updated").value(true));

        mockMvc.perform(get("/api/admin/users?keyword=professor").cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].loginId").value("professor"))
                .andExpect(jsonPath("$.data.items[0].roles").value("R01:교원,R02:학과장"));

        mockMvc.perform(put("/api/admin/users/00000000-0000-0000-0000-000000000002/roles").cookie(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roleCodes\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    private Cookie adminSession() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"loginId\":\"admin\",\"password\":\"admin\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return login.getResponse().getCookie("SESSION");
    }
}
