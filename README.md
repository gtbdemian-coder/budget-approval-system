# 프로젝트명: 부서별 예산 및 지출 결재 시스템

부서 단위 예산 요청부터 다단계 승인, 알림까지 처리하는 사내 예산 결재 웹 애플리케이션입니다.

## 프로젝트 소개

기업 내에서 실제로 사용되는 예산 결재 프로세스를 모델링한 백엔드 중심 포트폴리오 프로젝트입니다.
직원이 예산을 요청하면 관리자와 재무팀이 순차적으로 검토·승인하는 워크플로우를 구현했으며, SI 환경에서 널리 쓰이는 Spring Boot + MyBatis 조합으로 설계했습니다.

## 주요 기능

- 로그인(사원번호 기반)
- 예산요청 등록 / 조회 / 관리
- 역할별 다단계 승인 워크플로우 (EMPLOYEE → MANAGER → FINANCE)
- 승인 이력 조회
- 대시보드 (예산 요청 통계)
- 알림 기능

## 기술 스택

| 구분 | 기술 |
|---|---|
| Language | Java |
| Framework | Spring Boot 3.5.x |
| Persistence | MyBatis |
| Security | Spring Security (세션 기반) |
| View | Thymeleaf, Bootstrap 5 |
| DB | H2 (in-memory) |
| Test | Mockito |
| ETC | Lombok |

## ERD

![ERD](docs/images/erd.png)

- `DEPARTMENTS`
- `USERS`
- `BUDGET_REQUESTS`
- `APPROVALS`
- `NOTIFICATIONS`

## 역할 및 권한

| 역할 | 설명 |
|---|---|
| EMPLOYEE | 예산 요청 등록 |
| MANAGER | 1차 승인 |
| FINANCE | 최종 승인 |

## 실행 방법

```bash
git clone https://github.com/gtbdemian/budget-approval-system.git
cd budget-approval-system
./gradlew bootRun
```

실행 후 http://localhost:8080 접속