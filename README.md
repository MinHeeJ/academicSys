# 한국교원대학교 교수업적평가시스템 공통기능 1차

이 저장소는 Spec Kit 1차 목표 메뉴 범위의 Spring Boot + React + PostgreSQL 애플리케이션입니다.

## 구성

- `backend/`: Java 17, Spring Boot 3.3.x, Maven, MyBatis, Flyway
- `frontend/`: React 18, TypeScript, Vite 5, Tailwind CSS 3
- `infra/docker-compose.yml`: backend, frontend, database 실행 구성

## 실행

```bash
docker compose -f infra/docker-compose.yml up -d --build
```

- Frontend: http://localhost:3000/login
- Backend health: http://localhost:8080/api/health
- Seed 관리자: `admin` / `admin`

## 범위

사용자 관리, 조직 관리, 역할 관리, 사용자 역할 관리, 메뉴 권한 관리, 메뉴 구조 관리, 메뉴 정보 관리, 코드그룹 관리, 상세코드 관리만 포함합니다. 실제 SSO/KORUS 외부 연계, 파일/Excel/개인정보/감사로그/배치/평가업무 데이터는 제외됩니다.

## 실행·영속성 진단

`docs/handoff-diagnostics.md`에 실행·영속성 계약의 `clarification_required` 상태를 기록합니다. 이 상태는 build-ready handoff가 아님을 의미하지만, 산출물은 지정 스택으로 구현되어 로컬 검증할 수 있도록 구성되어 있습니다.
