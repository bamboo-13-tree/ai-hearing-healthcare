# 개선사항 및 프로젝트 한계

## 6단계 확인 제한

- 실제 취소 전파 및 작업 종료 미확인 시 안전 복구, 전체 E2E 자원 최대치, 모델 답변 정확성/한국어 품질, Oracle 전후 전체 데이터 해시는 추가 검증 범위다. 현재 슬롯을 보수적으로 유지하고 출력 최소 형식/권한을 검증한다. 단일 대상 자동 선택 계약은 2026-12-23 사용자 승인 후 보완했다. 실제 Oracle HTTP 1/1 및 fixture 정리 확인 후 COMMIT-022 필요. 개별 Oracle HTTP 요청의 응답 시간, 전체 통합의 peak RAM/VRAM, 실제 Oracle 동시 경합/강제 연결 단절·취소 및 실제 Oracle 브라우저 직접 E2E는 NOT TESTED. 최종 XML의 Hibernate HHH100123(default JDBC fetch size 10) 및 Mockito 동적 Java agent의 향후 JDK 제한은 경고로 기록하며 관련 설정/의존성 변경은 수행하지 않았다.

## HearingAid CRUD 현재 한계

- Oracle 5/5와 fixture rollback·ID별 정리는 PASS했다. 전체 스키마 데이터 해시 비교는 수행하지 않았으므로 모든 기존 데이터의 완전 동일성을 검증했다고 보지 않는다.
- 실제 인증·HttpSession·CSRF는 5단계 후속 범위다.
- DTO 3개의 staged 내용과 최신 Working Tree가 다르므로 COMMIT-016 전 사용자가 IntelliJ에서 승인 파일을 다시 선택해야 한다.

## 1. 목적 및 작성 기준

리팩터링, 실패 경험, 대안, 한계 및 개선 방향을 기록한다. 제안과 실제 적용을 구분한다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

실제 개발 및 검증 과정에서 확인된 기록을 아래에 누적 관리한다.

## 3. 표준 기록 양식

아래 양식을 복사하여 실제 근거가 확인된 항목을 작성한다. 이 양식 자체는 실제 기록이 아니다.

### [기록 제목]

- **기록 ID 및 날짜:**
- **현재 문제 또는 한계:**
- **근거:**
- **실패 경험 및 대안:**
- **개선 제안:**
- **예상 영향:**
- **승인 여부:**
- **실제 변경 파일 및 내용:**
- **실제 검증 및 성능 참조:**
- **남은 한계:**
- **후속 작업:**

### Product Oracle 검증 차단 조건

- **기록 ID 및 날짜:** LIMIT-0043-PRODUCT-ORACLE / 2026-12-17
- **현재 문제 또는 한계:** 최초 확인 시 테스트 비밀번호가 없어 Oracle 실행이 BLOCKED였음. 기존 delegating PasswordEncoder의 BCrypt 정책 충돌은 별도 로그인·인증 과제로 존재함
- **근거:** 최초 환경변수 부재 확인 후 사용자가 SecureString 기반 프로세스 환경변수로 전달하여 Product 테스트 4/4 성공
- **실패 경험 및 대안:** 실행 실패를 만들거나 Security 설정을 우회하지 않음
- **개선 제안:** 사용자가 대체 해시 방식과 최대 입력 길이를 승인한 뒤 기존 설정을 별도 승인 범위에서 수정·검증
- **예상 영향:** Product Oracle 통합 검증 BLOCKED는 해제됨. 해시 정책 문제는 인증 관련 구현 전에 별도 해결 필요
- **승인 여부:** 대체 해시 정책 승인 대기
- **실제 변경 파일 및 내용:** 운영 설정 변경 없음
- **실제 검증 및 성능 참조:** ProductService Oracle 통합 테스트 BUILD SUCCESSFUL, XML 4/4 PASS
- **남은 한계:** 실제 인증 HTTP와 Product 전용 독립 트랜잭션 경쟁은 미검증. BCrypt 금지에 맞는 대체 해시·최대 입력 길이는 승인 대기
- **후속 작업:** Product 테스트 실패 원인으로 BCrypt를 기록하지 않고 로그인·인증 별도 승인 작업에서 처리

### Argon2id 적용 과정의 한계 및 후속 검증

- **기록 ID 및 날짜:** IMPROVEMENT-ARGON2-001 / 2026-12-18
- **현재 문제 또는 한계:** 기존 `DelegatingPasswordEncoder`는 기본 BCrypt를 사용하여 프로젝트의 BCrypt 직접·간접 사용 금지 및 15~128 Unicode 코드 포인트 정책과 맞지 않았다. 승인된 Argon2id Bean 적용과 독립 기능 검증은 완료했지만 실제 회원가입·로그인·Oracle 저장 환경은 아직 검증하지 않았다.
- **근거:** BCrypt 방식은 프로젝트 요구사항에 따라 제외했다. PBKDF2와 Argon2id를 대안으로 검토했고, 메모리 비용을 조절할 수 있는 Argon2id를 선정했다. PBKDF2가 안전하지 않다는 의미가 아니며 PBKDF2와 Argon2id의 직접 성능 비교는 수행하지 않았다. 최종 설정은 `new Argon2PasswordEncoder(16, 32, 1, 19456, 2)`이다.
- **실패 경험 및 대안:** 후보 A(19 MiB/t=2/p=1), B(47 MiB/t=1/p=1), C(64 MiB/t=3/p=4)를 독립 Encoder 환경에서 비교했다. encode 평균은 A 26.160ms, B 40.102ms, C 160.976ms였고 동시 4 혼합 요청 처리량은 A 24.841req/s, B 12.084req/s, C 4.556req/s였다. 혼합 요청은 encode·정상 matches·오류 matches를 포함하므로 실제 로그인 HTTP 처리량이 아니다.
- **개선 제안:** 실제 Member 회원가입과 비밀번호 변경 단계에서 15~128 코드 포인트, 전체 공백 거부, 확인값 일치, 원본 문자열 보존을 검증한다. 로그인 구현 후에는 Oracle 조회, Spring Security 인증, 세션 및 요청 제한을 포함한 동시 인증 성능과 Java 프로세스 최대 메모리를 측정한다. AI Agent·ML 동시 실행 환경의 자원 경합 검증은 해당 단계에서 별도 수행한다.
- **예상 영향:** 후보 A는 현재 환경의 비교 후보 중 가장 낮은 지연과 가장 높은 처리량을 보였지만, 동시 인증 요청이 증가하면 Argon2id의 CPU·메모리 비용이 서버 자원 부담으로 이어질 수 있다. 실제 HTTP 환경 측정을 통해 요청 제한과 운영 설정의 적정성을 확인할 필요가 있다.
- **승인 여부:** Argon2id, Bouncy Castle 1.87 및 후보 A는 사용자 승인과 실제 적용을 완료하였다. 비밀번호 입력 정책은 사용자 승인을 완료하였으며, 실제 업무 입력 검증은 후속 Member DTO·Service 구현 단계에서 수행한다.
- **실제 변경 파일 및 내용:** `build.gradle`에 Bouncy Castle 1.87 의존성을 추가하고 `SecurityConfig`의 BCrypt 기반 Bean을 승인된 `Argon2PasswordEncoder`로 교체했다. 독립 성능 테스트와 실제 Spring Bean 테스트를 추가했다.
- **실제 검증 및 성능 참조:** `ARGON2-PERF-001`, `ARGON2-CONFIG-001`, `PERFORMANCE.md`, `TEST_RESULTS.md`. 후보 A·B·C 기능 및 동시 실행 검증과 실제 PasswordEncoder Bean 테스트 3/3은 PASS다. PBKDF2 직접 비교, 실제 HTTP 로그인 성능, 실제 Oracle Argon2id 저장은 NOT TESTED다.
- **남은 한계:** 독립 Encoder 측정에는 HTTP, Oracle 조회, 실제 인증 흐름, 세션 생성과 로그인 실패 제한 비용이 포함되지 않았다. 구간 종료 CPU와 JVM committed heap은 실제 구간 평균·최대 CPU 또는 프로세스 최대 working set과 동일하지 않다. 실제 회원 데이터 0건 확인으로 기존 해시 이전은 N/A였지만 이후 생성될 회원 데이터의 저장·조회는 별도 검증이 필요하다.
- **후속 작업:** Member DTO·Service에서 승인된 입력 정책을 구현하고 실제 Oracle 저장을 검증한다. 로그인 단계에서 실제 인증·세션·CSRF·요청 제한과 동시 요청 자원 사용을 확인한다. 운영 설정 변경이나 추가 자원 제어가 필요하면 영향 범위를 보고하고 사용자 승인을 받는다.

### Member 중복 경쟁 오류 응답 한계

- **기록일:** 2026-12-22 / 4-4-5
- **현재 한계:** exists 사전 검사 이후 동시 요청이 같은 login/email을 저장하면 Oracle UNIQUE는 무결성을 지키지만 현재 Service만으로 정확한 409 코드를 보장하지 못한다.
- **선택 이유:** 사용자 학습 범위를 우선해 이번 단계에는 `saveAndFlush()`와 `DataIntegrityViolationException` 변환을 도입하지 않았다.
- **검증 상태:** 사전 중복 검사는 mock PASS, 실제 Oracle 경쟁·flush 시점·HTTP 오류는 NOT TESTED다.
- **후속 작업:** 별도 승인 후 실제 Oracle 통합 및 동시 요청에서 제약조건명과 공통 예외 처리 범위를 검토한다.
