# 코드 분석

## 11단계 빌드/배포 분석 대상

- `build.gradle` reactBuild Exec → processResources static 생성/Boot WAR 산출, `WebMvcConfig.addViewControllers` 허용 SPA forward 및 `WebSecurityConfig.securityFilterChain` UI/asset GET·HEAD 접근 제어. `ServletInitializer` 외부 Servlet 컨테이너 기동 경로 유지. `PackagedWarVerification.ps1` 외부 Tomcat isolated base, SHA copy 및 DB guard, `PackagedWarHttpIntegrationTests` 실제 WAR static/CRUD/AI·ML/복구. 상세 사용자 코드 분석은 개발 완료 후 진행.

## 9~10단계 최종 검증 코드 분석 대상

- `FinalSystemOracleIntegrationTests`: 브라우저 단계 대기, 실제 HTTP 검증·독립 UNIQUE 및 rollback, Member 탈퇴·fixture cleanup. `FinalOracleSnapshot`: 구조 검증·SERIALIZABLE 테이블/PK 정렬 읽기 및 NULL/길이 구분 해시·행 수 복구 확인. `FinalTransportTests`/`final_transport_fixture.py`: 실제 503/504/interrupt 경로와 슬롯 정책 시험. `FinalSystemVerification.ps1`: 테스트 전용 자격증명 전달·서버 생명주기·자원 표본 수집. 사용자 상세 코드 학습은 개발 이후.

## 8단계 코드 분석 대상

- `MlAnalysisRequest.fromJson`, `MlAnalysisInputService.prepare`/`patternThresholds`/`environmentFeatures`/`abnormalFeatures`, `UsageAggregation.aggregate`: 타입별 입력, 비교 검사, 구간 분할, 30일 개인 기준 계산, 소유 원본 스냅샷. `MlAnalysisSaveService.save`, `MlResponseValidator.validate`: 결과 스키마 및 learning_type·중복/트랜잭션, 기존 키 유지.
- `python/machine_learning/unsupervised/train.py` synthetic_rows/train/evaluate, contracts.validate_features/cluster_summary, 공유 supervised/routes.load_model/predict/analyze: 그룹 분리, train-only scaler, KMeans 선정, IsolationForest, 단일 캐시 및 Feature 무결성.
- `MlPage.jsx`: 세 분석의 입력 및 교육용 결과 표시. 위 코드의 상세 분석·사용자 학습은 개발 이후 진행.

## 7단계 코드 분석 대상

- MlAnalysisRequest.fromJson → MlAnalysisController.create → MlAnalysisService.analyze → MlAnalysisInputService.prepare/Snapshot.key → FastApiClient.callMl → MlResponseValidator.validate → MlAnalysisSaveService.save/findCommitted. Python supervised/contracts, train.train, routes.load_model/predict/analyze, AI begin_work/finish_work. React MlPage, App/Layout/api.js, SupervisedMlTests 및 SupervisedMlOracleHttpIntegrationTests의 guard/cleanup, 실제 4종 분석 snapshot·추천, 중복 재사용, AI 경쟁 및 실제 rollback assertion. 학습은 개발 이후 진행한다.

### 대상 선택 보강 분석 대상

- AiAgentService.explicitTarget/mergeTarget/applyExplicitTarget 및 chat의 후보 분기와 getMine/get 소유권 확인, Python action_schema/ActionRequest, AiAgentServiceTests 및 실제 Oracle 통합의 guard/cleanup, 8개 spy Bean과 9개 Service 호출, 16개 테이블 count 비교 assertion. 정규식, 동적 JSON Schema const, 명시 ID와 후보 결정 구분은 개발 종료 후 학습 필요.

## 6단계 코드 분석 대상

- AiAgentController.chat → AiAgentService.chat/parse/query/project → 기존 9개 읽기 Service → FastApiClient.call/finished; ExecutionGate.acquire/release. Python routes.generate/select_action/answer/status 및 main.app; React AiPage, App, Layout, api.js. 실제 통합 테스트는 AiAgentServiceTests, AiAgentOracleHttpIntegrationTests, AuthSecurityMvcTests, AuthBrowserFixtureTests, Python test_ai_agent. 학습과 상세 메서드 분석은 개발 완료 후 진행한다.

## 5단계 인증 코드 분석 대상

- WebSecurityConfig의 요청별 접근 제어, DaoAuthenticationProvider와 기존 PasswordEncoder, VerifiedMemberFilter의 실제 회원 재검증, AuthSessionService의 명시적 SecurityContext 저장·세션 회전·commit 후 무효화 및 LoginRateLimiter의 시간 창/상한을 개발 종료 후 학습한다.
- React authApi/api 및 App/Layout/AccountPages의 세션 상태, CSRF 요청 헤더 및 민감값 일시적 전송 동작을 분석 대상으로 기록한다.

## 4-17 React 분석 대상

- `App.jsx` 확인된 세션/라우팅, `ResourcePage.jsx` 목록/상세와 요청 상태, `resourceFields.js` 변경 필드 및 문자열 ID 보존, `api.js` Axios 응답 처리, `AccountPages.jsx` 회원 요청을 개발 완료 후 사용자 코드 분석 및 학습 대상으로 정리한다.

## 4-16 회원 탈퇴 분석 대상

- `MemberController.withdraw`에서 인증된 ID만 전달하고 `MemberService.withdraw`에서 부모 조회/잠금, 선별 삭제 목록 구성, FK 순서별 flush, 회원 최종 삭제까지 수행한다. 학습 및 코드 분석 필요 대상은 트랜잭션의 flush와 commit 차이, 독립 트랜잭션 잠금 대기, 예외 발생 후 실제 rollback 및 테스트 fixture 정리이다. 상세 분석 및 사용자 학습은 개발 완료 후 진행한다.

## 4-11~4-15 분석 대상

- `NoticeService`/`FaqService`/`CompanyInfoService`: 공개 상태 조회와 실제 ADMIN 검증, DTO의 엄격한 필수값 및 PATCH 생략 처리.
- `InquiryService`: Member 및 Inquiry 비관적 잠금, 상태 전이, UNIQUE 예외 제한 변환 및 답변 작성자 노출 범위.
- `MlAnalysisService`/`RecommendationService`: JSON CLOB 객체 변환, 부모 분석과 보청기·설정 참조 검증, 추천 선삭제·flush. 상세 사용자 학습 및 코드 분석은 개발 완료 후 실시한다.

## 4-6~4-10 CRUD 흐름

- 중첩 자원 Controller는 문자열 경로 ID와 원본 JSON을 검증하고, Service가 부모 소유권과 자식 참조 일치를 확인한다.
- PATCH DTO의 presence flag가 생략과 명시적 null을 구분하고 Service는 변경값이 없으면 timestamp와 저장 호출을 유지하지 않는다.
- HearingTestService는 부모와 결과를 한 트랜잭션 경계에서 관리하며 부모 삭제 시 결과를 먼저 삭제·flush한다.
- HearingAidStatusLogService는 USER 원본 기록과 ADMIN 검증 정보를 분리하고, 관리자 원본 정정 시 검증 추적 필드를 초기화한다.
- 상세 학습과 사용자 직접 설명 확인은 개발 완료 후 대상으로 유지한다.

## HearingAid CRUD 흐름

- Controller가 문자열 ID·JSON을 검증하고 Service에 위임한다. DTO는 허용 필드·자료형·null·presence를 구분한다.
- Service는 정렬 조회, USER 소유권, 모드·날짜·상태, no-op, 고정 잠금 순서와 하위 참조를 처리한다.
- Repository에는 `findByMemberIdOrderByCreatedAtDescHearingAidIdDesc`만 추가했다.
- Oracle 테스트는 rollback CRUD와 독립 트랜잭션 Product 경쟁을 구분하며 실제 5/5 실행이 PASS했다.

## 1. 목적 및 작성 기준

실제 소스 기준으로 분석하며 코드 분석과 실행 검증을 구분한다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

실제 개발 및 검증 과정에서 확인된 기록을 아래에 누적 관리한다.

## 3. 표준 기록 양식

아래 양식을 복사하여 실제 근거가 확인된 항목을 작성한다. 이 양식 자체는 실제 기록이 아니다.

### [기록 제목]

- **분석일 및 소스 기준:**
- **파일·클래스:**
- **계층 및 역할:**
- **필드·의존성:**
- **메서드별 입력·처리·반환:**
- **실행 흐름:**
- **검증·예외·트랜잭션:**
- **실제 코드 및 설명:**
- **이해도·직접 설명 여부:**
- **학습 상태:**
- **관련 테스트 참조:**

### ProductService Oracle 통합 흐름

- **분석일 및 소스 기준:** 2026-12-17 현재 working tree
- **파일·클래스:** `ProductService`, `ProductServiceOracleIntegrationTests`
- **계층 및 역할:** 실제 Service Bean의 업무 검증 후 JpaRepository Query Method와 Oracle 연결
- **필드·의존성:** Product/Member/HearingAid Repository, DataSource, EntityManager, TransactionManager
- **메서드별 입력·처리·반환:** 목록·상세, 관리자 등록, PATCH, 삭제와 `ProductResponse` 반환을 검증 대상으로 구성
- **실행 흐름:** rollback 트랜잭션 → 연결 확인 → fixture 저장/flush → Service 호출 → Repository 재조회 → rollback → 별도 트랜잭션 잔존 확인
- **검증·예외·트랜잭션:** 401/403/404/409, 정확 중복 400, 비관적 잠금 조회 경로 및 rollback 포함
- **실제 코드 및 설명:** 운영 코드 변경 없이 전용 통합 테스트 파일로 분리
- **이해도·직접 설명 여부:** 사용자 확인 필요
- **학습 상태:** 코드 분석 필요
- **관련 테스트 참조:** PRODUCT-ORACLE-COMPILE-001; 당시 Oracle 실행은 BLOCKED였고 이후 PRODUCT-ORACLE-001에서 4/4 PASS로 해제

### ProductService Oracle 실행 확인

- **분석일 및 소스 기준:** 2026-12-17 실제 실행 후
- **파일·클래스:** `ProductServiceOracleIntegrationTests`
- **계층 및 역할:** Spring Boot 전체 컨텍스트의 실제 ProductService Bean과 실제 Repository Bean을 테스트 Oracle에 연결
- **필드·의존성:** ProductService, ProductRepository, MemberRepository, HearingAidRepository, DataSource, EntityManager, TransactionManager
- **메서드별 입력·처리·반환:** 조회, 관리자 등록, PATCH, 삭제와 상태별 ResponseStatusException assertion
- **실행 흐름:** 안전 연결 assertion → fixture flush → Service 호출 → Repository 저장 상태 assertion → rollback → 별도 트랜잭션 잔존 없음 assertion
- **검증·예외·트랜잭션:** 4개 테스트 전체 PASS; Product 수정·삭제에서 `findLockedByProductId` 경로 실행
- **실제 코드 및 설명:** Java 수정 없이 기존 테스트 assertion과 XML 결과 대조
- **이해도·직접 설명 여부:** 사용자 확인 필요
- **학습 상태:** 코드 분석 필요
- **관련 테스트 참조:** PRODUCT-ORACLE-001


### SecurityConfig Argon2id PasswordEncoder 코드 분석

- **분석일 및 소스 기준:** 2026-12-18 / 4-4-2-6 구현 결과
- **파일·클래스:** `src/main/java/kim/boot/hearinghealthcare/security/SecurityConfig.java`
- **계층 및 역할:** Spring Security 설정 클래스, 비밀번호 해시 구현체 Bean 등록
- **필드·의존성:** Spring Security PasswordEncoder, Argon2PasswordEncoder, Bouncy Castle 1.87
- **메서드별 입력·처리·반환:** passwordEncoder()는 입력 매개변수 없이 승인된 Argon2PasswordEncoder를 생성하고 PasswordEncoder 타입으로 반환한다.
- **실행 흐름:** Spring 설정 클래스 인식 → Bean 생성 → PasswordEncoder 의존성 주입 → 해시 생성 및 검증
- **검증·예외·트랜잭션:** 실제 Bean 생성 및 해시 검증 PASS. DB 트랜잭션은 해당 설정 클래스의 책임이 아니다.
- **이해도·직접 설명 여부:** 사용자 직접 설명 및 이해도 확인 필요
- **학습 상태:** 코드 분석 필요
- **관련 테스트 참조:** ARGON2-CONFIG-001

#### 1. 기존 코드의 문제

기존 생성 방식:

```java
PasswordEncoderFactories.createDelegatingPasswordEncoder()
```

DelegatingPasswordEncoder는 여러 비밀번호 해시 형식을 처리할 수 있는 구조이며 해당 팩토리의 기본 해시 알고리즘은 BCrypt이다.

본 프로젝트는 BCrypt 직접·간접 사용을 금지하므로 기존 설정을 유지할 수 없었다.

#### 2. 변경된 핵심 코드

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new Argon2PasswordEncoder(16, 32, 1, 19456, 2);
}
```

기존 PasswordEncoder 인터페이스는 유지하고 실제 반환 구현체를 Argon2PasswordEncoder로 교체하였다.

#### 3. @Configuration

Spring 설정 클래스를 나타내는 어노테이션이다.

SecurityConfig에서 PasswordEncoder Bean을 등록하기 위해 사용한다.

기존 설정인 `proxyBeanMethods = false`는 설정 클래스의 Bean 메서드 간 호출에 대한 프록시 기반 가로채기를 사용하지 않는다는 의미이다.

#### 4. @Bean

메서드에서 반환한 객체를 Spring 컨테이너가 관리하는 Bean으로 등록하는 어노테이션이다.

다른 클래스에서 PasswordEncoder를 의존성으로 주입받아 사용할 수 있다.

#### 5. PasswordEncoder 반환 타입

```java
public PasswordEncoder passwordEncoder()
```

PasswordEncoder는 인터페이스이다.

실제 반환 객체는 Argon2PasswordEncoder이지만 다른 계층에서는 PasswordEncoder 인터페이스를 통해 해시 생성 및 검증 기능을 사용할 수 있다.

기존 계층 구조를 유지하면서 구체적인 해시 구현체의 변경 영향을 줄일 수 있다.

#### 6. Argon2PasswordEncoder 생성자

```java
new Argon2PasswordEncoder(16, 32, 1, 19456, 2)
```

| 순서 | 인자 | 적용값 | 설명 |
|---:|---|---:|---|
| 1 | saltLength | 16 | Salt 길이(bytes) |
| 2 | hashLength | 32 | Hash 길이(bytes) |
| 3 | parallelism | 1 | 알고리즘 내부 병렬성 |
| 4 | memory | 19456 | 메모리 비용(KiB) |
| 5 | iterations | 2 | 반복 횟수 |

19456 KiB는 19 MiB이다.

Memory 값은 전체 Java 프로세스의 최대 메모리 사용량을 의미하지 않는다.

#### 7. encode() 메서드

개념 설명용 예시:

```java
String encodedPassword = passwordEncoder.encode(rawPassword);
```

- 입력: 원본 비밀번호
- 처리: 임의의 Salt 생성 및 Argon2id 해시 계산
- 반환: 알고리즘, 설정값, Salt, Hash가 포함된 문자열

동일한 원본 비밀번호를 여러 번 encode하더라도 자동 생성되는 Salt가 다르므로 서로 다른 해시가 생성될 수 있다.

#### 8. matches() 메서드

개념 설명용 예시:

```java
boolean matched = passwordEncoder.matches(
        rawPassword,
        encodedPassword
);
```

- 입력: 원본 비밀번호 후보 및 저장된 해시 문자열
- 처리: 저장 문자열에 포함된 설정과 Salt를 이용하여 입력값 검증
- 반환: 일치하면 true, 일치하지 않으면 false

저장된 해시를 복호화하여 원본 비밀번호를 구하는 방식이 아니다.

#### 9. 잘못된 비교 방식

개념 설명용 예시:

```java
passwordEncoder.encode(rawPassword).equals(encodedPassword)
```

위 방식은 올바른 비밀번호 검증 방식이 아니다.

encode()를 새로 호출하면 다른 Salt가 사용될 수 있으므로 원본 비밀번호가 동일하더라도 해시 문자열이 달라질 수 있다.

비밀번호 일치 검증은 PasswordEncoder.matches()를 사용한다.

#### 10. 회원가입 및 로그인 적용 흐름

회원가입 예정 흐름:

```text
Controller
    → MemberService
    → 비밀번호 입력 정책 검증
    → PasswordEncoder.encode()
    → MemberRepository
    → Oracle PASSWORD_HASH 저장
```

로그인 예정 흐름:

```text
로그인 요청
    → 승인된 인증 처리
    → 회원 조회
    → PasswordEncoder.matches()
    → 인증 성공 또는 실패 처리
```

위 흐름은 승인된 후속 구현 방향이며 현재 회원가입과 로그인 기능이 실제로 구현·검증되었다는 의미가 아니다.

#### 11. 실제 Bean 테스트 분석

- 테스트 파일: `SecurityConfigArgon2IntegrationTests.java`
- 테스트 목적: 실제 SecurityConfig에서 생성된 PasswordEncoder Bean 검증
- 테스트 방식: 최소 AnnotationConfig 기반 Spring Context 사용
- Oracle 접속: 없음
- 전체 Spring Boot 애플리케이션 기동: 해당 테스트의 검증 범위가 아님
- 실제 테스트 결과: 3개 PASS, 실패 0개, 오류 0개, 스킵 0개

독립적으로 Argon2PasswordEncoder를 생성한 테스트와 실제 SecurityConfig의 Bean을 검증하는 테스트를 구분한다.

#### 12. 계층별 책임 구분

SecurityConfig는 PasswordEncoder Bean을 생성하는 역할을 담당한다.

비밀번호 최소·최대 길이, 전체 공백 여부, 비밀번호 확인값, 회원 존재 여부 등의 업무 검증은 후속 MemberService에서 담당한다.

MemberRepository는 해시 알고리즘을 직접 실행하지 않고 회원 데이터를 저장 및 조회한다.

#### 13. 사용자 학습 확인 항목

- PasswordEncoder 인터페이스를 반환 타입으로 사용하는 이유
- Argon2PasswordEncoder 생성자 인자 5개의 의미
- @Configuration과 @Bean의 역할
- encode()와 matches()의 차이
- 동일한 비밀번호에서 서로 다른 해시가 생성되는 이유
- 별도 Salt 컬럼을 추가하지 않은 이유
- 비밀번호 정책 검증과 해시 생성 책임을 구분하는 이유

사용자가 직접 설명하고 관련 코드를 분석하기 전까지 학습 완료로 처리하지 않는다.

### Member DTO 입력 구조 분석

- **분석일:** 2026-12-21 / 4-4-4
- `MemberCreateRequest.fromJson()`은 객체와 허용 필드를 확인한 뒤 login_id, password, password_confirm, member_name, email을 필수 문자열로 읽는다.
- `MemberPatchRequest.fromJson()`은 member_name 하나만 허용하며 빈 객체와 명시적 null을 거부하고 `memberNamePresent`를 보존한다.
- `MemberEmailPatchRequest.fromJson()`은 email의 존재·null·문자열 자료형만 검증하고 정규화와 형식 검증은 Service에 남긴다.
- `MemberPasswordPatchRequest.fromJson()`은 세 비밀번호 필드를 필수 문자열로 읽되 문자열을 변경하지 않는다.
- 공통 처리 순서는 `requireObject` → `validateAllowedFields` → `field` → `string` → DTO 생성이다.
- Product DTO와 같이 `JsonNode`와 `ALLOWED_FIELDS`를 사용하지만, Member DTO는 이번 단계에서 업무 길이·허용값을 적용하지 않고 원문을 Service로 전달한다.
- `MemberResponse`는 기존 생성자·Getter 구조를 유지하며 Jackson snake_case 설정에서 승인된 7개 필드만 직렬화된다.

### MemberService 코드 분석

- `create`: 입력 정규화·검증 → 중복 확인 → Argon2id encode → USER/timestamp 설정 → save → 응답 변환 순서다.
- `getMe`: 서버 검증 ID로 실제 회원과 USER/ADMIN 역할을 확인하고 응답한다.
- `patch`와 `changeEmail`: `findLockedByMemberId`로 조회하며 정규화 결과가 기존 값과 같으면 save와 updatedAt 변경 없이 기존 응답을 반환하는 no-op 처리다.

### MemberController 코드 분석

- 클래스 기본 경로는 `/api/members`이며 Controller는 JSON 구조를 각 Member 요청 DTO에 맡기고 업무 처리를 `MemberService`에 위임한다.
- 회원가입만 `ResponseEntity.status(CREATED)`로 201을 명시하고 본인 조회·이름·이메일 변경은 반환 객체를 통해 200으로 응답한다.
- 본인 식별값은 `@RequestAttribute(name = "verifiedMemberId", required = false)`로 받는다. Controller가 인증을 수행하는 것이 아니며 후속 보안 계층이 검증한 값을 제공해야 한다.
- 비밀번호 변경 Service 메서드는 존재하지만 Controller 매핑은 없다. 세션 무효화 연동 없이 비밀번호 변경 API를 먼저 노출하지 않기 위한 의도적 제한이다.
- PATCH는 DTO 변환이 Service 호출보다 먼저이므로 요청 본문 오류가 있으면 인증 속성 누락보다 400이 우선할 수 있다.

### MemberServiceOracleIntegrationTests 코드 분석

- `@DynamicPropertySource`는 테스트 URL과 사용자를 `HEARINGHEALTHCARE_TEST`·FREEPDB1로 고정하고 비밀번호 환경변수 누락 시 Context 생성 전에 중단한다.
- `@BeforeEach`는 실제 사용자·CURRENT_SCHEMA·PDB와 기존 회원 ID를 확인한다. `@AfterEach`는 실행 prefix 회원만 삭제하고 기존 ID 집합 및 잔존 0건을 검증한다.
- `TransactionTemplate`의 `REQUIRES_NEW`로 commit·rollback·독립 재조회와 잠금 경쟁을 분리한다. 제한 시간과 latch 종료 조건으로 대기 테스트의 무한 정지를 방지한다.
- 실제 UNIQUE 테스트는 Service 사전 검사 경로와 Repository `saveAndFlush()`가 Oracle 제약에서 실패하는 경로를 분리한다.
- 테스트 성공은 Member 기본 Service/Oracle 계약의 근거이며 실제 HTTP 인증·세션 검증의 근거로 사용하지 않는다.
- `changePassword`: 현재 비밀번호와 새 비밀번호 동일 여부를 해시 문자열이 아니라 `matches()`로 판단한다. 동일한 새 비밀번호는 no-op 반환이 아니라 `INVALID_VALUE` 검증 오류로 거부한다.
- 실제 이름·email 변경 테스트는 stateful mock의 setter 결과, save 인자 및 MemberResponse를 함께 확인하고 updatedAt 변경도 검증한다. 비밀번호 실패 경로는 해시·시간·저장 모두 변경되지 않음을 확인한다.
- 보조 메서드는 ASCII 소문자화, 승인 문자 범위, email 구간, surrogate, 코드 포인트 수, Unicode 공백 25개를 각각 담당한다.
- 시간은 ProductService와 동일하게 Asia/Seoul 및 마이크로초 정밀도를 적용한다.
