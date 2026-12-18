# 테스트 및 검증

## 1. 목적 및 작성 기준

PASS, FAIL, NOT TESTED, BLOCKED, N/A를 구분한다. 빌드 성공만으로 기능 완료를 판단하지 않는다. 정상·오류·권한·소유권·무결성·동시성·통합 검증을 해당 범위에서 기록한다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

초기 양식만 구성됨. 과거 이력 및 실제 작업 기록은 아직 입력하지 않았다.

## 3. 표준 기록 양식

아래 양식을 복사하여 실제 근거가 확인된 항목을 작성한다. 이 양식 자체는 실제 기록이 아니다.

### [기록 제목]

- **테스트 ID 및 날짜:**
- **개발 단계:**
- **검증 대상 및 목적:**
- **코드 분석 또는 실제 실행:**
- **환경 및 테스트 DB:**
- **사전 조건:**
- **실행 명령·입력:**
- **기대 결과:**
- **실제 결과 및 증거:**
- **검증 상태:**
- **DB 변경·복구 및 확인:**
- **발생 오류 참조:**
- **미검증 범위 및 후속 작업:**

### ProductService Oracle 통합 테스트 컴파일

- **테스트 ID 및 날짜:** PRODUCT-ORACLE-COMPILE-001 / 2026-12-17
- **개발 단계:** 4-3 Product CRUD
- **검증 대상 및 목적:** 신규 ProductService Oracle 통합 테스트의 Java 컴파일
- **코드 분석 또는 실제 실행:** 실제 Gradle 컴파일 실행
- **환경 및 테스트 DB:** Java 21 / Oracle 접속 없음
- **사전 조건:** 기존 working tree 보존, `initialSchemaTest` 실행 금지
- **실행 명령·입력:** `gradlew.bat --no-daemon compileJava compileTestJava`
- **기대 결과:** 운영·테스트 소스 컴파일 성공
- **실제 결과 및 증거:** exit 0, BUILD SUCCESSFUL in 33s, `compileTestJava` 실행
- **검증 상태:** 컴파일 PASS / Product Oracle 기능 BLOCKED
- **DB 변경·복구 및 확인:** DB 접속·변경 0건, rollback·잔존 여부 NOT TESTED
- **발생 오류 참조:** 없음
- **미검증 범위 및 후속 작업:** 실제 CRUD·권한·잠금·rollback은 환경변수 및 BCrypt 정책 충돌 해소 후 실행

### ProductService Oracle 통합 테스트 실제 실행

- **테스트 ID 및 날짜:** PRODUCT-ORACLE-001 / 2026-12-17
- **개발 단계:** 4-3 Product CRUD 최종 확인
- **검증 대상 및 목적:** 실제 ProductService Bean→Repository→테스트 Oracle 업무 로직
- **코드 분석 또는 실제 실행:** 사용자 실제 Gradle 실행 및 Codex의 테스트 소스·XML 대조
- **환경 및 테스트 DB:** Java 21, Oracle FREEPDB1, HEARINGHEALTHCARE_TEST; 비밀번호는 프로세스 환경변수로만 전달 후 제거
- **사전 조건:** `initialSchemaTest` 제외, 기존 테스트 스키마 사용
- **실행 명령·입력:** `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.ProductServiceOracleIntegrationTests"`
- **기대 결과:** 테스트 4개 성공, 실패·오류·스킵 없음
- **실제 결과 및 증거:** BUILD SUCCESSFUL in 15s; XML tests=4, failures=0, errors=0, skipped=0, time=7.227s; HikariPool 정상 종료
- **검증 상태:** PASS
- **DB 변경·복구 및 확인:** 각 시나리오 rollback 실행 후 고유 Product/Member token 잔존 없음 assertion PASS
- **발생 오류 참조:** 없음; 기존 ERR-037은 사용자 문서 반영 완료
- **미검증 범위 및 후속 작업:** Product 전용 독립 트랜잭션 경쟁은 미실시; 실제 인증 HTTP는 로그인 단계 선행으로 BLOCKED

### Argon2id 기능 및 성능 검증

- **테스트 ID 및 날짜:** ARGON2-PERF-001 / 2026-12-18
- **개발 단계:** 4-4-2-4
- **검증 대상 및 목적:** Spring Security 7.1.2 `Argon2PasswordEncoder`와 BC 1.87의 기능·설정·성능·동시 실행
- **코드 분석 또는 실제 실행:** 실제 Java 21 JUnit 실행
- **환경 및 테스트 DB:** Windows 10, 6 logical processors, JVM max heap 512 MiB; Oracle DB 접속 없음
- **사전 조건:** 운영 `SecurityConfig` 미사용, 실제 회원 비밀번호 미사용, 동시 실행 최대 4
- **실행 명령·입력:** `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.Argon2PasswordEncoderPerformanceTests"`
- **기대 결과:** 후보 A·B·C의 기능 assertion 및 측정 완료
- **실제 결과 및 증거:** BUILD SUCCESSFUL in 4m 7s; XML tests=1, failures=0, errors=0, skipped=0, time=238.674s
- **검증 상태:** PASS
- **DB 변경·복구 및 확인:** Oracle 접속·변경 없음, N/A
- **발생 오류 참조:** 없음
- **미검증 범위 및 후속 작업:** 실제 Oracle 저장, HTTP 로그인, 입력 정책 Service 검증, 운영 설정은 NOT TESTED

기능 assertion은 서로 다른 자동 Salt, 각 해시의 원문 검증, 오류 비밀번호 거부, PHC `$argon2id$v=19`, Salt 16바이트, Hash 32바이트, 후보별 m/t/p, 한글·특수문자·이모지·공백, 앞뒤 공백과 대소문자 구분, 128 Unicode 코드 포인트, 길이 97자와 동시 실행 성공을 포함한다. BCrypt Encoder는 호출하지 않았다.

`gradlew.bat --no-daemon build -x test`도 32초에 PASS했다. 전체 기존 테스트는 Oracle 연결 환경변수를 요구하므로 이번 작업에서 실행하지 않았다.
