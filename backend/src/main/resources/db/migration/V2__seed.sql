INSERT INTO version_b_o_m(component_key, stack_area, component_name, required_version, status, source_document) VALUES
('spring_boot', 'backend', 'Spring Boot', '3.3.x', 'ACTIVE', 'data-model.md'),
('node', 'frontend', 'Node.js', '20.x', 'ACTIVE', 'data-model.md'),
('vite', 'frontend', 'Vite', '5.x', 'ACTIVE', 'data-model.md'),
('react', 'frontend', 'React', '18.x', 'ACTIVE', 'data-model.md'),
('postgres', 'database', 'PostgreSQL', '16.x', 'ACTIVE', 'data-model.md')
ON CONFLICT (component_key) DO UPDATE SET
required_version = EXCLUDED.required_version,
status = EXCLUDED.status,
source_document = EXCLUDED.source_document,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO organization(organization_code, parent_organization_code, organization_name, organization_type, status, valid_from, created_by, updated_by, change_reason) VALUES
('KNUE', NULL, '한국교원대학교', 'UNIVERSITY', 'ACTIVE', CURRENT_DATE, 'seed', 'seed', '초기 시드'),
('EDU', 'KNUE', '교육학과', 'DEPARTMENT', 'ACTIVE', CURRENT_DATE, 'seed', 'seed', '초기 시드'),
('ADMIN', 'KNUE', '교수지원과', 'DEPARTMENT', 'ACTIVE', CURRENT_DATE, 'seed', 'seed', '초기 시드')
ON CONFLICT (organization_code) DO NOTHING;

INSERT INTO korus_staff_snapshot(staff_no, name, organization_code, position_name, rank_name, employment_status, retired_at, last_synced_at) VALUES
('A0001', '시스템관리자', 'ADMIN', '시스템관리자', '직원', 'ACTIVE', NULL, CURRENT_TIMESTAMP),
('P1001', '김교원', 'EDU', '교수', '정교수', 'ACTIVE', NULL, CURRENT_TIMESTAMP)
ON CONFLICT (staff_no) DO NOTHING;

INSERT INTO user_account(user_id, login_id, password_hash, staff_no, status, created_by, updated_by, change_reason) VALUES
('00000000-0000-0000-0000-000000000001', 'admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'A0001', 'ACTIVE', 'seed', 'seed', '초기 관리자'),
('00000000-0000-0000-0000-000000000002', 'professor', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'P1001', 'ACTIVE', 'seed', 'seed', '예시 사용자')
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO role(role_code, role_name, purpose, assignment_basis, data_scope_default, status, created_by, updated_by, change_reason) VALUES
('R01', '교원', '본인 관련 업무를 수행하는 일반 사용자 역할', '교원 인사 snapshot', '본인', 'ACTIVE', 'seed', 'seed', '초기 역할'),
('R02', '학과장', '소속 학과 교원 관련 업무를 확인하는 역할', '보직 snapshot', '소속 학과', 'ACTIVE', 'seed', 'seed', '초기 역할'),
('R03', '단과대학(원) 행정실', '단과대학 또는 대학원 행정 처리 역할', '수동 승인', '소속 단과대학', 'ACTIVE', 'seed', 'seed', '초기 역할'),
('R04', '교수지원과', '기준정보와 평가 관련 행정 관리 역할', '수동 승인', '전체', 'ACTIVE', 'seed', 'seed', '초기 역할'),
('R05', '산학협력단', '연구비·간접비·지식재산 관련 자료 관리 역할', '수동 승인', '소관 자료', 'ACTIVE', 'seed', 'seed', '초기 역할'),
('R06', '입학인재관리과', '입학·취업률 관련 자료 관리 역할', '수동 승인', '소관 자료', 'ACTIVE', 'seed', 'seed', '초기 역할'),
('R07', '실적부서', '담당 실적 자료 관리 역할', '수동 승인', '담당 부서', 'ACTIVE', 'seed', 'seed', '초기 역할'),
('R08', '점수산출 감사자', '산출 과정과 근거를 조회하는 감사 역할', '감사자 지정', '감사 대상', 'ACTIVE', 'seed', 'seed', '초기 역할'),
('R09', '시스템관리자', '사용자·조직·메뉴·권한·코드 관리를 수행하는 관리자 역할', '관리자 지정', '전체', 'ACTIVE', 'seed', 'seed', '초기 역할')
ON CONFLICT (role_code) DO NOTHING;

INSERT INTO user_role_assignment(assignment_id, user_id, role_code, assignment_type, status, valid_from, approved_by, created_by, updated_by, change_reason) VALUES
('10000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000001', 'R09', 'MANUAL', 'ACTIVE', CURRENT_DATE, 'seed', 'seed', 'seed', '초기 관리자 권한'),
('10000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000002', 'R01', 'POSITION', 'ACTIVE', CURRENT_DATE, 'seed', 'seed', 'seed', '예시 교원 권한')
ON CONFLICT (assignment_id) DO NOTHING;

INSERT INTO menu(menu_id, parent_menu_id, menu_code, menu_name, screen_id, url, icon, business_domain, description, sort_order, status, created_by, updated_by, change_reason) VALUES
('20000000-0000-0000-0000-000000000001', NULL, 'SYS', '시스템 관리', NULL, NULL, 'settings', 'COMMON', '시스템 관리 대메뉴', 10, 'ACTIVE', 'seed', 'seed', '초기 메뉴'),
('20000000-0000-0000-0000-000000000010', '20000000-0000-0000-0000-000000000001', 'SYS_USER_ORG', '사용자·조직 관리', NULL, NULL, 'users', 'COMMON', '사용자와 조직 관리', 20, 'ACTIVE', 'seed', 'seed', '초기 메뉴'),
('20000000-0000-0000-0000-000000000011', '20000000-0000-0000-0000-000000000010', 'CMN-FR-001', '사용자 관리', 'SCR-002', '/admin/users', 'user', 'COMMON', '사용자 조회와 역할 변경', 21, 'ACTIVE', 'seed', 'seed', '초기 메뉴'),
('20000000-0000-0000-0000-000000000012', '20000000-0000-0000-0000-000000000010', 'CMN-FR-002', '조직 관리', 'SCR-003', '/admin/organizations', 'org', 'COMMON', '조직 계층과 적용기간 관리', 22, 'ACTIVE', 'seed', 'seed', '초기 메뉴'),
('20000000-0000-0000-0000-000000000020', '20000000-0000-0000-0000-000000000001', 'SYS_ROLE_AUTH', '역할·권한 관리', NULL, NULL, 'shield', 'COMMON', '역할과 권한 관리', 30, 'ACTIVE', 'seed', 'seed', '초기 메뉴'),
('20000000-0000-0000-0000-000000000021', '20000000-0000-0000-0000-000000000020', 'CMN-FR-005', '역할 관리', 'SCR-004', '/admin/roles', 'role', 'COMMON', 'R01~R09 역할 기준', 31, 'ACTIVE', 'seed', 'seed', '초기 메뉴'),
('20000000-0000-0000-0000-000000000022', '20000000-0000-0000-0000-000000000020', 'CMN-FR-006', '사용자 역할 관리', 'SCR-005', '/admin/user-roles', 'assignment', 'COMMON', '사용자 역할 부여와 회수', 32, 'ACTIVE', 'seed', 'seed', '초기 메뉴'),
('20000000-0000-0000-0000-000000000023', '20000000-0000-0000-0000-000000000020', 'CMN-FR-007', '메뉴 권한 관리', 'SCR-006', '/admin/menu-permissions', 'permission', 'COMMON', '메뉴 접근 권한', 33, 'ACTIVE', 'seed', 'seed', '초기 메뉴'),
('20000000-0000-0000-0000-000000000030', '20000000-0000-0000-0000-000000000001', 'SYS_MENU', '메뉴 관리', NULL, NULL, 'menu', 'COMMON', '메뉴 구조와 정보 관리', 40, 'ACTIVE', 'seed', 'seed', '초기 메뉴'),
('20000000-0000-0000-0000-000000000031', '20000000-0000-0000-0000-000000000030', 'CMN-FR-013', '메뉴 구조 관리', 'SCR-007', '/admin/menu-tree', 'tree', 'COMMON', '메뉴 부모와 순서 관리', 41, 'ACTIVE', 'seed', 'seed', '초기 메뉴'),
('20000000-0000-0000-0000-000000000032', '20000000-0000-0000-0000-000000000030', 'CMN-FR-014', '메뉴 정보 관리', 'SCR-008', '/admin/menus', 'info', 'COMMON', '메뉴 실행 화면 정보', 42, 'ACTIVE', 'seed', 'seed', '초기 메뉴'),
('20000000-0000-0000-0000-000000000040', '20000000-0000-0000-0000-000000000001', 'SYS_CODE', '공통코드 관리', NULL, NULL, 'code', 'COMMON', '코드그룹과 상세코드 관리', 50, 'ACTIVE', 'seed', 'seed', '초기 메뉴'),
('20000000-0000-0000-0000-000000000041', '20000000-0000-0000-0000-000000000040', 'CMN-FR-016', '코드그룹 관리', 'SCR-009', '/admin/code-groups', 'group', 'COMMON', '코드그룹 기준', 51, 'ACTIVE', 'seed', 'seed', '초기 메뉴'),
('20000000-0000-0000-0000-000000000042', '20000000-0000-0000-0000-000000000040', 'CMN-FR-017', '상세코드 관리', 'SCR-010', '/admin/code-groups/STATUS/codes', 'detail', 'COMMON', '상세코드 관리', 52, 'ACTIVE', 'seed', 'seed', '초기 메뉴')
ON CONFLICT (menu_id) DO NOTHING;

INSERT INTO menu_permission(permission_id, menu_id, target_type, target_id, can_access, status, created_by, updated_by, change_reason)
SELECT m.menu_id, m.menu_id, 'ROLE', 'R09', true, 'ACTIVE', 'seed', 'seed', '초기 R09 메뉴 권한'
FROM menu m
WHERE m.url IS NOT NULL
ON CONFLICT (menu_id, target_type, target_id) DO NOTHING;

INSERT INTO code_group(group_id, group_name, description, managing_department, status, created_by, updated_by, change_reason) VALUES
('STATUS', '처리상태', '공통 사용여부 및 처리상태 코드', '교수지원과', 'ACTIVE', 'seed', 'seed', '초기 코드그룹'),
('AUTH_TYPE', '인증구분', '내부 계정과 SSO 확장 구분', '시스템관리', 'ACTIVE', 'seed', 'seed', '초기 코드그룹')
ON CONFLICT (group_id) DO NOTHING;

INSERT INTO code_detail(code_id, group_id, code_value, code_name, sort_order, status, valid_from, created_by, updated_by, change_reason) VALUES
('30000000-0000-0000-0000-000000000001', 'STATUS', 'ACTIVE', '사용', 1, 'ACTIVE', CURRENT_DATE, 'seed', 'seed', '초기 상세코드'),
('30000000-0000-0000-0000-000000000002', 'STATUS', 'INACTIVE', '미사용', 2, 'ACTIVE', CURRENT_DATE, 'seed', 'seed', '초기 상세코드'),
('30000000-0000-0000-0000-000000000003', 'AUTH_TYPE', 'INTERNAL', '내부계정', 1, 'ACTIVE', CURRENT_DATE, 'seed', 'seed', '초기 상세코드')
ON CONFLICT (group_id, code_value) DO NOTHING;
