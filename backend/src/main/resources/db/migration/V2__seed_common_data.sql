INSERT INTO korus_user_snapshot (personnel_no, full_name, organization_code, rank_name, employment_status)
VALUES ('KORUS-1001', '김교수', 'KNUE-CSE', '교수', 'ACTIVE')
ON CONFLICT (personnel_no) DO NOTHING;
INSERT INTO organization (org_code, parent_org_code, org_name, org_type, valid_from)
VALUES ('KNUE', NULL, '한국교원대학교', 'UNIVERSITY', '2026-01-01'), ('KNUE-CSE', 'KNUE', '컴퓨터교육과', 'DEPARTMENT', '2026-01-01')
ON CONFLICT (org_code) DO NOTHING;
INSERT INTO appointment (personnel_no, org_code, appointment_code, valid_from)
SELECT 'KORUS-1001', 'KNUE-CSE', 'CHAIR', '2026-01-01'
WHERE NOT EXISTS (
  SELECT 1 FROM appointment WHERE personnel_no = 'KORUS-1001' AND org_code = 'KNUE-CSE' AND appointment_code = 'CHAIR'
);
INSERT INTO role (role_code, role_name, purpose, grant_basis, default_data_scope) VALUES
('R01', '교원', '본인 업적 입력·수정과 결과 조회', '교원 재직자', 'SELF'),
('R02', '학과장', '소속 학과 교원 실적 확인', '보직정보', 'DEPARTMENT'),
('R03', '단과대학 행정실', '기간·수정권한·평가결과 처리', '부서 담당자', 'COLLEGE'),
('R04', '교수지원과', '기준정보와 업적 인증 관리', '부서 담당자', 'DUTY'),
('R05', '산학협력단', '연구비·지식재산 자료 확인', '부서 담당자', 'DUTY'),
('R06', '입학인재관리과', '취업률 점수 자료 관리', '부서 담당자', 'DUTY'),
('R07', '실적부서', '담당 실적 Excel 일괄 업로드', '부서 담당자', 'DUTY'),
('R08', '점수산출 감사자', '산출과정과 근거 조회', '감사 권한', 'ALL'),
('R09', '시스템관리자', '사용자·조직·권한·로그 관리', '시스템 운영자', 'ALL')
ON CONFLICT (role_code) DO NOTHING;
INSERT INTO common_config_record (record_type, natural_key, payload_json, status_code) VALUES
('users', 'KORUS-1001', '{"naturalKey":"KORUS-1001","name":"김교수","organization":"컴퓨터교육과","role":"R01","systemUseYn":true}', 'CONFIRMED'),
('roles', 'R09', '{"naturalKey":"R09","roleName":"시스템관리자","defaultDataScope":"ALL"}', 'CONFIRMED'),
('code-groups', 'ACHIEVEMENT_STATUS', '{"naturalKey":"ACHIEVEMENT_STATUS","groupName":"인증상태","department":"교수지원과"}', 'CONFIRMED'),
('evaluation-areas', 'EDU', '{"naturalKey":"EDU","areaName":"교육","sortOrder":1,"useYn":true}', 'CONFIRMED'),
('workflow-status-codes', 'DRAFT', '{"naturalKey":"DRAFT","displayName":"작성중","businessType":"ACHIEVEMENT"}', 'CONFIRMED')
ON CONFLICT (record_type, natural_key) DO NOTHING;
