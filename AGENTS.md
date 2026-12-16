# AGENTS.md — 보청기 헬스케어 프로젝트 개발 지침

이 문서는 프로젝트에서 작업하는 개발자 및 AI 코딩 에이전트의 공통 작업 기준이다. 사용자 승인 및 최종 제출 개발계획서와 DB 명세를 우선하며, 불일치가 발견되면 임의로 해결하지 말고 보고한다.

## 1. 작업 원칙

- 작업 전 현재 파일, Git 상태, 관련 확정 명세 및 `PROGRESS.md`를 확인한다.
- 사용자에게 승인받은 작업 범위 내에서만 수정한다. 무관한 파일, 업무 로직, DB 구조, 버전 및 설정을 변경하지 않는다.
- 학습한 기술을 중심으로 구현한다. 신규 기술·의존성 도입은 사전 승인을 받는다. 신규 어노테이션 사용은 허용된 범위 내에서 이유를 기록하고 개발 종료 후 별도 학습 자료로 정리한다.
- 실제로 실행하거나 확인하지 않은 결과를 성공 또는 완료로 보고하지 않는다. PASS, FAIL, NOT TESTED, BLOCKED, N/A를 구분한다.
- 승인 없이 소스 삭제, 파일 덮어쓰기, 데이터 변경, 환경 설정 변경 및 Git 이력 변경을 수행하지 않는다. 승인된 수정 범위 내에서도 필요한 부분만 변경한다.
- 오류 발생 시 현상, 확정 원인과 추정 원인, 해결 방법, 실제 검증 결과를 구분해 보고한다.

## 2. 개발 환경 및 구조

- 단일 프로젝트 및 단일 Git 저장소를 유지한다. 백엔드와 프론트엔드를 별도 프로젝트 저장소로 분리하지 않는다.
- Java 패키지: `kim.boot.hearinghealthcare`.
- Java 21, Spring Boot 4.1.2, Oracle 26ai, React/Vite, FastAPI, Ollama, scikit-learn을 확정 환경 기준으로 사용한다. 버전을 임의로 변경하지 않는다.
- Controller → Service → Repository의 단방향 MVC 구조를 유지한다. Entity, DTO, common은 역할에 따라 구분하며 순환 의존을 만들지 않는다.
- Controller에서 Repository를 직접 호출하지 않는다. 비즈니스 로직, 소유권 확인 및 트랜잭션 처리는 Service에서 수행한다.
- Spring Data JPA의 JpaRepository 기본 제공 메서드와 Query Method를 사용한다.
- JPQL, Native Query 및 `@Query`를 사용하지 않는다.
- Java 내부 이름은 camelCase, 외부 JSON은 snake_case, Oracle 테이블 및 컬럼은 대문자 snake_case를 사용한다.
- 포트: Spring Boot 8088, React 5174, FastAPI 8000, Ollama 11434.

## 3. DB 및 API 계약

- 최종 제출 DB 명세(16개 테이블, 152개 컬럼, 명시적 제약조건 104개, IDENTITY 16개)를 동결 기준으로 유지한다.
- PK는 `GENERATED ALWAYS AS IDENTITY`, Java 내부 ID는 `Long`, JPA는 `GenerationType.IDENTITY`, 외부 API ID는 문자열을 사용한다.
- 숫자 입력의 자료형과 범위를 검증하며 자동 반올림·절삭을 하지 않는다. 정수는 JSON 정수, BigDecimal은 JSON 숫자만 허용한다. 의미 없는 후행 0 제거는 허용한다.
- PATCH는 필드 생략과 명시적인 null을 구분한다.
- FK의 부모 ID 범위, 존재 여부 및 회원 소유권은 Service에서 검증한다.
- 물리 삭제로 확정된 회원 탈퇴는 관리자 제외, Service 순차 삭제 및 `@Transactional`을 적용하며 Cascade에 의존하지 않는다.
- 공통 오류 응답, 트랜잭션 및 필요한 동시성 제어를 일관되게 적용한다.
- `database/schema.sql`은 DDL 전용으로 유지하고 검증 SQL을 혼합하지 않는다. `database/data.sql`에는 승인된 초기 데이터만 반영한다.
- 개발용 DB의 IDENTITY 번호 공백을 유발하는 제약조건 테스트는 테스트 전용 스키마에서 수행한다. 개발용 DB에 대한 변경·복구는 별도 승인된 범위에서만 수행한다.

## 4. 로그인 및 보안

- 확정 로그인 방식은 HttpSession(30분), 로그인 성공 시 세션 ID 재발급, HttpOnly, SameSite=Lax, HTTPS 환경에서 Secure, CSRF 보호이다.
- 비밀번호는 BCrypt cost 10, 최소 15자 및 UTF-8 최대 72바이트 정책을 적용한다.
- 이메일 인증 및 이메일 인증에 의존하는 비로그인 계정 복구(아이디 찾기 및 비밀번호 재설정)는 구현 범위에서 제외한다.
- 이메일 주소는 회원 정보로 관리하며 형식 및 중복 여부를 검증한다. 이메일의 실제 소유 여부는 확인하지 않는다.
- 비밀번호 변경은 로그인한 본인만 수행하며 현재 비밀번호 및 새 비밀번호 확인값을 검증한다. 비밀번호 변경 및 탈퇴 후에는 기존 인증 세션을 무효화한다. 기존 비밀번호를 제공하지 않는다.
- 로그인 실패 제한은 동일 ID 기준 15분당 5회, IP 기준 15분당 20회로 적용한다. ID·IP 제한 기록은 각각 최대 5,000개 키로 제한하고, 계정 존재 여부와 관계없이 동일한 실패 메시지를 반환한다. 제한 초과 시 HTTP 429를 반환한다.
- 일반 회원과 관리자 권한을 분리한다.
- 비밀번호, API 키, 토큰, 실제 접속 비밀값, 개인정보 및 민감 데이터를 코드·로그·문서·Git에 노출하지 않는다.

## 5. AI Agent 및 머신러닝

- AI Agent 흐름: React → Spring Boot → FastAPI → Ollama(Action) → FastAPI → Spring Boot(검증·Oracle 조회) → FastAPI → Ollama(답변) → FastAPI → Spring Boot → React. Python에서 Spring Boot로의 독립적인 역호출을 만들지 않는다.
- 허용 Action은 보청기, 설정, 사용 기록, 상태 기록, 청력검사, 청력검사 결과, 사용자 피드백, ML 분석 결과, 추천 조회의 9개이다. 정확한 Action 식별자와 요청·응답 형식은 최종 제출 계약을 그대로 사용한다.
- 요청당 Action 1개, 허용 Action 검증, 회원 소유권 검증을 적용한다. LLM의 SQL 생성·실행, DB 변경 및 Python의 Oracle 직접 접속은 금지한다.
- Ollama `gemma3:4b`, CPU 우선, temperature=0, num_ctx=4096, Action num_predict=256, 답변 num_predict=512, keep_alive=5m, 동시 추론 1을 확정 기준으로 한다.
- 지도학습 4개 및 비지도학습 3개만 구현한다. 일반 추천, 강화학습, 자동 기기 제어 및 의료적 진단은 제외한다.
- 머신러닝은 확정 Feature 35개와 수업 범위 알고리즘 계약을 따른다. 교육용·서비스용 데이터를 분리하고 데이터 누출을 방지한다. 모델 버전, 중복 키 및 입력 스냅샷은 확정 명세를 따른다.
- PC 메모리 제한을 고려하여 LLM 및 ML의 불필요한 동시 실행을 피한다. 외부 청력검사는 안내 링크만 사용한다.

## 6. Git 작업 규칙

- 저장소: `bamboo-13-tree/ai-hearing-healthcare` (Private), 브랜치: `main`, remote: `origin`.
- 커밋 메시지는 `영문 유형(Type): 한글 작업 내용` 형식으로 작성한다.
- Git Add, Commit, Push는 사용자가 직접 수행한다. AI는 명령어와 검토 결과를 제공하고 임의로 실행하지 않는다.
- 사용자 승인 없이 브랜치, remote, 기존 커밋 이력을 변경하거나 amend, reset, rebase, force push 등을 수행하지 않는다.
- 커밋 전 변경 파일 목록, diff, 민감정보, 제외 파일 및 관련 검증 결과를 확인한다. 승인된 파일만 명시적으로 스테이징한다.
- 커밋·Push 후 `git status`, 커밋 목록 및 로컬·원격 SHA 일치 여부를 확인한다.

## 7. 진행 관리 및 완료 보고

- 개발 순서: CRUD → 로그인·권한 → AI Agent → 지도학습 → 비지도학습 → 통합 검증.
- 개발 진행, 실제 검증, 미완료 항목 및 다음 작업은 `PROGRESS.md`에 기록한다. 기능과 실행 안내가 변경되면 `README.md`도 갱신한다.
- 완료 보고에는 실제 수정 파일, 변경 내용과 이유, 실행한 검증 및 결과, 미실행·차단 항목, Git 상태와 후속 작업을 포함한다.
- 현재 단계가 끝나지 않았더라도 다음 단계로 임의 진입하지 않는다.

## 8. 4단계 CRUD 추가 확정 지침

- 4단계 동안 테스트 전용 Oracle 사용자 `HEARINGHEALTHCARE_TEST`를 유지하고 확정 `schema.sql`만 적용한다. 실제 비밀번호는 `HEARING_TEST_DB_PASSWORD`로만 전달하며 개발용 DB로 대체하지 않는다.
- 신규 스키마 직후 `initialSchemaTest`를 먼저 실행하고, 일반 `test`와 `build`에서는 `initial-schema` 태그를 제외한다. 테스트용 IDENTITY 증가는 허용하되 연속 번호를 가정하거나 시퀀스를 초기화하지 않는다.
- 일반 테스트는 Rollback을 우선하고 Commit이 필요한 테스트는 자신이 생성한 ID만 정리한다. 다른 테스트 데이터를 전체 삭제하지 않는다. 테스트 스키마는 4단계 최종 검증 후 삭제한다.
- `ActorContext` 및 유사한 인증 문맥 클래스를 만들지 않는다. 서버에서 확인한 회원 ID를 `Long`으로 Service에 전달하고 Service에서 회원 존재, 실제 ROLE, 소유권과 업무 조건을 검증한다. JSON의 `member_id`와 `role`을 인증정보로 신뢰하지 않는다.
- 4단계에서는 회원가입과 비밀번호 변경에 필요한 `PasswordEncoderFactories.createDelegatingPasswordEncoder()` Bean과 해시 처리만 선행할 수 있다. 로그인, SecurityFilterChain, HttpSession, CSRF와 세션 무효화 연동은 5단계에서 구현한다.
- DTO는 `dto/member`, `product`, `hearingaid`, `setting`, `usage`, `status`, `hearingtest`, `feedback`, `notice`, `faq`, `company`, `inquiry`, `analysis`, `recommendation` 업무별 패키지로 구분한다. 필요한 CreateRequest, PatchRequest, Response만 만들고 Entity를 직접 반환하지 않는다. PATCH의 생략과 명시적 null은 JsonNode로 구분한다.
- 확정 순서는 4-1 준비 → 4-2 공통 처리·테스트 안전성 → 4-3 Product → 4-4 Member 기본 → 4-5 HearingAid → 4-6 Setting → 4-7 UsageLog → 4-8 StatusLog → 4-9 HearingTest/Result → 4-10 Feedback → 4-11 Notice → 4-12 Faq → 4-13 CompanyInfo → 4-14 Inquiry/Answer → 4-15 분석 조회·삭제/추천 조회 → 4-16 Member 탈퇴 → 4-17 React → 4-18 CRUD 통합 검증 → 4-19 테스트 환경 정리 → 4-20 기록 정리이다.
- 분석·추천 생성은 머신러닝 단계로 남기고 추천 직접 등록·수정·삭제 API는 만들지 않는다. React는 각 백엔드 기능 검증 후 순차 연결한다.
