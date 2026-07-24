# KNUE 교수업적평가시스템 공통기능 1차

Java 17 Spring Boot 3.3.x + MyBatis + PostgreSQL 16 backend, React 18 + TypeScript + Vite 5 frontend, Docker Compose runtime으로 구성된 공통관리 기준정보 애플리케이션입니다.

## 실행

```bash
docker compose -f infra/docker-compose.yml up -d --wait
# 브라우저/프론트엔드 origin 기준 API 호출은 상대경로를 사용합니다.
# 예: /api/health
```

Frontend: compose 실행 후 FRONTEND_HOST_PORT(기본 19082)에서 확인
Backend health path: /api/health

## 주요 범위

- 사용자·조직·보직·역할·권한 기반
- 메뉴·공통코드·환경설정 기준정보
- 평가규칙·배점·배분율·평가기간·상태전이 설정
- KORUS mock snapshot endpoint
- ApiResponse/ApiError/requestId envelope
- Flyway schema/seed와 MyBatis dynamic predicate query
