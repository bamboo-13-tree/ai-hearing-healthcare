# PROGRESS.md — 개발 진행 기록

기준일: 2026-12-14

이 문서는 실제 구현 및 검증 결과만 완료로 기록한다. 계획된 작업, 미실행 검증, 차단된 테스트를 구분한다.

## 1. 전체 진행 현황

| 단계 | 작업 | 상태 |
| --- | --- | --- |
| 1 | 초기 개발환경 및 프로젝트 구조 구축 | 완료 |
| 2 | Oracle DB 구축 및 Spring Boot 연결 | 완료 (검증 BLOCKED 3건 별도 기록) |
| 문서 | README.md, AGENTS.md, PROGRESS.md 작성 및 Git 반영 | 문서 작성 및 최초 Staging 완료 / 내용 수정·재검증 필요 / 커밋·Push 확인 전 |
| 3 | Entity 및 Repository 구현 | 예정 |
| 후속 | Service, Controller, DTO 및 CRUD 검증 | 예정 |
| 후속 | 로그인 및 권한 관리 | 예정 |
| 후속 | AI Agent | 예정 |
| 후속 | 지도학습 4개 기능 | 예정 |
| 후속 | 비지도학습 3개 기능 | 예정 |
| 후속 | 통합 검증 | 예정 |

3단계 이후 세부 작업은 최종 제출 개발계획서 및 사용자 승인 기준에 따른다. 초기 스켈레톤 생성은 기능 구현 완료에 포함하지 않는다.

## 2. 2026-12-11 — 초기 개발환경 구축

- 단일 프로젝트 및 Java MVC 스켈레톤, React/Vite, Python/FastAPI 초기 구조 구성.
- `.gitignore` 작성 및 Git 초기화.
- GitHub Private 저장소 연결 및 최초 커밋 구성. 초기 커밋은 94개 추적 파일, 2,271줄이다.
- 최초 커밋 메시지는 2026-12-14 사용자 승인에 따라 정리되었으며, 아래 Git 기록에는 최종 SHA를 사용한다.

## 3. 2026-12-14 — Oracle DB 구축 및 Spring Boot 연결

### 변경 파일

| 파일 | 내용 |
| --- | --- |
| `database/schema.sql` | 최종 DDL, 310줄, CREATE TABLE 16개, 명시적 제약조건 104개 |
| `database/data.sql` | 초기 데이터 정책 기록, 승인된 초기 데이터 없음, 실행 SQL 없음 |
| `docs/ERD.md` | 확정 DB 구조 및 관계 문서 |
| `src/main/resources/application.properties` | Spring Boot와 Oracle 접속 설정 |

`schema.sql` 복구 후 확인된 SHA-256:

```text
55FD4081EDA2EE7541FBBF185372E3FDBC70C0A4E8448E12B325551C1FF38F3A
```

### 실제 검증 결과

| 검증 대상 | 결과 |
| --- | --- |
| Oracle 테이블 | 16/16 일치 |
| 컬럼 | 152/152 일치 |
| PK | 16/16 일치 |
| FK | 23/23 일치 |
| UNIQUE | 7/7 일치 |
| CHECK | 58/58 일치 |
| IDENTITY | 16/16 일치 |
| View | 0/0 일치 |
| 명세 비교 합계 (컬럼·제약조건·IDENTITY) | 272/272 일치 |
| 개발용·테스트용 DB 구조 비교 | 337/337 PASS |
| 실제 제약조건 테스트 | 391건: PASS 388 / FAIL 0 / BLOCKED 3 |
| 테스트 데이터 복구 | 16/16 PASS |
| 개발용 DB 데이터 보호 | PASS, 전체 데이터 0건 |
| 개발용 IDENTITY LAST_NUMBER 확인 | 16개 모두 1, 테스트로 인한 번호 소비 없음 |
| 테스트 전용 스키마 삭제 | PASS |
| SQL Developer 테스트용 접속 정보 삭제 | PASS |
| Spring Boot–Oracle 연결 | PASS |
| HTTP 응답 확인 | 200 |
| 서버 종료 및 테스트 환경변수 제거 | PASS |
| GitHub ERD 실제 렌더링 | PASS (2026-12-14, GitHub Preview 화면 확인) |

### BLOCKED 및 후속 검증

`MEASUREMENT_METHOD`, `RESULT_STATUS`, `VERIFIED_FAULT_STATUS` 관련 단일 CHECK 테스트 3건은 중복 적용된 복합 CHECK가 먼저 동작하여 단일 CHECK의 독립적인 거부 동작을 확인하지 못했다. 잘못된 데이터 자체는 거부되었다. 따라서 391건 전체를 PASS로 기록하지 않는다.

| 후속 검증 | 상태 |
| --- | --- |
| PK 범위 직접 위반 검증 16건 | NOT TESTED |
| Java 입력값 검증 | NOT TESTED |
| JPA Entity 매핑 | NOT TESTED |
| Repository 기능 검증 | NOT TESTED |
| Service 회원 소유권 검증 | NOT TESTED |
| 실제 CRUD 통합 검증 | NOT TESTED |
| Gradle 전체 테스트 | NOT TESTED |

## 4. Git 기록

저장소: `bamboo-13-tree/ai-hearing-healthcare` (Private)

| 번호 | 커밋 메시지 | SHA | 상태 |
| --- | --- | --- | --- |
| COMMIT-001 | chore: 보청기 헬스케어 프로젝트 초기 개발환경 구축 | `42a93e6ecc1cb9bd900d4c719a70f11f5afe8891` | Push 확인 |
| COMMIT-002 | feat: Oracle 데이터베이스 구축 및 Spring Boot 연동 | `425e5ac3089f9e915e246911b0bb2bc0a313f3a8` | Push 확인 |

2026-12-14 COMMIT-002 반영 직후 확인: `main`과 `origin/main`이 동일 SHA를 가리켰으며 커밋 2개, 추적 파일 97개, working tree clean, 미반영 커밋 0개였다. 이는 문서 추가 이전 상태이다.

이번 문서 커밋(COMMIT-003)의 예정 메시지는 `docs: 프로젝트 개발 지침 및 진행 기록 작성`이다. SHA 및 Push 결과는 실제 반영 후 확인한다. 문서 자체가 포함되는 커밋의 SHA를 문서에 미리 기록하지 않는다.

문서 최초 Staging 검증에서 신규 파일 3개, 251줄 및 공백 검사 정상 결과를 확인하였다. 이후 AGENTS.md의 이메일 인증 범위 및 쿼리 규칙 불일치가 발견되어 커밋을 보류하였다. 사용자가 오류 관리창에 해당 오류를 기록했다고 확인하였다. 수정본의 실제 로컬 적용, 재스테이징 및 검증은 아직 완료 처리하지 않는다.

## 5. 다음 작업

1. AGENTS.md 및 PROGRESS.md 수정본을 적용하고 README.md는 유지한다.
2. 수정된 문서를 재스테이징하고 내용·민감정보·변경 파일을 재검증한 뒤 문서 전용 커밋·Push, 로컬과 원격 상태 및 GitHub 문서 표시를 확인한다.
3. 관리 문서 불일치 오류의 해결 결과를 검증한 후 오류 관리창에 갱신한다.
4. 최종 DB 명세와 현재 Java 스켈레톤을 비교한 후 Entity 및 Repository 구현 범위 확정.
5. 사용자 승인에 따라 Entity 매핑 및 Repository 구현을 진행하고 빌드·실제 Oracle 연동을 검증.
6. 이후 CRUD 기능 구현과 검증을 진행.

현재 문서 정리는 기존 코드, SQL, 환경 설정 또는 DB를 변경하는 작업이 아니다.