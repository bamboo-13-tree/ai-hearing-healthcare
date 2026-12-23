# 설계 및 변경 이력

## 11단계 배포 구성 (2026-12-23)

- 기존 개발계획서 제19장 승인 WAR 정적 패키징 이행. `build.gradle` reactBuild 후 processResources generated static, 기존 `WebMvcConfig` 승인된 실제 React route whitelist forwarding 및 `WebSecurityConfig` GET/HEAD 공개 UI/해시 asset 범위; API 보호 유지. ROOT.war `/` 컨텍스트를 사용해 기존 Router와 Axios `/api` base를 유지한다. DDL/업무 정책 버전 변경 없음. 실제 빌드와 영향 회귀 37/37 PASS, 실제 외부 Tomcat 11.0.25 ROOT.war 검증 1/1 PASS, 정적 리소스/SPA·보안/API·Oracle 정상 실행, 왕복 및 복구 확인.

## 1. 목적 및 작성 기준

ERD.md는 기존 구조 문서로 유지하고 여기에는 승인된 설계 변경 이력을 기록한다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

실제 개발 및 검증 과정에서 확인된 기록을 아래에 누적 관리한다.

## 3. 표준 기록 양식

아래 양식을 복사하여 실제 근거가 확인된 항목을 작성한다. 이 양식 자체는 실제 기록이 아니다.

### [기록 제목]

- **변경 ID 및 날짜:**
- **변경 대상:**
- **변경 전:**
- **변경 후:**
- **변경 이유:**
- **대안 및 결정 참조:**
- **사용자 승인 근거:**
- **영향 범위:**
- **실제 반영 파일:**
- **검증 결과:**
- **미반영 사항:**

### 비밀번호 해시 알고리즘 변경

- **변경 ID 및 날짜:** DESIGN-ARGON2-001 / 2026-12-18
- **변경 대상:** 비밀번호 해시 알고리즘 및 입력 정책
- **변경 전:** DelegatingPasswordEncoder의 기본 BCrypt 사용
- **변경 후:** Argon2PasswordEncoder를 이용한 Argon2id 직접 적용
- **변경 이유:** BCrypt 직접·간접 사용 금지 정책 준수 및 현재 개발환경에 적합한 비밀번호 해시 설정 선정
- **대안 및 결정 참조:** DECISION-ARGON2-001
- **사용자 승인 근거:** 2026-12-18 Argon2id, Bouncy Castle 1.87, 후보 A 및 비밀번호 입력 정책 최종 승인
- **영향 범위:** 비밀번호 해시 생성 및 검증, 후속 회원가입·로그인·비밀번호 변경
- **실제 반영 파일:** build.gradle, SecurityConfig.java, Argon2PasswordEncoderPerformanceTests.java, SecurityConfigArgon2IntegrationTests.java
- **검증 결과:** 독립 기능·성능 테스트 1/1 PASS, 실제 Bean 테스트 3/3 PASS, DB 비접속 빌드 PASS
- **미반영 사항:** 회원 입력 정책의 업무 검증, 실제 Oracle 저장, 로그인 및 세션 인증

#### 변경 전후 비교

| 항목 | 변경 전 | 변경 후 |
|---|---|---|
| 해시 알고리즘 | 기본 BCrypt | Argon2id |
| 구현 방식 | DelegatingPasswordEncoder | Argon2PasswordEncoder |
| 최소 비밀번호 길이 | 15자 정책 | 15 Unicode 코드 포인트 |
| 최대 비밀번호 길이 | 최초 BCrypt 정책은 UTF-8 최대 72바이트였으나 BCrypt 금지 승인 이후 대체 정책 확정 전까지 적용하지 않음 | 128 Unicode 코드 포인트 |
| Salt | 기존 알고리즘 방식 | 16 bytes 자동 생성 |
| Hash | 기존 알고리즘 방식 | 32 bytes |
| 메모리 비용 | 해당 Argon2 설정 없음 | 19 MiB |
| 반복 횟수 | 기존 알고리즘 비용 설정 | 2 |
| 병렬성 | 해당 Argon2 설정 없음 | 1 |
| DB 컬럼 | PASSWORD_HASH | 기존 컬럼 유지 |

DB 테이블, 컬럼, PK, FK, CHECK, UNIQUE 및 IDENTITY 구조는 변경하지 않았다.

기존 회원 데이터 이전 대상은 조회 시점 기준 0건이었다.

기존 MVC 계층 및 프로젝트 구조를 유지하였다.

관련 문서:

- TECHNICAL_DECISIONS.md
- SECURITY_AND_INTEGRITY.md
- PERFORMANCE.md
- TEST_RESULTS.md
- CODE_ANALYSIS.md
