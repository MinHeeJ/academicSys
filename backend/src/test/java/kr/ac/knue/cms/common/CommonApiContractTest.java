package kr.ac.knue.cms.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import kr.ac.knue.cms.common.auth.RoleAccessInterceptor;
import kr.ac.knue.cms.common.auth.WebMvcConfig;
import kr.ac.knue.cms.common.domain.AuthService;
import kr.ac.knue.cms.common.domain.CommonRecordService;
import kr.ac.knue.cms.common.domain.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest
@Import({RoleAccessInterceptor.class, WebMvcConfig.class})
class CommonApiContractTest {
    private static final String SAVE_BODY = "{\"naturalKey\":\"CONTRACT-1\",\"statusCode\":\"CONFIRMED\"}";

    @Autowired MockMvc mockMvc;
    @MockBean CommonRecordService service;
    @MockBean AuthService authService;

    @BeforeEach
    void setUpContractFixtures() {
        PageResult<Map<String, Object>> page = new PageResult<>(List.of(Map.of("naturalKey", "CONTRACT-1", "name", "계약 검증 데이터")), 0, 20, 1);
        when(service.find(anyString(), anyInt(), anyInt(), any())).thenReturn(page);
        when(service.save(anyString(), any(), anyString(), anyString())).thenReturn(Map.of("recordType", "contract", "naturalKey", "CONTRACT-1", "statusCode", "CONFIRMED"));
        when(service.health()).thenReturn(Map.of("status", "UP", "database", "UP", "flywayMigrations", 2));
        when(service.findKorusFaculty()).thenReturn(List.of(Map.of("personnelNo", "KORUS-1001", "name", "김교수", "department", "KNUE-CSE", "employmentStatus", "ACTIVE")));
        when(service.findKorusOrganizations()).thenReturn(List.of(Map.of("orgCode", "KNUE-CSE", "orgName", "컴퓨터교육과", "orgType", "DEPARTMENT")));
        when(service.findKorusAppointments()).thenReturn(List.of(Map.of("appointmentCode", "CHAIR", "personnelNo", "KORUS-1001", "orgCode", "KNUE-CSE")));
        when(authService.login(anyString(), anyString(), anyString())).thenReturn(Map.of("userId", "admin", "roles", List.of("R09"), "landingPath", "/admin/dashboard"));
    }

    @Test
    void openapi_contract_fixture_is_loaded_from_classpath() throws Exception {
        ClassPathResource resource = new ClassPathResource("contracts/openapi.yaml");
        assertThat(resource.exists()).isTrue();
        assertThat(resource.getContentAsString(StandardCharsets.UTF_8)).contains("/api/admin/users", "ApiResponse");
    }

    @Test
    void every_openapi_get_operation_has_literal_mockmvc_contract_call_and_response_body_assertion() throws Exception {
        mockMvc.perform(get("/api/admin/users").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/admin/organizations").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/admin/appointments").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/admin/roles").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/admin/user-roles").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/admin/menu-permissions").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/admin/function-permissions").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/admin/data-scopes").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/admin/period-permissions").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/admin/menu-tree").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/admin/code-groups").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/admin/code-groups/COMMON/codes").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/admin/settings").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/admin/base-years").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/areas").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/items").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/elements").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/managed-items").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/scores").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/allocation-rates").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/formulas").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/performance-dates").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/input-periods").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/edit-periods").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/appeal-periods").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/result-periods").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/department-chair-periods").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/evaluation/exception-periods").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/workflow/status-codes").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/workflow/transitions").header("X-User-Role", "R09").param("filter", "계약"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.size").value(20))
            .andExpect(jsonPath("$.data.content[0].naturalKey").value("CONTRACT-1"));
        mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.status").value("UP"));
        mockMvc.perform(get("/api/mock/korus/v1/faculty"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data[0].personnelNo").value("KORUS-1001"));
        mockMvc.perform(get("/api/mock/korus/v1/organizations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data[0].orgCode").value("KNUE-CSE"));
        mockMvc.perform(get("/api/mock/korus/v1/appointments"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data[0].appointmentCode").value("CHAIR"));
    }

    @Test
    void every_openapi_write_operation_has_literal_mockmvc_contract_call_and_saved_side_effect_assertion() throws Exception {
        mockMvc.perform(post("/api/admin/user-roles").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/admin/menu-permissions").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/admin/function-permissions").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/admin/data-scopes").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/admin/period-permissions").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/admin/menu-tree").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/admin/menus/MENU-ROOT").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/admin/settings").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/admin/base-years").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/areas").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/items").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/elements").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/managed-items").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/scores").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/allocation-rates").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/formulas").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/performance-dates").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/input-periods").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/edit-periods").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/appeal-periods").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/result-periods").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/department-chair-periods").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/evaluation/exception-periods").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/workflow/status-codes").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        mockMvc.perform(put("/api/workflow/transitions").header("X-User-Role", "R09").header("X-User-Id", "admin").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.naturalKey").value("CONTRACT-1"))
            .andExpect(jsonPath("$.data.statusCode").value("CONFIRMED"));
        verify(service, atLeastOnce()).save(anyString(), any(), anyString(), anyString());
    }

    @Test
    void request_id_header_is_server_generated_and_never_echoes_request_header_input() throws Exception {
        mockMvc.perform(get("/api/health").header("X-Request-Id", "REQ-2026_abc.123"))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Request-Id", org.hamcrest.Matchers.matchesPattern("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")))
            .andExpect(header().string("X-Request-Id", org.hamcrest.Matchers.not("REQ-2026_abc.123")))
            .andExpect(jsonPath("$.requestId", org.hamcrest.Matchers.matchesPattern("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")))
            .andExpect(jsonPath("$.requestId", org.hamcrest.Matchers.not("REQ-2026_abc.123")));

        mockMvc.perform(get("/api/health").header("X-Request-Id", "bad,request"))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Request-Id", org.hamcrest.Matchers.matchesPattern("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")))
            .andExpect(header().string("X-Request-Id", org.hamcrest.Matchers.not("bad,request")))
            .andExpect(jsonPath("$.requestId", org.hamcrest.Matchers.matchesPattern("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")))
            .andExpect(jsonPath("$.requestId", org.hamcrest.Matchers.not("bad,request")));
    }

    @Test
    void login_operation_uses_service_flow_and_returns_session_contract() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"loginId\":\"admin\",\"role\":\"R09\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.userId").value("admin"))
            .andExpect(jsonPath("$.data.roles[0]").value("R09"));

        verify(authService).login(anyString(), anyString(), anyString());
    }

    @Test
    void login_requires_login_id_and_never_leaks_sensitive_error() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.error.code").value("INVALID_REQUEST"))
            .andExpect(jsonPath("$.error.message").value("loginId는 필수입니다."));
    }

    @Test
    void write_endpoint_validates_required_natural_key_before_persistence() throws Exception {
        when(service.save(anyString(), any(), anyString(), anyString())).thenThrow(new IllegalArgumentException("naturalKey 또는 code는 필수입니다."));

        mockMvc.perform(put("/api/admin/settings").header("X-User-Role", "R09").contentType(MediaType.APPLICATION_JSON).content("{\"settingValue\":\"20\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.error.code").value("INVALID_REQUEST"));
    }

    @Test
    void portal_filtering_blocks_low_privilege_admin_write_call() throws Exception {
        mockMvc.perform(put("/api/admin/menu-permissions").header("X-User-Role", "R01").contentType(MediaType.APPLICATION_JSON).content(SAVE_BODY))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.error.code").value("ACCESS_DENIED"));
    }
}
