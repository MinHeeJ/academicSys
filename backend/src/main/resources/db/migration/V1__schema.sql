CREATE TABLE IF NOT EXISTS organization (
    organization_code varchar(50) PRIMARY KEY,
    parent_organization_code varchar(50) REFERENCES organization(organization_code),
    organization_name varchar(100) NOT NULL,
    organization_type varchar(30) NOT NULL,
    status varchar(20) NOT NULL CHECK (status IN ('ACTIVE','INACTIVE','DELETED')),
    valid_from date NOT NULL DEFAULT CURRENT_DATE,
    valid_to date,
    created_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by varchar(100),
    updated_by varchar(100),
    change_reason varchar(500)
);
COMMENT ON TABLE organization IS '대학·대학원·단과대학·학과·부서의 계층과 적용기간을 관리하는 조직 기준정보.';
COMMENT ON COLUMN organization.status IS 'ACTIVE:사용|INACTIVE:미사용|DELETED:삭제';

CREATE TABLE IF NOT EXISTS korus_staff_snapshot (
    staff_no varchar(50) PRIMARY KEY,
    name varchar(100) NOT NULL,
    organization_code varchar(50) NOT NULL REFERENCES organization(organization_code),
    position_name varchar(100),
    rank_name varchar(100),
    employment_status varchar(30) NOT NULL,
    retired_at date,
    last_synced_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE korus_staff_snapshot IS 'KORUS 원천 인사·조직 정보를 조회 전용 Mock snapshot으로 제공하는 테이블.';
COMMENT ON COLUMN korus_staff_snapshot.employment_status IS 'ACTIVE:재직|LEAVE:휴직|RETIRED:퇴직';

CREATE TABLE IF NOT EXISTS user_account (
    user_id uuid PRIMARY KEY,
    login_id varchar(100) NOT NULL UNIQUE,
    password_hash varchar(255) NOT NULL,
    staff_no varchar(50) REFERENCES korus_staff_snapshot(staff_no),
    status varchar(20) NOT NULL CHECK (status IN ('ACTIVE','INACTIVE','LOCKED','DELETED')),
    created_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by varchar(100),
    updated_by varchar(100),
    change_reason varchar(500)
);
COMMENT ON TABLE user_account IS '내부 로그인 계정과 시스템 사용여부를 관리하는 로컬 계정 테이블.';
COMMENT ON COLUMN user_account.status IS 'ACTIVE:사용|INACTIVE:미사용|LOCKED:잠김|DELETED:삭제';

CREATE TABLE IF NOT EXISTS organization_user_mapping (
    mapping_id uuid PRIMARY KEY,
    user_id uuid NOT NULL REFERENCES user_account(user_id),
    organization_code varchar(50) NOT NULL REFERENCES organization(organization_code),
    mapping_type varchar(30) NOT NULL,
    status varchar(20) NOT NULL CHECK (status IN ('ACTIVE','INACTIVE','DELETED')),
    valid_from date NOT NULL DEFAULT CURRENT_DATE,
    valid_to date,
    created_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by varchar(100),
    updated_by varchar(100),
    change_reason varchar(500)
);
COMMENT ON TABLE organization_user_mapping IS '사용자와 조직의 소속·보직 관계 및 적용기간을 관리하는 매핑 테이블.';
COMMENT ON COLUMN organization_user_mapping.status IS 'ACTIVE:사용|INACTIVE:미사용|DELETED:삭제';

CREATE TABLE IF NOT EXISTS role (
    role_code varchar(20) PRIMARY KEY,
    role_name varchar(100) NOT NULL,
    purpose varchar(500),
    assignment_basis varchar(500),
    data_scope_default varchar(200),
    status varchar(20) NOT NULL CHECK (status IN ('ACTIVE','INACTIVE','DELETED')),
    created_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by varchar(100),
    updated_by varchar(100),
    change_reason varchar(500)
);
COMMENT ON TABLE role IS 'R01~R09 업무 역할과 역할별 목적, 부여 기준, 데이터 범위 기본값을 관리하는 기준정보.';
COMMENT ON COLUMN role.status IS 'ACTIVE:사용|INACTIVE:미사용|DELETED:삭제';

CREATE TABLE IF NOT EXISTS user_role_assignment (
    assignment_id uuid PRIMARY KEY,
    user_id uuid NOT NULL REFERENCES user_account(user_id),
    role_code varchar(20) NOT NULL REFERENCES role(role_code),
    assignment_type varchar(20) NOT NULL CHECK (assignment_type IN ('POSITION','MANUAL')),
    status varchar(20) NOT NULL CHECK (status IN ('ACTIVE','REVOKED','EXPIRED','DELETED')),
    valid_from date,
    valid_to date,
    approved_by varchar(100),
    created_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by varchar(100),
    updated_by varchar(100),
    change_reason varchar(500)
);
COMMENT ON TABLE user_role_assignment IS '사용자별 역할 부여, 회수, 유효기간, 승인자와 보직 기반 여부를 기록하는 이력 테이블.';
COMMENT ON COLUMN user_role_assignment.status IS 'ACTIVE:활성|REVOKED:회수|EXPIRED:만료|DELETED:삭제';

CREATE TABLE IF NOT EXISTS menu (
    menu_id uuid PRIMARY KEY,
    parent_menu_id uuid REFERENCES menu(menu_id),
    menu_code varchar(100) NOT NULL UNIQUE,
    menu_name varchar(100) NOT NULL,
    screen_id varchar(100),
    url varchar(255),
    icon varchar(100),
    business_domain varchar(100),
    description varchar(500),
    sort_order integer NOT NULL DEFAULT 0,
    status varchar(20) NOT NULL CHECK (status IN ('ACTIVE','INACTIVE','DELETED')),
    created_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by varchar(100),
    updated_by varchar(100),
    change_reason varchar(500)
);
COMMENT ON TABLE menu IS '시스템 관리 메뉴 구조, 화면 연결 정보, 표시 순서와 사용여부를 관리하는 메뉴 기준정보.';
COMMENT ON COLUMN menu.status IS 'ACTIVE:사용|INACTIVE:미사용|DELETED:삭제';

CREATE TABLE IF NOT EXISTS menu_permission (
    permission_id uuid PRIMARY KEY,
    menu_id uuid NOT NULL REFERENCES menu(menu_id),
    target_type varchar(20) NOT NULL CHECK (target_type IN ('ROLE','ORGANIZATION','USER')),
    target_id varchar(100) NOT NULL,
    can_access boolean NOT NULL DEFAULT true,
    status varchar(20) NOT NULL CHECK (status IN ('ACTIVE','INACTIVE','DELETED')),
    created_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by varchar(100),
    updated_by varchar(100),
    change_reason varchar(500),
    UNIQUE(menu_id, target_type, target_id)
);
COMMENT ON TABLE menu_permission IS '역할·조직·사용자 단위 메뉴 접근권한을 관리하고 화면 노출과 서버 권한을 일치시키는 테이블.';
COMMENT ON COLUMN menu_permission.status IS 'ACTIVE:사용|INACTIVE:미사용|DELETED:삭제';
COMMENT ON COLUMN menu_permission.target_id IS 'target_type 값에 따라 role.role_code, organization.organization_code 또는 user_account.user_id 참조 의도 (다형 대상이라 FK 미선언)';

CREATE TABLE IF NOT EXISTS code_group (
    group_id varchar(50) PRIMARY KEY,
    group_name varchar(100) NOT NULL,
    description varchar(500),
    managing_department varchar(100),
    status varchar(20) NOT NULL CHECK (status IN ('ACTIVE','INACTIVE','DELETED')),
    created_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by varchar(100),
    updated_by varchar(100),
    change_reason varchar(500)
);
COMMENT ON TABLE code_group IS '평가영역·처리상태·인증구분 등 상세코드를 묶는 코드그룹 기준정보.';
COMMENT ON COLUMN code_group.status IS 'ACTIVE:사용|INACTIVE:미사용|DELETED:삭제';

CREATE TABLE IF NOT EXISTS code_detail (
    code_id uuid PRIMARY KEY,
    group_id varchar(50) NOT NULL REFERENCES code_group(group_id),
    code_value varchar(50) NOT NULL,
    code_name varchar(100) NOT NULL,
    parent_code_id uuid REFERENCES code_detail(code_id),
    sort_order integer NOT NULL DEFAULT 0,
    attributes text,
    status varchar(20) NOT NULL CHECK (status IN ('ACTIVE','INACTIVE','DELETED')),
    valid_from date,
    valid_to date,
    created_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by varchar(100),
    updated_by varchar(100),
    change_reason varchar(500),
    UNIQUE(group_id, code_value)
);
COMMENT ON TABLE code_detail IS '코드그룹별 코드값, 코드명, 계층, 정렬순서, 유효기간과 추가속성을 관리하는 상세코드 기준정보.';
COMMENT ON COLUMN code_detail.status IS 'ACTIVE:사용|INACTIVE:미사용|DELETED:삭제';
COMMENT ON COLUMN code_detail.attributes IS 'CodeService.create/update 시 관리자가 입력한 JSON 문자열 속성을 저장';

CREATE TABLE IF NOT EXISTS session (
    session_id uuid PRIMARY KEY,
    user_id uuid NOT NULL REFERENCES user_account(user_id),
    status varchar(20) NOT NULL CHECK (status IN ('ACTIVE','EXPIRED','REVOKED')),
    expires_at timestamp with time zone NOT NULL,
    created_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE session IS '내부 계정 인증 세션과 만료·회수 상태를 관리하는 세션 테이블.';
COMMENT ON COLUMN session.status IS 'ACTIVE:활성|EXPIRED:만료|REVOKED:회수';

CREATE TABLE IF NOT EXISTS version_b_o_m (
    component_key varchar(50) PRIMARY KEY,
    stack_area varchar(50) NOT NULL,
    component_name varchar(100) NOT NULL,
    required_version varchar(50) NOT NULL,
    status varchar(20) NOT NULL CHECK (status IN ('ACTIVE','SUPERSEDED')),
    source_document varchar(100) NOT NULL,
    created_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE version_b_o_m IS 'data-model.md의 Version BOM 계약을 PostgreSQL에 보존하여 런타임 진단과 검증에서 기술스택 버전 요구사항을 조회하는 테이블.';
COMMENT ON COLUMN version_b_o_m.status IS 'ACTIVE:현재계약|SUPERSEDED:대체됨';

CREATE INDEX IF NOT EXISTS idx_user_account_login_id ON user_account(login_id);
CREATE INDEX IF NOT EXISTS idx_korus_staff_org ON korus_staff_snapshot(organization_code);
CREATE INDEX IF NOT EXISTS idx_organization_parent ON organization(parent_organization_code);
CREATE INDEX IF NOT EXISTS idx_user_role_user ON user_role_assignment(user_id);
CREATE INDEX IF NOT EXISTS idx_user_role_role ON user_role_assignment(role_code);
CREATE INDEX IF NOT EXISTS idx_menu_parent ON menu(parent_menu_id);
CREATE INDEX IF NOT EXISTS idx_menu_permission_target ON menu_permission(target_type, target_id);
CREATE INDEX IF NOT EXISTS idx_code_detail_group ON code_detail(group_id);
CREATE INDEX IF NOT EXISTS idx_session_user_status ON session(user_id, status);
CREATE INDEX IF NOT EXISTS idx_version_b_o_m_stack_area ON version_b_o_m(stack_area);
