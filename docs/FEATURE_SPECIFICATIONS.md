# 기능 구현 명세

## 8단계 비지도학습 구현

- `POST /api/ml/analyses`: HEARING_CHANGE_PATTERN(hearing_test_id 문자열·ear_side), USER_ENVIRONMENT_ANALYSIS(reference_date), ABNORMAL_USAGE_PATTERN(target_date 완료일). 이전 검사 30~180일 같은 귀 AIR/MEASURED 4주파수, 환경 30일 21관측일·60분·80% 확인 비율, 개인 기준 30일 21관측일 및 target 제외. 회원 소유 기기 사용 기록의 합집합과 6시간 시간대별 비율/세션 차이를 계산한다. 원본 근거·Feature 스냅샷을 보존한다.
- KMeans 결과 cluster_id·cluster_summary, IsolationForest is_anomaly. UNSUPERVISED/MEMBER_RECORD 교육용 분석 결과만 저장하며 3종 모두 추천 생성 없음. React `/ml/hearing-pattern`, `/ml/user-environment`, `/ml/abnormal-usage` 요청/표시 구현. 실제 Oracle 신규 3종과 기존 소음 모델 교차 분석·추천 미생성·조회/중복·권한·rollback PASS(2026-12-23).

## 7단계 지도학습

- USER POST /api/ml/analyses, 소음 환경(usage_log_id 또는 noise_level_db), 청력 변화(hearing_test_id/ear_side/frequency_hz), 설정 추천(hearing_aid_id/hearing_test_id/environment_code), 이상 감지(hearing_aid_id/status_log_id). 분석 객체 201, 동일 결과 200, 7단계 당시 8단계 분석 미구현(이후 8단계 완료).
- Spring의 Feature 1/5/9/4, 기존 조회 서비스 및 원본 검증. 이전 기도 MEASURED 검사 30~180일, 네 주파수와 동일 귀, 현재 교육용 설정 0~4/0~2, 동일 기기 24시간 [기준-24h, 기준) 오류 기록의 시각·코드 중복 제거. 관측 경계 기록 및 기간 내 기록이 필요하며 연속 관측을 보증하지 않는다. 미검증 LAeq,60s 소음 기록 거절, 직접 입력은 교육용 60초 소음값.
- 분석/추천에 Feature 스키마 2.0.0, 데이터셋 20261223.001, 모델 버전, source_records와 교육용 결과 저장. RECOMMENDATIONS는 설정 추천만 생성하고 현재 설정 유지. 분석·추천 읽기 AI에는 교육용 표시/경고 유지.
- React /ml/noise-environment, /ml/hearing-change, /ml/setting-recommendation, /ml/device-anomaly 및 기존 결과/추천 화면 연동. 실제 Oracle HTTP 1/1로 4종 분석 결과·설정 추천 저장 및 중복 반환/rollback을 확인했다. 실제 React 브라우저 fixture와 실제 Vite/Oracle HTTP 검증을 구분한다.

## 6단계 AI Agent

- USER 전용 `POST /api/ai/chat`은 JSON `question` 1~1,000 Unicode 코드 포인트(공백만 금지), 응답 `answer` 최대 2,000자. 기존 검증 세션 ID 및 CSRF로 보호한다.
- Spring이 내부 /internal/ai/action (request_id, question, 명시 ID가 있으면 서버 검증 target_id/target_kind → request_id, actions) 및 /internal/ai/answer (request_id, action, data → request_id, answer)를 순서대로 호출한다. 기존 읽기 서비스 9종을 허용하고, ID는 문자열 Long 범위, 기간 양쪽/시작<종료, 분석 유형 7개를 강제한다.
- 결과 없음과 선택 없음은 안내로 정상 처리하고, 20건/8,192바이트 또는 컨텍스트 제한을 넘으면 범위 축소 안내. 2026-12-23 최신 승인: 설정·사용·상태 기록 및 청력검사 결과의 대상 ID가 생략되면 Spring에서 검증 회원의 후보를 조회하여 0개는 기록 없음, 1개는 자동 선택, 2개 이상은 ID 선택 안내를 반환한다. 명시 ID는 존재·소유권을 확인하고 실패 시 404로 차단하며 자동 선택하지 않는다. 사용자 질문의 명시 ID와 모델 ID 불일치·임의 생성은 502, 명시 ID 형식 오류는 400. 피드백 및 추천의 선택적 기기 필터 생략은 기존 전체 본인 기록 의미를 유지한다.
- React /ai는 USER만 접근하며 질문 중 입력·중복 제출을 차단하고 한국어 답변을 일반 텍스트로 표시한다. 실제 Oracle HTTP 1/1에서 9개 Service 호출 및 기기/검사 대상 선택 정책 PASS. 기존 실제 React 브라우저 fixture 검증과 구분한다.

## 5단계 로그인·인증·권한

- `GET /api/auth/csrf`는 서버 세션의 csrf_token, `GET /api/auth/session`은 authenticated와 인증 시 회원 ID·로그인 ID·이름·ROLE을 반환한다. `POST /api/auth/login`은 login_id/password, 성공 시 세션 ID 회전 및 200 세션 객체, `POST /api/auth/logout`은 204와 해당 세션 폐기다.
- `PATCH /api/members/me/password`는 current_password, new_password, new_password_confirm을 받아 성공 204 후 모든 기존 인증 세션을 폐기한다. `DELETE /api/members/me`도 기존 확정 뮤테이션 commit 후 모든 세션을 폐기한다.
- 공개 상품 조회에서 ACTIVE만 반환하고 검증된 ADMIN에 한해 기존 GET에서 ACTIVE/INACTIVE 전체 조회를 제공한다. 공개 콘텐츠, USER 본인 및 ADMIN 쓰기 경로는 실제 Spring Security 체인과 Service에서 각각 검증한다.
- React 로그인/로그아웃, 세션 확인, 비밀번호 변경, 회원 탈퇴 상태 및 요청마다 CSRF 발급 헤더 연동을 구현했다. 실제 브라우저 fixture 및 Vite/Oracle HTTP 최종 검증 3/3 PASS를 확인했다.

## 4-17 React CRUD 화면

- 공통: 홈, 가입, 공개 상품/공지/FAQ/회사 소개 조회, 서버 세션 확인 기반 회원·관리자 화면 보호, 로딩/빈 목록/오류/확인 및 변경 후 목록·상세 재조회.
- USER: 회원정보 이름·이메일과 탈퇴, 개인 보청기 및 중첩 설정/사용/상태, 청력검사/결과, 피드백, 문의·답변 조회, 분석 이력·삭제 및 추천 조회. ADMIN: 공지·FAQ·회사 소개/상품 관리, 문의 답변 및 특정 상태 검증·정정. 기존 Product GET의 ACTIVE 전용 범위는 2026-12-23 사용자 승인으로 5단계에서 관리자 전체 상태 조회를 보강한다.
- 청력검사 화면의 [포낙 공식 온라인 청력 검사](https://www.phonak.com/ko-kr/온라인-청력-검사)는 외부 링크 안내 및 사용자 직접 결과 등록 방식이다. 분석·추천 화면에 교육용 결과 여부와 의료 진단/자동 적용 제외 안내를 표시한다.
- 기존 로그인/비밀번호 변경 HTTP 및 AI·ML 실행은 각각 5단계와 후속 실행 단계에서 구현한다. 실제 공개 HTTP 및 인증 연동 검증은 5단계로 이관했다.

## 4-16 회원 탈퇴

- `DELETE /api/members/me`: 서버에서 확인된 회원 ID의 USER 본인만 탈퇴한다. 요청 본문과 대상 ID 입력은 없으며 별도 비밀번호 확인 입력도 없다. 미인증/회원 미존재 401, 관리자 403, 불필요한 요청 입력 400, 참조 충돌 409, 성공은 물리 삭제 commit 후 빈 204 응답이다. 인증 세션 폐기는 5단계에서 연동한다.
- 삭제 순서는 RECOMMENDATIONS → ML_ANALYSIS_RESULTS → USER_FEEDBACKS → HEARING_AID_USAGE_LOGS → HEARING_AID_STATUS_LOGS → HEARING_AID_SETTINGS → HEARING_AIDS → HEARING_TEST_RESULTS → HEARING_TESTS → INQUIRY_ANSWERS → INQUIRIES → MEMBERS이다. 문의 답변은 문의의 소유권을 기준으로 삭제하며 기기가 없는 본인 분석도 포함한다.
- PRODUCTS, NOTICES, FAQS, COMPANY_INFO 및 타 회원 데이터는 보존한다. 타 회원·공용 데이터의 비정상 참조가 삭제를 제한하면 전체 transaction을 rollback한다. 비DB 39/39 및 실제 Oracle 5/5 PASS로 필수 검증을 완료했다.

## 4-11~4-15 공지·문의·분석 결과 관리

- `/api/notices`, `/api/faqs`, `/api/company-info`: 목록·상세 공개 PUBLISHED 및 ADMIN 전체 상태, ADMIN 등록·수정·삭제. Notice 생성일 내림차순/ID 동률 내림차순, FAQ·회사 소개 DISPLAY_ORDER 및 ID 오름차순, 기본 PUBLISHED·정렬값 0, 회사 소개 복수 레코드. 작성자 서버 지정·불변, 필수 필드 NULL 금지, 동일값 PATCH no-op.
- `/api/inquiries`: USER 본인 목록·상세·등록, WAITING에서만 수정·삭제. ADMIN 전체 문의 조회만 허용. `/api/inquiries/{inquiry_id}/answer` 본인/ADMIN 조회, ADMIN POST/PATCH/DELETE, 단일 답변 및 WAITING↔ANSWERED 상태 원자 변경. USER 답변 조회에서 관리자 작성자 ID 값 미노출.
- `/api/ml/analyses`: USER 본인 GET 목록(선택 analysis_type)·상세·DELETE. JSON CLOB을 JSON 객체로 반환, 모델 버전·출처·스냅샷 유지, 내부 중복키 미노출, 관련 추천 먼저 삭제. `/api/recommendations`: USER 본인 GET 목록(선택 hearing_aid_id)·상세만 제공하며 분석/기기/설정 소속 대조. 생성·수정·단독 삭제 및 ML 실행 API 제외.

## 4-6~4-10 보청기·청력 관련 CRUD

- 보청기 설정: 본인 보청기 중첩 API 6개(목록·현재·단건·등록·수정·삭제), 0~100/scale 2, 최신 정렬, 사용/피드백/추천 참조 시 수정·삭제 차단.
- 사용 기록: 본인 보청기 중첩 CRUD 5개, 종료>시작·미래 금지·동일 기기 기간 겹침 금지, 동일 기기의 설정만 허용, 피드백 참조 삭제 차단.
- 상태 기록: USER CRUD 5개와 ADMIN 검증·정정 2개. 검증 후 USER 수정 차단, 관리자 정정 시 검증 추적값을 원자적으로 초기화한다.
- 청력검사/결과: 부모 CRUD 5개와 결과 CRUD 5개. AIR/BONE 주파수 집합, MEASURED/NO_RESPONSE 임계값 계약, 4열 UNIQUE, 부모 삭제 시 결과 선삭제를 적용한다.
- 사용자 피드백: CRUD 5개, 만족도 1~5, 설정·사용 기록은 동일 보청기 소속만 허용하며 `hearing_aid_id`는 PATCH에서 변경할 수 없다.
- 공통: `verifiedMemberId`만 신뢰하고 실제 Member USER 역할·소유권을 Service에서 검증한다. DATA_SOURCE는 서버가 MANUAL로 지정한다.

## HearingAid 본인 CRUD (4-5-2)

- API는 목록·상세·등록·수정·삭제 5개이며 서버의 `verifiedMemberId`와 실제 USER 본인 소유권만 신뢰한다.
- 상품 선택은 `product_id`만, 직접 입력은 `manufacturer`·`model_name`만 사용한다. PATCH는 생략·null·값과 두 방식 전환을 구분한다.
- 신규 선택·상품 변경은 ACTIVE Product 잠금 후 허용한다. 기존 비활성 Product의 조회·다른 필드 수정은 허용한다.
- 정렬은 `created_at DESC, hearing_aid_id DESC`, 구매일은 Asia/Seoul 오늘까지, no-op PATCH는 save·updatedAt 변경 없음이다.
- 하위 참조 6종이 있으면 삭제를 409로 거부한다. 구현·비DB·실제 Oracle 5/5 검증이 PASS했다.

## 1. 목적 및 작성 기준

승인된 계약과 실제 구현 상태를 구분하며 신규 API를 임의 확정하지 않는다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

초기 양식만 구성됨. 과거 이력 및 실제 작업 기록은 아직 입력하지 않았다.

## 3. 표준 기록 양식

아래 양식을 복사하여 실제 근거가 확인된 항목을 작성한다. 이 양식 자체는 실제 기록이 아니다.

### [기록 제목]

- **기능 ID 및 이름:**
- **개발 단계:**
- **목적 및 사용자:**
- **승인된 요구사항:**
- **API 경로·메서드:**
- **요청·응답 및 오류 계약:**
- **업무 로직:**
- **권한·소유권:**
- **DB 및 트랜잭션:**
- **관련 파일:**
- **완료 조건:**
- **실제 구현·검증 상태:**
- **제외 범위:**

### Member DTO JSON 입력 계약

- **기능 ID 및 이름:** MEMBER-DTO-001 / Member 요청·응답 DTO
- **개발 단계:** 4-4-4
- **목적 및 사용자:** 회원가입 및 본인정보 변경 API에 전달될 JSON 구조를 엄격하게 구분
- **승인된 요구사항:** Member 접두사 DTO, snake_case JSON, 필수값·null·자료형·허용 필드 검증, 비밀번호 원본 보존
- **요청·응답 및 오류 계약:** 객체가 아니면 `INVALID_DATA_TYPE`, 필수 필드 누락·null·미허용 필드는 `INVALID_REQUEST`; 응답은 승인된 7개 필드만 직렬화
- **업무 로직:** DTO는 구조만 검증하며 trim·소문자화·길이·중복·해시·비밀번호 일치 검사는 수행하지 않음
- **관련 파일:** Member 요청 DTO 4개, `MemberResponse.java`, `MemberDtoValidationTests.java`
- **완료 조건:** 전용 테스트와 비접속 빌드 성공
- **실제 구현·검증 상태:** DTO 전용 테스트 8/8 PASS, Service·Oracle·HTTP NOT TESTED
- **제외 범위:** Member Service·Controller·Repository·인증·세션·DB 변경

### MemberService 업무 계약

- **기능 ID 및 이름:** MEMBER-SERVICE-001 / 회원 생성·본인정보 관리
- **개발 단계:** 4-4-5
- **업무 로직:** login/email 정규화, 이름·이메일 승인 문자, 비밀번호 15~128 코드 포인트와 전체 Unicode 공백 거부, 중복 검사, Argon2id, USER 역할 및 timestamp
- **권한·소유권:** 서버 검증 Long ID, USER/ADMIN만 허용, 수정은 pessimistic lock 조회
- **요청·응답 및 오류 계약:** INVALID_VALUE, UNAUTHENTICATED, INVALID_CREDENTIALS, FORBIDDEN, DUPLICATE_LOGIN_ID, DUPLICATE_EMAIL

### MemberController HTTP 계약

- **개발 단계:** 4-4-6
- `POST /api/members`: JSON을 `MemberCreateRequest`로 검증·변환하고 회원가입 성공 시 201과 `MemberResponse`를 반환한다.
- `GET /api/members/me`: 서버가 검증해 요청 속성으로 전달한 `verifiedMemberId`를 `MemberService.getMe()`에 전달한다.
- `PATCH /api/members/me`: `MemberPatchRequest`로 이름 변경 요청을 검증하고 200을 반환한다.
- `PATCH /api/members/me/email`: `MemberEmailPatchRequest`로 이메일 변경 요청을 검증하고 200을 반환한다.
- 클라이언트 JSON의 `member_id`와 `role`은 인증정보로 사용하지 않는다.
- 비밀번호 변경 HTTP 매핑은 변경 후 세션 무효화 연동 전까지 노출하지 않는다.
- 현재 검증은 standalone MockMvc와 mock Service 범위이며 실제 인증 필터·세션·CSRF·Oracle 계약 검증은 후속 단계다.

### Member 기본 CRUD Oracle 검증 계약

- **개발 단계:** 4-4-7
- 실제 `MemberService`와 테스트 전용 Oracle을 사용하여 회원 생성·본인 조회·이름·이메일·내부 비밀번호 변경을 검증한다.
- commit 후 독립 트랜잭션 재조회와 예외 rollback을 구분하고, 수정은 `PESSIMISTIC_WRITE` 잠금 대기·해제까지 확인한다.
- Service 중복 사전 검사와 DB UNIQUE 최종 방어를 구분한다. 동시 중복 실패를 HTTP 409로 변환하는 계약은 아직 포함하지 않는다.
- 각 테스트는 기존 회원 ID를 보존하고 자신이 생성한 실행 prefix fixture만 정리한다.
- 회원 탈퇴와 실제 인증·세션·CSRF는 각각 4-16과 5단계 범위다.
- **실제 구현·검증 상태:** mock Service 테스트 14/14 및 DTO 회귀 8/8 PASS
- **제외 범위:** Controller, 실제 Oracle, HTTP, 세션·CSRF, 회원 탈퇴, 동시 UNIQUE 충돌의 정확한 409 변환
