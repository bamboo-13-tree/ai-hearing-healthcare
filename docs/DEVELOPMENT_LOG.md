# 개발 과정

## 1. 목적 및 작성 기준

날짜별 실제 작업과 진행 이력을 기록한다. 현재 단계 요약은 PROGRESS.md에서 관리한다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

초기 양식만 구성됨. 과거 이력 및 실제 작업 기록은 아직 입력하지 않았다.

## 3. 표준 기록 양식

아래 양식을 복사하여 실제 근거가 확인된 항목을 작성한다. 이 양식 자체는 실제 기록이 아니다.

### [기록 제목]

- **작업일:**
- **개발 단계:**
- **작업 목적 및 승인 범위:**
- **실제 수행 작업:**
- **변경 파일:**
- **실행 명령 및 결과:**
- **미완료·차단 사항:**
- **관련 기록 참조:**
- **Git 반영 상태:**
- **다음 작업:**

### ProductService Oracle 통합 테스트 코드 작성

- **작업일:** 2026-12-17
- **개발 단계:** 4-3 Product CRUD
- **작업 목적 및 승인 범위:** 운영 코드를 변경하지 않고 실제 Service→Repository→테스트 Oracle 검증용 테스트만 추가
- **실제 수행 작업:** Product CRUD, 권한, 정확 중복, 참조 삭제 거부, 잠금 경로, rollback·fixture 잔존 확인 시나리오 작성
- **변경 파일:** `src/test/java/kim/boot/hearinghealthcare/ProductServiceOracleIntegrationTests.java`
- **실행 명령 및 결과:** `gradlew.bat --no-daemon compileJava compileTestJava` — exit 0, BUILD SUCCESSFUL in 33s
- **미완료·차단 사항:** 환경변수 미설정과 BCrypt 설정 충돌로 실제 Oracle 테스트 BLOCKED
- **관련 기록 참조:** `PROGRESS.md` 22장, `docs/TEST_RESULTS.md`
- **Git 반영 상태:** 미반영
- **다음 작업:** 대체 해시 정책 승인 및 안전한 실행 조건 확인 후 Product 전용 테스트 실행

### ProductService Oracle 통합 테스트 실제 실행 확인

- **작업일:** 2026-12-17
- **개발 단계:** 4-3 Product CRUD 최종 확인
- **작업 목적 및 승인 범위:** 기존 테스트 코드와 사용자 실제 실행 결과를 대조하고 4-3 완료 여부 확정
- **실제 수행 작업:** 테스트 소스 assertion 26개 요구사항 대조, Gradle XML 4/4 PASS 확인, 관련 문서 후속 갱신
- **변경 파일:** Java 코드 변경 없음; 진행·테스트·분석 관련 문서 갱신
- **실행 명령 및 결과:** 사용자가 Product 전용 테스트 실행 — BUILD SUCCESSFUL in 15s; XML tests=4, failures=0, errors=0, skipped=0
- **미완료·차단 사항:** 실제 인증 세션 기반 HTTP는 로그인 단계 선행으로 BLOCKED
- **관련 기록 참조:** `PROGRESS.md` 23장, `docs/TEST_RESULTS.md`
- **Git 반영 상태:** 미반영
- **다음 작업:** COMMIT-008 사용자 반영 검토; 4-4는 별도 승인 전 시작하지 않음

### Bouncy Castle 의존성 추가 및 Argon2id 성능 검증

- **작업일:** 2026-12-18
- **개발 단계:** 4-4-2-4
- **작업 목적 및 승인 범위:** BC 의존성 추가, 운영 코드와 분리된 Argon2id 기능·성능 검증, 승인 문서의 중간 결과 기록
- **실제 수행 작업:** `bcprov-jdk18on:1.87` 선택 확인, 후보 A·B·C의 PHC·Salt·Hash·Unicode 기능 검증, 순차 100회 및 동시 1·2·4 수준 측정
- **변경 파일:** `build.gradle`, `Argon2PasswordEncoderPerformanceTests.java`, 진행·검증·성능·기여도 문서
- **실행 명령 및 결과:** `dependencyInsight` 1분 10초 PASS, `compileTestJava` 32초 PASS, 전용 테스트 4분 7초 PASS, `build -x test` 32초 PASS
- **미완료·차단 사항:** 최종 설정·Unicode 정규화·운영 Encoder 미확정; Oracle 저장과 HTTP 인증 NOT TESTED
- **관련 기록 참조:** `PROGRESS.md` 24장, `docs/TEST_RESULTS.md`, `docs/PERFORMANCE.md`
- **Git 반영 상태:** 미반영
- **다음 작업:** 사용자 승인 후 4-4-2-5에서 최종 정책과 설정 확정
