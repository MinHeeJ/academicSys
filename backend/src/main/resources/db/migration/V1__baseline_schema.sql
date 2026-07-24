CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS korus_user_snapshot (
  personnel_no varchar(30) PRIMARY KEY,
  full_name varchar(100) NOT NULL,
  organization_code varchar(30) NOT NULL,
  rank_name varchar(100),
  employment_status varchar(30) NOT NULL,
  retired_on date,
  last_synced_at timestamptz NOT NULL DEFAULT now()
);
COMMENT ON TABLE korus_user_snapshot IS 'KORUS 원천 인사 스냅샷. 내부 시스템은 조회 전용으로 사용하고 동기화 시점만 기록한다.';
COMMENT ON COLUMN korus_user_snapshot.employment_status IS 'ACTIVE:재직|RETIRED:퇴직|LEAVE:휴직';

CREATE TABLE IF NOT EXISTS user_account (
  user_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  personnel_no varchar(30) NOT NULL REFERENCES korus_user_snapshot(personnel_no),
  system_use_yn boolean NOT NULL DEFAULT true,
  encrypted_contact varchar(500),
  deleted_yn boolean NOT NULL DEFAULT false,
  created_at timestamptz NOT NULL DEFAULT now(),
  created_by varchar(100) NOT NULL DEFAULT 'system',
  updated_at timestamptz NOT NULL DEFAULT now(),
  updated_by varchar(100) NOT NULL DEFAULT 'system'
);
COMMENT ON TABLE user_account IS '내부 사용자 계정. KORUS 원천정보와 분리하여 사용여부와 업무 역할만 관리한다.';
COMMENT ON COLUMN user_account.encrypted_contact IS '개인정보 암호화 정책 적용 대상이며 애플리케이션 보안 어댑터에서 암복호화한다.';

CREATE TABLE IF NOT EXISTS organization (
  org_code varchar(30) PRIMARY KEY,
  parent_org_code varchar(30),
  org_name varchar(200) NOT NULL,
  org_type varchar(30) NOT NULL,
  valid_from date NOT NULL,
  valid_to date,
  use_yn boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now(),
  created_by varchar(100) NOT NULL DEFAULT 'system',
  updated_at timestamptz NOT NULL DEFAULT now(),
  updated_by varchar(100) NOT NULL DEFAULT 'system'
);
COMMENT ON TABLE organization IS '대학·대학원·단과대학·학과·부서 조직 기준정보. 조직개편에 따른 유효기간과 상위조직 이력을 보존한다.';
COMMENT ON COLUMN organization.org_type IS 'UNIVERSITY:대학|GRADUATE_SCHOOL:대학원|COLLEGE:단과대학|DEPARTMENT:학과|OFFICE:부서';
COMMENT ON COLUMN organization.parent_org_code IS 'organization.org_code 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS appointment (
  appointment_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  personnel_no varchar(30) NOT NULL,
  org_code varchar(30) NOT NULL,
  appointment_code varchar(50) NOT NULL,
  valid_from date NOT NULL,
  valid_to date,
  created_at timestamptz NOT NULL DEFAULT now(),
  created_by varchar(100) NOT NULL DEFAULT 'system',
  updated_at timestamptz NOT NULL DEFAULT now(),
  updated_by varchar(100) NOT NULL DEFAULT 'system'
);
COMMENT ON TABLE appointment IS '학과장 등 보직 기준정보. 대상 사용자·소속조직·유효기간 단위로 관리한다.';
COMMENT ON COLUMN appointment.personnel_no IS 'korus_user_snapshot.personnel_no 참조 의도 (FK 미선언)';
COMMENT ON COLUMN appointment.org_code IS 'organization.org_code 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS role (
  role_code varchar(3) PRIMARY KEY,
  role_name varchar(100) NOT NULL,
  purpose text NOT NULL,
  grant_basis text NOT NULL,
  default_data_scope varchar(30) NOT NULL,
  use_yn boolean NOT NULL DEFAULT true
);
COMMENT ON TABLE role IS 'R01~R09 업무 역할 기준정보. 역할별 목적, 부여 기준, 기본 데이터 범위를 관리한다.';
COMMENT ON COLUMN role.role_code IS 'R01:교원|R02:학과장|R03:단과대학행정실|R04:교수지원과|R05:산학협력단|R06:입학인재관리과|R07:실적부서|R08:점수산출감사자|R09:시스템관리자';
COMMENT ON COLUMN role.default_data_scope IS 'SELF:본인|DEPARTMENT:소속학과|COLLEGE:단과대학|DUTY:담당업무|ALL:전체';

CREATE TABLE IF NOT EXISTS common_config_record (
  record_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  record_type varchar(80) NOT NULL,
  natural_key varchar(160) NOT NULL,
  payload_json jsonb NOT NULL,
  status_code varchar(30) NOT NULL DEFAULT 'DRAFT',
  deleted_yn boolean NOT NULL DEFAULT false,
  created_at timestamptz NOT NULL DEFAULT now(),
  created_by varchar(100) NOT NULL DEFAULT 'system',
  updated_at timestamptz NOT NULL DEFAULT now(),
  updated_by varchar(100) NOT NULL DEFAULT 'system',
  UNIQUE(record_type, natural_key)
);
COMMENT ON TABLE common_config_record IS '권한·메뉴·코드·평가기준·기간·상태 설정의 공통 영속 저장소. 각 API는 record_type으로 도메인을 분리하고 변경 이력을 남긴다.';
COMMENT ON COLUMN common_config_record.status_code IS 'DRAFT:작성중|CONFIRMED:확정|DISCARDED:폐기|INACTIVE:사용중지';
COMMENT ON COLUMN common_config_record.payload_json IS '각 관리 화면 저장 시 애플리케이션 CommonRecordService.save에서 갱신';

CREATE TABLE IF NOT EXISTS audit_log (
  audit_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  event_type varchar(40) NOT NULL,
  record_type varchar(80) NOT NULL,
  natural_key varchar(160) NOT NULL,
  payload_json jsonb NOT NULL,
  actor varchar(100) NOT NULL,
  request_id varchar(100) NOT NULL,
  occurred_at timestamptz NOT NULL DEFAULT now()
);
COMMENT ON TABLE audit_log IS '개인정보·평가결과 조회 및 기준정보 변경 감사로그. 요청 식별자와 처리자를 함께 보존한다.';
COMMENT ON COLUMN audit_log.event_type IS 'READ:조회|SAVE:저장|DELETE:삭제|LOGIN:로그인|DENIED:권한차단';
COMMENT ON COLUMN audit_log.actor IS 'user_account.user_id 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS menu (
  menu_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  parent_id uuid,
  menu_name varchar(100) NOT NULL,
  screen_id varchar(80),
  route_path varchar(200),
  menu_level varchar(20) NOT NULL,
  display_order integer NOT NULL DEFAULT 0,
  use_yn boolean NOT NULL DEFAULT true
);
COMMENT ON TABLE menu IS '대·중·소 메뉴 구조와 화면 연결 기준정보. 화면 미노출과 서버 접근통제의 기준으로 사용한다.';
COMMENT ON COLUMN menu.menu_level IS 'TOP:대메뉴|MIDDLE:중메뉴|SCREEN:화면';
COMMENT ON COLUMN menu.parent_id IS 'menu.menu_id 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS evaluation_rule_version (
  version_code varchar(50) PRIMARY KEY,
  version_name varchar(200) NOT NULL,
  valid_from date NOT NULL,
  valid_to date,
  status_code varchar(30) NOT NULL DEFAULT 'DRAFT'
);
COMMENT ON TABLE evaluation_rule_version IS '평가 규정 버전. 적용기간과 작성중·확정·폐기 상태를 기준으로 평가기준 변경을 관리한다.';
COMMENT ON COLUMN evaluation_rule_version.status_code IS 'DRAFT:작성중|CONFIRMED:확정|DISCARDED:폐기';

CREATE TABLE IF NOT EXISTS status_transition_rule (
  transition_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  business_type varchar(50) NOT NULL,
  from_status varchar(40) NOT NULL,
  to_status varchar(40) NOT NULL,
  executor_role varchar(3) NOT NULL,
  require_opinion_yn boolean NOT NULL DEFAULT false,
  require_attachment_yn boolean NOT NULL DEFAULT false,
  cancellable_yn boolean NOT NULL DEFAULT false,
  status_code varchar(30) NOT NULL DEFAULT 'DRAFT'
);
COMMENT ON TABLE status_transition_rule IS '업무유형별 상태 전이 규칙. 이동 가능 상태, 실행 역할, 필수의견·첨부 여부와 취소 가능 여부를 정의한다.';
COMMENT ON COLUMN status_transition_rule.status_code IS 'DRAFT:작성중|CONFIRMED:확정|DISCARDED:폐기';
COMMENT ON COLUMN status_transition_rule.executor_role IS 'role.role_code 참조 의도 (FK 미선언)';



CREATE TABLE IF NOT EXISTS user_role_assignment (
  assignment_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL,
  role_code varchar(3) NOT NULL,
  assignment_type varchar(30) NOT NULL,
  valid_from date NOT NULL,
  valid_to date,
  approved_by varchar(100),
  revoked_yn boolean NOT NULL DEFAULT false,
  created_at timestamptz NOT NULL DEFAULT now(),
  created_by varchar(100) NOT NULL DEFAULT 'system',
  updated_at timestamptz NOT NULL DEFAULT now(),
  updated_by varchar(100) NOT NULL DEFAULT 'system'
);
COMMENT ON TABLE user_role_assignment IS '사용자 역할 부여·변경·회수 이력. 보직 기반 역할과 수동 역할, 유효기간, 승인자를 기록한다.';
COMMENT ON COLUMN user_role_assignment.assignment_type IS 'APPOINTMENT:보직기반|MANUAL:수동부여';
COMMENT ON COLUMN user_role_assignment.user_id IS 'user_account.user_id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN user_role_assignment.approved_by IS 'user_account.user_id 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS menu_permission (
  permission_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  target_type varchar(30) NOT NULL,
  target_id varchar(100) NOT NULL,
  menu_id uuid NOT NULL,
  access_yn boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now(),
  created_by varchar(100) NOT NULL DEFAULT 'system',
  updated_at timestamptz NOT NULL DEFAULT now(),
  updated_by varchar(100) NOT NULL DEFAULT 'system',
  UNIQUE(target_type, target_id, menu_id)
);
COMMENT ON TABLE menu_permission IS '역할·조직·사용자 단위 메뉴 접근 권한. 화면 미노출과 서버 접근통제의 동일 기준으로 사용한다.';
COMMENT ON COLUMN menu_permission.target_type IS 'ROLE:역할|ORG:조직|USER:사용자';
COMMENT ON COLUMN menu_permission.target_id IS 'role.role_code 또는 organization.org_code 또는 user_account.user_id 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS function_permission (
  function_permission_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  role_code varchar(3) NOT NULL,
  screen_id varchar(80) NOT NULL,
  action_type varchar(30) NOT NULL,
  allowed_yn boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now(),
  created_by varchar(100) NOT NULL DEFAULT 'system',
  updated_at timestamptz NOT NULL DEFAULT now(),
  updated_by varchar(100) NOT NULL DEFAULT 'system',
  UNIQUE(role_code, screen_id, action_type)
);
COMMENT ON TABLE function_permission IS '화면별 조회·등록·수정·삭제·확인·인증·승인·출력·엑셀·일괄처리 권한. 서버 API 접근통제에서 검증한다.';
COMMENT ON COLUMN function_permission.action_type IS 'READ:조회|CREATE:등록|UPDATE:수정|DELETE:삭제|CONFIRM:확인|CERTIFY:인증|APPROVE:승인|CANCEL_APPROVAL:승인취소|PRINT:출력|EXCEL:엑셀|BATCH:일괄처리';
COMMENT ON COLUMN function_permission.role_code IS 'role.role_code 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS data_scope_rule (
  scope_rule_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  role_code varchar(3) NOT NULL,
  scope_type varchar(30) NOT NULL,
  org_code varchar(30),
  duty_area varchar(50),
  created_at timestamptz NOT NULL DEFAULT now(),
  created_by varchar(100) NOT NULL DEFAULT 'system',
  updated_at timestamptz NOT NULL DEFAULT now(),
  updated_by varchar(100) NOT NULL DEFAULT 'system'
);
COMMENT ON TABLE data_scope_rule IS '역할별 조회·처리 가능 데이터 범위. 조직코드와 업무영역 조건으로 서버 조회조건에 적용한다.';
COMMENT ON COLUMN data_scope_rule.scope_type IS 'SELF:본인|DEPARTMENT:소속학과|COLLEGE:단과대학|DUTY:담당업무|ALL:전체';
COMMENT ON COLUMN data_scope_rule.role_code IS 'role.role_code 참조 의도 (FK 미선언)';
COMMENT ON COLUMN data_scope_rule.org_code IS 'organization.org_code 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS period_permission_rule (
  period_permission_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  function_permission_id uuid,
  period_type varchar(40) NOT NULL,
  starts_at timestamptz NOT NULL,
  ends_at timestamptz NOT NULL,
  active_yn boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now(),
  created_by varchar(100) NOT NULL DEFAULT 'system',
  updated_at timestamptz NOT NULL DEFAULT now(),
  updated_by varchar(100) NOT NULL DEFAULT 'system'
);
COMMENT ON TABLE period_permission_rule IS '입력·수정·이의신청·학과장 확인·결과조회 기간과 기능권한 연결. 기간 외 쓰기 차단의 기준이다.';
COMMENT ON COLUMN period_permission_rule.period_type IS 'INPUT:입력기간|EDIT:수정허용기간|APPEAL:이의신청기간|RESULT:결과조회기간|CHAIR_CONFIRM:학과장확인기간';
COMMENT ON COLUMN period_permission_rule.function_permission_id IS 'function_permission.function_permission_id 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS code_group (
  group_id varchar(50) PRIMARY KEY,
  group_name varchar(100) NOT NULL,
  description text,
  managing_department varchar(100),
  use_yn boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now(),
  created_by varchar(100) NOT NULL DEFAULT 'system',
  updated_at timestamptz NOT NULL DEFAULT now(),
  updated_by varchar(100) NOT NULL DEFAULT 'system'
);
COMMENT ON TABLE code_group IS '평가영역·처리상태·인증구분 등 공통 코드 묶음. 삭제 대신 사용중지를 적용한다.';

CREATE TABLE IF NOT EXISTS code_detail (
  code_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  group_id varchar(50) NOT NULL,
  code_value varchar(50) NOT NULL,
  code_name varchar(100) NOT NULL,
  parent_code_id uuid,
  sort_order integer NOT NULL DEFAULT 0,
  extra_attributes jsonb NOT NULL DEFAULT '{}'::jsonb,
  use_yn boolean NOT NULL DEFAULT true,
  valid_from date NOT NULL DEFAULT current_date,
  valid_to date,
  created_at timestamptz NOT NULL DEFAULT now(),
  created_by varchar(100) NOT NULL DEFAULT 'system',
  updated_at timestamptz NOT NULL DEFAULT now(),
  updated_by varchar(100) NOT NULL DEFAULT 'system',
  UNIQUE(group_id, code_value)
);
COMMENT ON TABLE code_detail IS '코드그룹별 상세코드. 화면 선택값과 연계 코드 매핑에 사용한다.';
COMMENT ON COLUMN code_detail.group_id IS 'code_group.group_id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN code_detail.parent_code_id IS 'code_detail.code_id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN code_detail.extra_attributes IS 'CodeService.save 시 코드별 추가속성 저장';

CREATE TABLE IF NOT EXISTS system_setting (
  setting_key varchar(100) PRIMARY KEY,
  setting_value text NOT NULL,
  value_type varchar(30) NOT NULL,
  description text,
  updated_at timestamptz NOT NULL DEFAULT now(),
  updated_by varchar(100) NOT NULL DEFAULT 'system'
);
COMMENT ON TABLE system_setting IS '세션 유휴시간, 페이지당 조회건수, 기본 검색기간, 대량조회 기준, 장시간작업 안내 기준 설정.';
COMMENT ON COLUMN system_setting.value_type IS 'STRING:문자|NUMBER:숫자|BOOLEAN:불리언|JSON:JSON';
COMMENT ON COLUMN system_setting.updated_by IS 'user_account.user_id 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS base_year_setting (
  evaluation_year integer PRIMARY KEY,
  default_search_year integer NOT NULL,
  copy_enabled_yn boolean NOT NULL DEFAULT false,
  initialized_yn boolean NOT NULL DEFAULT false,
  updated_at timestamptz NOT NULL DEFAULT now(),
  updated_by varchar(100) NOT NULL DEFAULT 'system'
);
COMMENT ON TABLE base_year_setting IS '현재 평가연도와 기본 조회연도 기준정보. 연도별 기준정보 복사·초기화 여부를 관리한다.';
COMMENT ON COLUMN base_year_setting.updated_by IS 'user_account.user_id 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS evaluation_area (
  area_code varchar(30) PRIMARY KEY,
  area_name varchar(100) NOT NULL,
  sort_order integer NOT NULL DEFAULT 0,
  use_yn boolean NOT NULL DEFAULT true,
  period_apply_type varchar(30) NOT NULL DEFAULT 'YEAR'
);
COMMENT ON TABLE evaluation_area IS '교육·연구/창작·봉사 업적영역. 코드, 명칭, 정렬순서, 사용여부와 기간 적용방식을 관리한다.';
COMMENT ON COLUMN evaluation_area.period_apply_type IS 'YEAR:연도|PERIOD:기간|ORG_PERIOD:소속별기간';

CREATE TABLE IF NOT EXISTS evaluation_item (
  item_code varchar(30) PRIMARY KEY,
  area_code varchar(30) NOT NULL,
  parent_item_code varchar(30),
  item_name varchar(100) NOT NULL,
  score_method varchar(30) NOT NULL,
  use_yn boolean NOT NULL DEFAULT true
);
COMMENT ON TABLE evaluation_item IS '평가영역별 평가항목·지표. 상위항목, 배점 적용방식, 사용여부를 관리한다.';
COMMENT ON COLUMN evaluation_item.score_method IS 'FIXED:정액배점|ALLOCATION:배분율적용|CAP:상한적용|RANGE:구간별배점';
COMMENT ON COLUMN evaluation_item.area_code IS 'evaluation_area.area_code 참조 의도 (FK 미선언)';
COMMENT ON COLUMN evaluation_item.parent_item_code IS 'evaluation_item.item_code 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS evaluation_element (
  element_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  evaluation_year integer NOT NULL,
  item_code varchar(30) NOT NULL,
  element_code varchar(30) NOT NULL,
  element_name varchar(100) NOT NULL,
  sort_order integer NOT NULL DEFAULT 0,
  use_yn boolean NOT NULL DEFAULT true,
  UNIQUE(evaluation_year, item_code, element_code)
);
COMMENT ON TABLE evaluation_element IS '연도별 평가요소. 평가항목 아래 요소코드, 명칭, 정렬순서, 사용여부를 관리한다.';
COMMENT ON COLUMN evaluation_element.item_code IS 'evaluation_item.item_code 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS managed_item (
  managed_item_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  element_id uuid NOT NULL,
  item_name varchar(100) NOT NULL,
  teacher_editable_yn boolean NOT NULL DEFAULT false,
  required_yn boolean NOT NULL DEFAULT false,
  data_type varchar(30) NOT NULL,
  sort_order integer NOT NULL DEFAULT 0,
  use_yn boolean NOT NULL DEFAULT true
);
COMMENT ON TABLE managed_item IS '평가요소별 세부 관리항목. 교원 입력가능 여부, 필수여부, 데이터형식, 정렬순서와 사용여부를 관리한다.';
COMMENT ON COLUMN managed_item.data_type IS 'TEXT:문자|NUMBER:숫자|DATE:일자|BOOLEAN:불리언|FILE:파일';
COMMENT ON COLUMN managed_item.element_id IS 'evaluation_element.element_id 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS score_rule (
  score_rule_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  managed_item_id uuid NOT NULL,
  org_code varchar(30),
  evaluation_year integer NOT NULL,
  base_score numeric(10,2) NOT NULL,
  max_score numeric(10,2),
  valid_from date NOT NULL,
  valid_to date
);
COMMENT ON TABLE score_rule IS '관리항목·소속대학·연도별 평가점수와 최대점수. 적용기간 기준으로 관리한다.';
COMMENT ON COLUMN score_rule.managed_item_id IS 'managed_item.managed_item_id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN score_rule.org_code IS 'organization.org_code 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS allocation_rate_rule (
  allocation_rate_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  managed_item_id uuid NOT NULL,
  researcher_count integer NOT NULL,
  participation_type varchar(30) NOT NULL,
  allocation_rate numeric(7,4) NOT NULL,
  evaluation_year integer NOT NULL
);
COMMENT ON TABLE allocation_rate_rule IS '연구자수와 참여구분별 배분율 기준정보. 평가점수 산출에서 참조한다.';
COMMENT ON COLUMN allocation_rate_rule.participation_type IS 'LEAD:주저자|CO:공동|CORRESPONDING:교신|SOLE:단독';
COMMENT ON COLUMN allocation_rate_rule.managed_item_id IS 'managed_item.managed_item_id 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS formula_rule (
  formula_id varchar(50) PRIMARY KEY,
  formula_version integer NOT NULL,
  formula_type varchar(30) NOT NULL,
  variables_json jsonb NOT NULL,
  rounding_rule varchar(30) NOT NULL,
  min_score numeric(10,2),
  max_score numeric(10,2),
  evaluation_year integer NOT NULL,
  status_code varchar(30) NOT NULL DEFAULT 'DRAFT'
);
COMMENT ON TABLE formula_rule IS '원점수·배분점수·환산점수 계산식 버전. 변수, 반올림, 상하한을 관리한다.';
COMMENT ON COLUMN formula_rule.formula_type IS 'RAW:원점수|ALLOCATED:배분점수|CONVERTED:환산점수';
COMMENT ON COLUMN formula_rule.rounding_rule IS 'NONE:없음|ROUND:반올림|FLOOR:버림|CEIL:올림';
COMMENT ON COLUMN formula_rule.status_code IS 'DRAFT:작성중|CONFIRMED:확정|DISCARDED:폐기';
COMMENT ON COLUMN formula_rule.variables_json IS 'FormulaService.save 시 산식 변수 정의를 갱신';

CREATE TABLE IF NOT EXISTS business_period (
  period_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  evaluation_year integer NOT NULL,
  org_code varchar(30),
  area_code varchar(30),
  period_type varchar(40) NOT NULL,
  starts_at timestamptz NOT NULL,
  ends_at timestamptz NOT NULL,
  reference_date date,
  manager_user_id uuid
);
COMMENT ON TABLE business_period IS '평가일자, 입력·수정·이의·결과조회·학과장확인 기간. 평가연도·소속·영역·유형별로 관리한다.';
COMMENT ON COLUMN business_period.period_type IS 'PERFORMANCE:평가대상실적|INPUT:입력기간|EDIT:수정기간|APPEAL:이의신청기간|RESULT:결과조회기간|CHAIR_CONFIRM:학과장확인기간';
COMMENT ON COLUMN business_period.org_code IS 'organization.org_code 참조 의도 (FK 미선언)';
COMMENT ON COLUMN business_period.area_code IS 'evaluation_area.area_code 참조 의도 (FK 미선언)';
COMMENT ON COLUMN business_period.manager_user_id IS 'user_account.user_id 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS exception_period (
  exception_period_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  target_user_id uuid NOT NULL,
  area_code varchar(30) NOT NULL,
  action_type varchar(30) NOT NULL,
  starts_at timestamptz NOT NULL,
  ends_at timestamptz NOT NULL,
  approved_by uuid NOT NULL,
  approval_reason text NOT NULL
);
COMMENT ON TABLE exception_period IS '특정 교원·영역·기능별 예외 수정기간. 승인자, 사유, 유효기간을 기록한다.';
COMMENT ON COLUMN exception_period.action_type IS 'CREATE:등록|UPDATE:수정|DELETE:삭제|SUBMIT:제출';
COMMENT ON COLUMN exception_period.target_user_id IS 'user_account.user_id 참조 의도 (FK 미선언)';
COMMENT ON COLUMN exception_period.approved_by IS 'user_account.user_id 참조 의도 (FK 미선언)';

CREATE TABLE IF NOT EXISTS status_definition (
  status_definition_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  business_type varchar(50) NOT NULL,
  status_code varchar(40) NOT NULL,
  display_name varchar(100) NOT NULL,
  version_code varchar(50) NOT NULL,
  lifecycle_status varchar(30) NOT NULL DEFAULT 'DRAFT'
);
COMMENT ON TABLE status_definition IS '업무유형별 기술 상태코드와 사용자 표시명. 상태정의 버전을 관리한다.';
COMMENT ON COLUMN status_definition.lifecycle_status IS 'DRAFT:작성중|CONFIRMED:확정|DISCARDED:폐기';

CREATE INDEX IF NOT EXISTS idx_common_config_type_updated ON common_config_record(record_type, updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_common_config_payload_gin ON common_config_record USING gin(payload_json);
CREATE INDEX IF NOT EXISTS idx_audit_request_id ON audit_log(request_id);
CREATE INDEX IF NOT EXISTS idx_organization_parent ON organization(parent_org_code);
CREATE INDEX IF NOT EXISTS idx_appointment_personnel ON appointment(personnel_no);

CREATE INDEX IF NOT EXISTS idx_user_role_user ON user_role_assignment(user_id);
CREATE INDEX IF NOT EXISTS idx_menu_permission_target ON menu_permission(target_type, target_id);
CREATE INDEX IF NOT EXISTS idx_function_permission_role ON function_permission(role_code, screen_id);
CREATE INDEX IF NOT EXISTS idx_code_detail_group ON code_detail(group_id, sort_order);
CREATE INDEX IF NOT EXISTS idx_business_period_lookup ON business_period(evaluation_year, period_type, org_code, area_code);
