# 어노테이션 학습

## 7단계 어노테이션 활용

- 기존 @Transactional(readOnly=true) 입력 조립 및 커밋 결과 조회, @Transactional 저장, @Service/@Component, @PostMapping, 기존 @MockitoSpyBean으로 실제 분석/추천/외부 호출 관찰 및 rollback 시험을 구성했다. FastAPI @router.post/@router.get 재사용. 신규 Java 어노테이션 없음. 실제 Oracle 시험에서 @MockitoSpyBean 실제 FastApiClient/분석·추천 Service 호출 및 추천 저장 예외 주입을 검증했다. 신규 어노테이션 추가 없음. 상세 학습은 개발 후 진행한다.

## 6단계 신규 활용

- `@MockitoSpyBean` (AiAgentOracleHttpIntegrationTests의 8개 실제 읽기 Service 필드): 실제 Bean 동작을 유지하며 호출을 관찰하여 Action별 실제 서비스 호출을 확인할 수 있게 한다. 테스트에서 verify(service).list(...) 등으로 검증한다. 최종 실제 Oracle HTTP에서 8개 spy Bean으로 9개 Action 실제 Service 호출을 검증했다. 프로젝트 개발 완료 후 학습 필요.
- FastAPI `@router.post`, `@router.get` (python/ai_agent/routes.py): HTTP 경로와 요청 모델을 연결하는 Python 데코레이터. 실제 FastAPI HTTP 검증 수행. 학습 필요.

## 5단계 신규 활용

- `@ConditionalOnWebApplication` (WebSecurityConfig.securityFilterChain): Servlet 웹 컨텍스트에서만 실제 보안 필터 체인을 생성한다.
- `@JsonInclude` (SessionResponse): 비인증 응답에 선택적 회원 필드를 포함하지 않도록 null 값을 생략한다.
- `@WebMvcTest`, `@MockitoBean` (AuthSecurityMvcTests): 실제 MVC/보안 필터 테스트와 외부 업무/저장소 모의 의존성을 구성한다.
- `@EnableAutoConfiguration`, `@Profile`, `@ActiveProfiles`, `@EnabledIfEnvironmentVariable`, `@DirtiesContext` (AuthBrowserFixtureTests): 별도의 테스트 전용 웹 컨텍스트를 실제 실행하며 명시적 실행 조건과 포트 정리를 적용한다. 상세 학습은 개발 완료 후 진행한다.

## 4-11~4-15 추가 활용 — `@RequestParam`

- `MlAnalysisController.list`의 `analysis_type`과 `RecommendationController.list`의 `hearing_aid_id`는 `@RequestParam(name=..., required=false)`를 적용했다. Spring MVC의 선택적 URL query parameter를 메서드 인자로 전달한다. 분석 유형은 Service 허용 목록, 기기 ID는 JsonInputValidator 및 Service 소유권으로 검증한다. 실제 MockMvc 요청 테스트 PASS. 학습 상태: 학습 필요(개발 종료 후 상세 분석).

## 1. 목적 및 작성 기준

개발 중 사용한 어노테이션을 기록하고 개발 종료 후 학습용 PDF의 근거로 활용한다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

현재 문서는 어노테이션 학습 기록의 표준 양식을 관리한다.

실제 개발 과정에서 사용한 어노테이션과 검증 결과는 다음 문서에 기록되어 있다.

- PROGRESS.md 제7장: Entity 및 Repository 구현 단계의 어노테이션 사용 기록
- PROGRESS.md 제10.4절: 테스트 관련 어노테이션
- PROGRESS.md 제13.3절: 공통 오류 응답 관련 어노테이션
- PROGRESS.md 제14.3절: JacksonConfig 관련 어노테이션
- PROGRESS.md 제18.3절: SecurityConfig 관련 어노테이션
- PROGRESS.md 제20.3절: 4-2 공통 처리 어노테이션
- PROGRESS.md 제21.3절: Product CRUD 관련 어노테이션
- CODE_ANALYSIS.md: 실제 SecurityConfig 어노테이션의 의미와 동작 분석

개발 과정에서 확인된 실제 사용 내역을 기준으로 후속 학습 기록을 작성한다.

사용자가 직접 학습하고 이해도를 확인하기 전까지 학습 완료로 처리하지 않는다.

전체 어노테이션 학습용 PDF는 개발 완료 후 작성한다.

## 3. 표준 기록 양식

아래 양식을 복사하여 실제 근거가 확인된 항목을 작성한다. 이 양식 자체는 실제 기록이 아니다.

### [기록 제목]

- **어노테이션 이름:**
- **사용 위치:**
- **의미:**
- **사용 이유:**
- **동작 원리:**
- **코드 예시:**
- **학습 상태:**

### Member Oracle fixture 준비·복구

- **어노테이션 이름:** `@BeforeEach`, `@AfterEach`
- **사용 위치:** `MemberServiceOracleIntegrationTests.captureExistingMembers()`, `removeOnlyThisRunFixturesAndVerifyExistingMembers()`
- **의미:** 각 테스트 메서드 실행 전과 실행 후에 지정 메서드를 호출하는 JUnit Jupiter lifecycle 어노테이션
- **사용 이유:** 테스트마다 실제 Oracle 접속 보호와 기존 회원 ID 기준을 확인하고, 성공·실패 여부와 관계없이 실행 prefix fixture를 정리한 뒤 원상복구를 검증하기 위해 사용
- **동작 원리:** Spring Test가 준비한 테스트 인스턴스에서 JUnit이 각 `@Test` 전후에 lifecycle 메서드를 실행한다. `@AfterEach` assertion 실패도 해당 테스트 실패로 반영된다.
- **코드 예시:** `@BeforeEach void captureExistingMembers()`, `@AfterEach void removeOnlyThisRunFixturesAndVerifyExistingMembers()`
- **학습 상태:** 학습 필요
