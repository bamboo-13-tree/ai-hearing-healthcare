# 테스트 및 검증

## 11단계 최종 빌드/배포 검증 (2026-12-23)

### 실제 최종 배포 검증 (2026-12-23 16:41 KST)

| 검증 | 근거 | 결과 |
|---|---|---|
| WAR 배포 | 외부 Tomcat 11.0.25, ROOT.war SHA 일치, deploy 14.311초/Spring 시작 9.198초 | PASS |
| 실제 React 렌더링 | 8088 홈·상품 목록(0건)·로그인 및 상품/로그인 페이지 새로고침, Vite 미기동 | PASS |
| 실제 WAR HTTP | XML 1/1, 실패·오류·건너뜀 0, suite 44.665초/메서드 44.489초, Gradle 53초 | PASS |
| 정적 및 SPA | HTML·JS/CSS HTTP 200, 허용 5경로 index와 동일, 미존재 asset 404/미등록 UI 401 | PASS |
| 인증 및 CRUD | CSRF 누락 403, 미인증 401, signup/login/세션 ID 회전·HttpOnly, 보청기 등록·조회·수정, 일반 회원 관리자 POST 403 | PASS |
| 실제 FastAPI·ML·AI | 소음 분류 201/결과 재조회·중복 200 동일 ID, 실제 Ollama 한국어와 fixture 내용 포함, logout/재로그인/탈퇴 | PASS |
| Oracle 안전·복구 | HEARINGHEALTHCARE_TEST/FREEPDB1 및 동결 구조 검사, fixture 회원 삭제, 16테이블 전후 row count 0 및 SHA 일치 | PASS |
| 정상 전체 종료 | shutdown 포트 명령 수신, HikariCP shutdown completed, HTTP stop/destroy 및 해당 프로세스와 포트 종료 | PASS |
| JDBC hot redeploy ThreadLocal 정리 | 외부 Tomcat 종료 SEVERE 3건, 실제 JVM 종료 완료, 재배포 시 영향/근본 해결 미검증 | NOT TESTED(부분 해결 ERR-084) |

- 실제 Oracle Hikari 연결/DB version 23.26.2, 외부 ROOT.war의 ojdbc17 23.26.3.0.0 및 외부 공유 lib ojdbc11 23.9.0.25.07을 확인했다. 런타임에 선택된 JDBC 세부 버전 자체를 직접 계측하지 않았다. 기존 JDBC/버전 및 배포 정책 임의 변경 없음. 전체 schema baseline이 빈 상태였으므로 nonempty 기존 데이터 복구 검증 범위는 이전 9~10 단계 중간 hash 검증으로 구분한다. 실제 HTTPS / java -jar 별도 시작 / 동일 JVM 재배포 및 신규 PC 설치는 NOT TESTED. 실제 WAR ML/AI 측정값 PERFORMANCE.md 참조.

- 실제 Gradle `reactBuild bootWar war` BUILD SUCCESSFUL in 35s, Vite 455ms·94모듈·index.html/CSS/JS 생성, `compileTestJava build -x test` 31초 성공. 주 Boot WAR 및 plain WAR 내부 세 정적 파일 byte 비교 PASS, Boot manifest WarLauncher/Start-Class 및 JDBC 23.26.3.0.0, Tomcat 11.0.27 provided libs 확인. 외부 설치 Tomcat 11.0.25 확인.
- 별도 실제 Java 회귀 test BUILD SUCCESSFUL in 38s: AuthSecurityMvcTests 9, MemberControllerTests 13, RemainingCrudControllerTests 6, SupervisedMlTests 6, UnsupervisedMlTests 3 = 37/37 PASS, 실패/오류/건너뜀 0. 추가 SPA 테스트는 5 UI route index.html forwarding, 미승인 API/경로 401, 미존재 asset 404 확인. React 계약 11/11(333.625ms), Python 15/15(2.540s), pip check PASS. 7개 모델 및 CSV hash 일치.
- 외부 실제 `PackagedWarHttpIntegrationTests` 컴파일/Powershell parse PASS. 당시 Oracle 실제 실행 및 React 화면/정적 리소스 외부 제공, 실제 회원가입·로그인/세션 회전/CSRF/CRUD/AI·ML 및 16개 테이블 SHA 복구, Tomcat 종료 검증은 사용자 비밀번호 입력 전 BLOCKED였으며 위 실제 외부 배포 실행으로 해제했다. 기존 1~10단계 실제 결과는 유지한다.

## 9~10단계 전체 시스템 최종 검증 결과 (2026-12-23)

### 실제 최종 통합 실행 (2026-12-23 13:24 KST)

| 필수 검증 | 실제 근거 | 상태 |
|---|---|---|
| 최종 XML | tests=1, failures/errors/skipped=0, suite 263.825초/메서드 256.005초, Gradle daemon 동일 실행 BUILD SUCCESSFUL in 4m 33s | PASS |
| 실제 React E2E | 회원가입/로그인, 보청기·설정/사용기록, 설정 추천·생활환경 분석 결과 및 추천 조회, AI 한국어 답변, 정보/이메일/비밀번호 변경/재로그인·로그아웃, 관리자 상품 생성, 시험 회원 탈퇴 | PASS |
| 7종 분석 연동 | 2개 실제 브라우저, 5개 Vite Java HTTP 실제 POST 201, DB 7건·추천 1건·동일 요청 200/같은 ID·FastAPI 재호출 없음 | PASS |
| 보안 | 타 회원 분석 조회 404 7건·AI 중 추가 ML 429·일반 회원 상품 등록 403·비밀번호 변경/탈퇴 후 기존 인증 401·실제 브라우저 게스트 메뉴 | PASS |
| AI 실제 데이터 기반 답변/읽기 전용 | 한국어 설정 2/1 답변, single 대상 자동 선택, SQL 삭제 요구 차단/16개 hash+count 동일 | PASS |
| Oracle 구조 | 테스트 전 스키마/PDB·16테이블/152컬럼 및 각 동결 제약조건/DEFAULT/IDENTITY/View 수 assertion | PASS |
| 실제 독립 UNIQUE | Oracle ORA-00001 명명 제약 3개 각각 확인: ANALYSIS_KEY, RECOMMENDATIONS.ANALYSIS_ID, RECOMMENDATION_KEY | PASS |
| 트랜잭션 & 데이터 보존 | UNIQUE rollback/AI 읽기 전용/cleanup 각각 16개 테이블 SHA 및 count 일치. 51개 생성 fixture ID 및 3개 로그인 미존재. 최초 16개 테이블 각 0건 | PASS |
| 통합 자원·HTTP 시간 | 실제 60개 표본, HTTP·7종 모델·AI 연동 시간 직접 로그 확인 | PASS |
| 실제 HTTPS 배포/운영 Ollama 강제 취소 및 시스템 재기동 복구, 개별 모델 교체 순간 메모리 | 실제 미수행 또는 표본 해상도 제한 | NOT TESTED |

- 실제 새 실행은 단계별 1~8단계 테스트 근거와 합산한다. 7종 모두 동일 사용자 흐름에서 저장했고 해당 추천 외 추천 생성 없음. UNIQUE 추천키 충돌은 새 분석 row를 저장한 독립 트랜잭션에서 충돌시켜 전체 rollback 확인. 기존 전체 테이블 값은 raw 출력 없이 SHA 비교하였다. AI SQL 요청 전후에도 실제 nonempty 50행의 데이터 보존 확인. 테스트 완료 후 `RESTORE_PASS / fixture_ids=51`, XML 및 정리 로그에서 16개 모두 0건 복원. 초기 baseline이 비어 있음은 기존 실데이터 보존 검증의 범위를 제한한다. 테스트 스키마 유지.
- 사용자 PowerShell 콘솔의 exit code 직접 관측은 없으나 최신 XML 1/1 PASS와 실제 동일 Gradle daemon 로그 `BUILD SUCCESSFUL in 4m 33s` 확인. 테스트가 종료된 후 포트 0·Vite lock 0 및 Codex 환경변수 부재. 새 테스트/빌드 재실행 필요 없음. COMMIT-025 필요.

| 기능/검증 | 근거 | 상태 |
|---|---|---|
| 회원 가입·정보·이메일·비밀번호·탈퇴, 상품 및 관련 CRUD | 4~5단계 확정 실제 Oracle/HTTP·회귀 및 복구 기록 | PASS(기존 증거 유지) |
| 공지·FAQ·회사 소개·문의·답변 관리 | 4-11~4-15 및 5단계 실제 테스트 | PASS(기존) |
| AI 9개 Action·권한·자동 선택·데이터 없음·삭제 요청 차단 | 6단계 실제 Oracle HTTP, 7~8단계 분석/추천 조회 | PASS(기존) |
| 지도/비지도학습 7종 | 7~8단계 실제 학습·Oracle 및 FastAPI 7/7, 모델/CSV metadata 해시 7/7 재검사 | PASS |
| 실제 Java 영향 회귀 | AiAgentServiceTests 14, AuthSecurityMvcTests 8, SupervisedMlTests 6, UnsupervisedMlTests 3, RemainingCrudControllerTests 6, FinalTransportTests 연결 거부 1. 총 38/38, failure/error/skipped=0, Gradle 40초 | PASS |
| Python AI/ML 회귀 | 15/15, 2.313초 | PASS |
| 실제 HTTP 장애 시험 | 연결 거부 503/안전 반환, 독립 FastAPI 시험용 endpoint 실제 130초 타임아웃 후 FINISHED/504·재요청, 실제 Thread.interrupt 및 보수적 슬롯 유지·새 게이트 재요청. 2/2, XML 134.526초, Gradle 2m46s | PASS(실제 loopback 시험용 서버; 실제 Ollama 강제 취소 아님) |
| React/Gradle 빌드 | npm run build 559ms; compileTestJava build -x test 28초 성공 | PASS |
| 실제 Oracle 최종 E2E·7종 교차·독립 UNIQUE·rollback·16개 전체 행 해시 | FinalSystemOracleIntegrationTests 작성 및 컴파일 PASS; 최초 사용자 비밀번호 필요, 위 실제 실행에서 해제 | PASS |
| 통합 HTTP 시간·RAM/VRAM | 신규 측정기 실제 샘플 후 위 통합 실행 60행 및 시간 로그 확인 | PASS |
| HTTPS 실제 배포·Ollama 실제 강제 취소·서버 재시작 복구 | 기존 HTTPS Secure 컨테이너 조건 확인 이력, 실제 실행 없음 | NOT TESTED |

- 신규 실제 Oracle assertion 계획: DML 전에 실제 USER/CURRENT_SCHEMA/PDB와 동결된 16테이블·152컬럼·PK/FK/CHECK/UNIQUE/NOT NULL/DEFAULT/IDENTITY/View 확인. 브라우저 생성 회원·보청기·설정/사용 기록을 독립 Repository 확인하고 이후 테스트 전용 HTTP로 추가 원본 준비, 브라우저 2개 분석·추천·AI, 나머지 5개 실제 HTTP 분석·동일 ID 200 및 재추론 미호출, 실제 ORA-00001 분석키/추천 분석ID/추천키 세 제약 충돌, 독립 rollback 후 전체 count/hash, SQL 삭제 요구 전후 데이터 해시, 회원 프로필·비밀번호 변경/기존 세션 무효화, 관리자 상품 생성, 브라우저 탈퇴와 fixture 정리. 전체 비교 해시는 메모리 계산 후 일치 여부와 count만 기록. 최초 계획이며 위 실제 XML/브라우저 상태와 대조 완료.

## 8단계 비지도학습 개발 검증 (2026-12-23)

### 실제 Oracle HTTP 최종 검증 (2026-12-23 11:54 KST)

- 사용자 실행 `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.UnsupervisedMlOracleHttpIntegrationTests"`, FASTAPI_READY/VITE_READY/PASSWORD_ENV_CHECK=PASS, BUILD SUCCESSFUL in 1m 56s, TEST_EXIT_CODE=0. 최신 XML/HTML 11:54:42 KST, tests=1, failures=0, errors=0, skipped=0, suite 107.792초, `actualThreeModelsOracleViteSecurityAndRollback()` 100.674초 PASS.
- 실제 Spring Boot/Vite/Oracle/FastAPI: 비지도학습 3종 및 기존 지도학습 소음 모델 각 POST 201/독립 조회, 분석키·회원 소유자·learning_type/data_source·교육용 표시·추천 0건 PASS. 실제 Oracle 청력 검사 90일/4000Hz +5, 두 기기의 겹친 사용 기록 포함 평균 60분/QUIET 비율 1, 비정상 사용 분석 +60분·세션 0·오전 -1·오후 +1 및 boolean 결과 확인. 동일 요청 각각 200/동일 ID, FastAPI 미호출, 분석 4건/추천 기존 count 유지.
- 비인증 401, 관리자/CSRF 누락 403, 타 회원 검사/분석 조회 404, 타 회원 자신의 데이터 부족 및 비교 검사 부족 422, 미완료 대상일(당일) 400, 잘못된 요청 후 신규 분석 0 PASS. 실제 신규 분석 TransactionTemplate 안에서 저장·조회 후 rollback, 키 미존재 및 16개 count 일치 PASS. 직접 Oracle UNIQUE 경합 재현은 미수행.
- 실제 AI 분석/추천 Action의 Service 호출 및 HTTP 200, AI 실행 중 ML 요청 429 PASS. 선행 실제 FastAPI 7종 HTTP 200 및 Python 공유 cache 교체(단일 `_cached`, 교체 시 제거 및 실제 예측)·ML_BUSY 검증 유지. 이번 Oracle에서는 3종과 소음 모델 교차 실행, 이전 7단계 Oracle 지도학습 4종 PASS와 합산하며 7종을 한 Oracle 실행에서 모두 분석하지 않았다.
- DML 전 USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST·CON_NAME=FREEPDB1·Vite HTML/공개 GET 200 및 16개 count. `@AfterEach`: 생성 USER 탈퇴/ADMIN 삭제, 생성 login 3개 및 ID 44개 미존재, 16개 count 목록 일치 PASS. rollback fixture는 키 미존재로 별도 확인. 전체 테이블 데이터 해시와 개별 행 수 숫자는 미기록/미비교. HikariCP 종료 11:54:41.453 KST. 테스트 스키마 유지.
- 이전 비DB Java 31/31, Python 15/15, 실제 브라우저 fixture 1/1·3종 UI 표시, React/Gradle 빌드 PASS 유지. 실제 Oracle 환경의 React 직접 브라우저 E2E, 개별 Oracle HTTP 응답 시간, 학습/통합 peak RAM·VRAM, 전체 기존 데이터 해시 NOT TESTED. 8단계 완료·COMMIT-024 필요.

| 검증 | 실제 결과 |
|---|---|
| 모델 3개 학습/검증/테스트/재로딩 | 3/3 PASS, 합성 CSV·버전·해시 검증 |
| 신규 Java 비DB | UnsupervisedMlTests 3/3 PASS, XML 0.027초 |
| 영향 회귀 | SupervisedMlTests 6/6, AiAgentServiceTests 14/14, AuthSecurityMvcTests 8/8 PASS. 결합 31/31, failure/error/skipped 0, Gradle 41초 |
| Python | 신규 3/3, 기존 12/12, 총 15/15 PASS(1.959초) |
| FastAPI 실제 HTTP | 전체 7종 200, 모델 실제 로딩 및 예측 |
| React 실제 브라우저 fixture | AuthBrowserFixtureTests.actualBrowserSubmitsThreeUnsupervisedAnalyses 1/1 PASS, XML 43.481초·메서드 38.231초·Gradle 1m 17s, 3개 화면에서 실제 모델 결과 표시 및 로그아웃. DB는 mock 저장소 |
| React 빌드 | Vite 8.4.0, 94 modules, 545ms PASS |
| Oracle 테스트 컴파일 및 최종 빌드 | `compileTestJava build -x test` BUILD SUCCESSFUL in 33s, 최종 테스트 전용 TransactionTemplate 구성 후 `compileTestJava` 30s PASS |

- 실제 단위 assertion: 날짜/ID/형식 차단, 현재/이전 완전한 4주파수 및 45일 간격/역치 delta, 불완전 검사 제외, 일 경계 clip·중복/접촉 시간 합집합·환경 충돌/미확인 제외·시간대·세션 수, 21일 관측·target 기준 제외·사용 분/시간대 delta·소유 기기 데이터 부족 및 정상 cluster/범위 밖 cluster 응답 거부. Python CSV/Feature/metadata/label 제외·군집 선택·cache 교체·잘못된 입력·해시 거부·공유 슬롯 검증.
- Oracle `UnsupervisedMlOracleHttpIntegrationTests.actualThreeModelsOracleViteSecurityAndRollback` 작성 및 컴파일 PASS. 최초 실제 수행 전 BLOCKED였던 assertion 범위(위 실제 결과로 해제): DML 전 USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST, FREEPDB1/16개 테이블 baseline; Vite HTML·공개 조회, USER/ADMIN/미인증/CSRF, 타 회원/날짜/데이터 부족 차단, 3종 분석과 기존 소음 모델의 실제 POST 201/조회·UNSUPERVISED 구분/추천 0·Feature 값/키/중복 200 및 재추론 미호출; TransactionTemplate 내 신규 분석 실제 flush 후 rollback/16개 count, AI 분석·추천 조회와 AI 실행 중 429, 생성 ID와 16개 테이블 count 복구 assertion. 위 실제 실행 결과와 대조 완료. 전체 해시 NOT TESTED, 스키마 유지.

## 7단계 지도학습 실제 Oracle HTTP 최종 검증 (2026-12-23)

- 사용자 실행 `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.SupervisedMlOracleHttpIntegrationTests"`, FASTAPI_READY/VITE_READY/PASSWORD_ENV_CHECK=PASS, BUILD SUCCESSFUL in 2m 27s, TEST_EXIT_CODE=0. 최신 XML 및 HTML 11:22:23 KST, tests=1, failures/errors/skipped=0, suite 138.178초, `actualFourModelsViteOracleAndAiWithAtomicSaveAndDuplicateReuse()` 130.331초 PASS.
- 실제 분석 POST 201 4개 및 독립 Repository/HTTP 조회, 64자리 분석키·소유자·교육용 flag PASS. 소음은 교육용 직접 입력 SYNTHETIC으로 저장, 실제 측정 근거 없는 사용 기록 422. 청력 변화는 이전/현재 역치 30/35 및 간격 90일, 설정 추천은 대상 기기·현재 설정 참조, 이상 감지는 상태 기록 오류 중복 제거 count=1(미래 기록 제외). 청력·설정·이상 감지 원본은 실제 생성 Oracle fixture 조회.
- 추천 1건만 저장, 추천키 및 대상 분석/기기/설정 참조와 기존 볼륨 2 유지 PASS. 동일 4종 요청 각각 200/동일 ID, FastAPI 재추론 미호출, 분석 4건/추천 1건 count 유지 PASS. 추천 saveAndFlush에 DataIntegrityViolationException 주입 시 500, 분석·추천 원자 rollback 및 전후 16개 count 동일 PASS. 실제 Oracle UNIQUE 제약 충돌 자체를 일으키는 독립 경쟁 테스트는 이번에 수행하지 않았다.
- 미인증 401, 관리자 및 CSRF 누락 403, 잘못된 입력 400, 타 회원 원본/분석/추천 404, 분석 자료 부족 422 PASS. 실제 AI Agent 분석/추천 조회 HTTP 200·한국어 답변 및 기존 Service spy 호출, AI 추론 중 추가 ML HTTP 429 PASS.
- guard DML 전 실제 USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST, CON_NAME=FREEPDB1 및 16개 baseline count, Vite HTML/공개 HTTP 검증 PASS. cleanup fixture 회원·상품 prefix 미존재, 생성 ID 23개 미존재, 전체 16개 테이블 count 목록 동일 PASS. 실제 count 개별 숫자는 기록하지 않았고 전체 기존 데이터 해시는 NOT TESTED. HikariCP 정상 종료. 테스트 전용 스키마 유지.
- 기존 Java 고유 43/43, Python 12/12, 실제 FastAPI 모델 4/4, 실제 React 브라우저 fixture 1/1(모의 저장소), React/Gradle 빌드 PASS 유지. 실제 Oracle HTTP는 Java HTTP 클라이언트 경유 Vite/백엔드 연동이며 Oracle 직접 React 브라우저 화면 E2E는 NOT TESTED. 개별 HTTP 시간/통합 peak RAM·VRAM/실제 강제 단절 및 취소 복구도 미측정. 7단계 완료, COMMIT-023 필요.

## 7단계 지도학습 검증 (2026-12-23)

- 실제 모델 학습 4/4, 생성 CSV 400행/모델, 그룹 70/15/15 분리, Joblib 재로딩 4/4 실제 예측. 학습/검증/테스트 성능 및 실행 시간은 PERFORMANCE.md 참조.
- 실제 FastAPI HTTP 4/4 PASS (정확한 모델/Feature 버전의 4종 합성 입력; 각각 예측 결과 출력), AI 실제 추론 RUNNING 중 ML 503 ML_BUSY, AI 완료 200 후 ML 200. Python 테스트 12/12 PASS(신규 4/4, 기존 AI 8/8), cache 단일 모델 교체/재사용, Feature 자료형·범위·미학습 범주, 모델 버전/해시 거절, 공유 실행권 양방향 모의 경쟁.
- Java 결합 회귀 41/41 PASS: SupervisedMlTests 5, RemainingCrudServiceTests 9, RemainingCrudControllerTests 6, AiAgentServiceTests 13, AuthSecurityMvcTests 8 (XML 실패/오류/건너뜀 0), Gradle 41초. 명시 ID/잘못된 Feature·소음 근거 부족, 검사 간격·기준일, 교육용 단계, 오류 시각·코드 중복 제거, 결과 검증 실패 저장 미호출, 신규 POST 201/중복 200·PATCH 차단 및 실제 Security mock 401/403/CSRF PASS.
- 실제 React/Vite/Spring Security/모델 HTTP(모의 저장소) 교육용 소음 62.4 요청→CONVERSATION/score 1 및 결과 표시·로그아웃 PASS (XML AuthBrowserFixtureTests 1/1, 35.895초, Gradle 1m 11s). React 빌드 490ms PASS. 지도학습 Oracle HTTP 테스트 컴파일 PASS.
- 최종 AI 교육용 분석 projection/경고 및 모델 중복/스냅샷 변경 거부 보강 이후 AiAgentServiceTests 14/14, SupervisedMlTests 최종 6/6(XML 1.983초, Gradle 33초) PASS, 기존 Security 8/8, Remaining CRUD Controller/Service 15/15와 합산 고유 43개 PASS. 최종 비접속 build 7초 PASS.
- SupervisedMlOracleHttpIntegrationTests 최초 사용자 실행 대기 단계: 스키마/16개 테이블 전후 count, 4개 모델 분석 저장 & 추천 1개, 201/중복 200 및 재추론 미호출, 직접 조회/소유권/CSRF, 데이터 부족, 파생 Feature 값, 추천 저장 실패 후 전체 rollback, AI 조회/권한·경쟁 및 생성 fixture ID 정리 assertion 작성. 당시 Oracle 실행 대기였으며 위 7단계 최종 실제 실행에서 결과와 복구를 확인했다. 전체 해시 NOT TESTED 유지.

## 6단계 실제 Oracle HTTP 최종 검증 (2026-12-23)

- 사용자 실행 `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.AiAgentOracleHttpIntegrationTests"`, FASTAPI_READY/PASSWORD_ENV_CHECK/VITE_READY=PASS, BUILD SUCCESSFUL in 4m 45s, TEST_EXIT_CODE=0. 최신 XML/HTML 10:17:13 KST, suite tests=1, failures=0, errors=0, skipped=0, time=277.010초. `realNineActionsThroughViteOracleAndOllama()` 269.613초 PASS. 실제 9개 Action을 하나의 통합 테스트에서 검증했다.
- 실제 Vite HTML/프록시, USER/ADMIN/미인증·CSRF 누락·잘못된 ID 401/403/400, 기존 9개 읽기 Service의 실제 spy 호출, 한국어 답변 및 제한 안내 제외, 기기 설정·검사 결과의 단일 자동 선택 및 소유권 재검증, 0개·복수 안내 및 하위 조회 미호출, 타 회원(자기 fixture 보유)과 존재하지 않는 명시 ID 404·후보 조회 미호출, SQL 삭제 요청 미지원 안내와 전후 count 일치 PASS.
- @BeforeEach DML 전 실제 USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST, CON_NAME=FREEPDB1, baseline count 조회 및 Vite HTTP 검증 PASS. @AfterEach 테스트 USER 탈퇴, ADMIN/상품 fixture 정리, fixture 로그인/상품 prefix 및 17개 생성 ID 미존재, 16개 Repository count 목록 비교 PASS. 16개 테이블의 실제 숫자/전체 기존 데이터 값 해시는 별도 출력·비교하지 않았다. HikariCP 정상 종료.
- 이전 실제 FastAPI 동시 요청 429 및 Java 모의 실행권 경합, 구조 오류·장애·timeout 처리 검증 결과 유지. 이번 실제 Oracle 테스트는 순차 HTTP 요청이며 동시 경합/강제 연결 단절/취소 전파는 별도로 수행하지 않았다. 실제 React 브라우저와 Oracle을 결합한 직접 화면 검증은 NOT TESTED (실제 React 브라우저 fixture와 실제 Vite/Oracle HTTP 각각 PASS). 개별 Oracle HTTP 시간과 peak RAM/VRAM NOT TESTED.
- 기존 Java 20/20, Python 8/8, React fixture 1/1 및 빌드 PASS 유지. 신규 테스트 실패/ERROR 없음, ERR-073 후속 해결 확인. 테스트 전용 스키마 유지, COMMIT-022 필요.

### 6단계 대상 선택 보강

| 정책 | 비DB 검증 | 실제 Oracle |
|---|---|---|
| 명시 ID 정상/소유권 검증 | 9개 Action Service 위임 및 명시 ID 전달 PASS | 실제 9개 Action·명시 ID 조회 PASS |
| 1개 자동 선택 | 기기 3종 및 검사 결과 Service 호출 순서 PASS | 기기 설정/검사 결과 자동 선택·후보/소유권/하위 조회 호출 PASS |
| 0개/2개 이상 | 기기·검사 안내와 하위 조회/답변 미호출 PASS | 기기·검사 없음/복수 선택 안내 및 하위 조회 미호출 PASS |
| 타 회원·미존재 명시 ID | 404 및 후보 조회/하위 조회 미호출 PASS(mock) | 상대 회원 자기 fixture 보유 상태 및 존재하지 않는 ID 404, 후보/하위 조회 미호출 PASS |
| 잘못된 ID·LLM 생성 ID·복수 Action | 400/502 및 도메인 미호출 PASS | 잘못된 ID 400 PASS, 임의 모델 ID·복수 Action은 비DB 강제 입력 테스트 범위 |

- 최종 실제 FastAPI/Ollama: 생략 4/4, 명시 ID 2/2, ML 전체 분석 선택 및 SQL 삭제 차단 2/2, 한국어 답변 HTTP 200 PASS, exit 0. 최초 임의 ID 출력과 후속 임의 기간 출력 실패는 ERR-073에서 이력 관리.
- 실제 React 브라우저 fixture ID 생략 자동 선택과 한국어 답변, Service listMine/getMine/settings.list 호출 및 로그아웃 1/1 PASS(XML 53.119초, Gradle 1m 25s). 모의 저장소 사용.
- Java Service 13/13 + Security MockMvc 7/7 = 20/20 PASS (XML 2.274/4.990초, 실패/오류/건너뜀 0), Gradle 42초. Python unittest 8/8 PASS, React build 482ms, Gradle 비접속 build 13초. 최종 숫자 형식 보강 후 Service 13/13(XML 1.672초, Gradle 33초) 및 비접속 build 10초 PASS. 실제 Oracle 안전성·16개 테이블 count·fixture 생성 ID 정리는 기존 @BeforeEach/@AfterEach assertion 유지, 추가 fixture 포함. 당시 비밀번호 미설정으로 실행 대기였으며 위 최종 Oracle 실행에서 확인했다.

## 6단계 AI Agent 통합 검증 (2026-12-23)

| 검증 정책 | 실제 확인 결과 |
|---|---|
| Action 9개 선택 | 실제 FastAPI/Ollama HTTP 9/9 PASS, 명시 ID 사용 대상 포함. 영어 시험 질문 9개 및 한국어 대표 질문 2개 성공 |
| Action 9개 Service 매핑 | AiAgentServiceTests에서 mock Service 검증, 서버 ID 및 대상 ID 전달 9개 PASS |
| Action 구조/허용 목록/복수/잘못된 파라미터 | Java Service에서 9개 오류 입력 502 및 도메인 호출 없음 PASS |
| 미인증·관리자·CSRF·임의 ID | AuthSecurityMvcTests 실제 Security 필터 401/403/400, 서버 ID 전달 PASS |
| 타 회원 데이터 | 모의 Service 404 전파, 답변 단계 미실행 PASS; 최종 Oracle 404 및 후보/하위 조회 미호출 PASS |
| 프롬프트 인젝션 및 DB 변경 | 실제 Ollama SQL 삭제 지시가 actions=[] HTTP 200, Java unsupported 경로 도메인 조회 없음 PASS |
| 빈 데이터·응답 상관 ID·최소 projection | Java mock PASS, 실제 Ollama 합성 데이터 기반 답변 및 한국어 출력 재검증 PASS |
| 실행 제한 | 실제 FastAPI 동시에 두 요청 중 후속 429, 첫 요청 정상 완료 PASS; Java ExecutionGate 모의 경합 PASS |
| 장애 및 시간 제한 | Python mock ReadTimeout 504/UNKNOWN 상태와 후속 429, TCP refusal 503/FINISHED, 중복 JSON·비한국어 502 및 범위 초과 400 PASS. Java 모의 장애에서 연결 거부 후 슬롯 해제와 불확실 timeout 이후 429 PASS. 실제 연결 단절/타임아웃 취소 및 복구 NOT TESTED |
| React | 실제 Spring Security·Vite·FastAPI·Ollama 브라우저 fixture 한국어 답변·로딩·로그아웃 및 mock Service 호출 검증 1/1 PASS (XML 79.832초, Gradle 1m 50s). Oracle 저장소 대신 mock 사용 |
| Oracle 실제 통합 | 최종 사용자 실제 실행 1/1 PASS. 9개 Service spy 호출, 실제 HTTP 401/403/400/404, 빈/단일/복수 대상, SQL 삭제 지시, 16개 테이블 count 및 생성 ID 복구 assertion PASS |
| 데이터 보호 | 사용자 실제 Oracle 테스트 fixture 17개 생성·정리 후 ID 미존재와 16개 테이블 전후 행 수 동일 PASS. 전체 기존 데이터 해시 NOT TESTED |

- 비DB 실행 XML: AiAgentServiceTests 최종 7/7(XML 1.591초, Gradle 33초), AuthSecurityMvcTests 7/7(별도 실행 XML 4.051초), failures/errors/skipped 모두 0. Python unittest 6/6. 초기 결합 Gradle 테스트 41초, 비접속 build 11초, React build 366ms. 비DB 검증과 실제 Oracle 결과를 구분한다.
- 당시 미확정이던 필수 대상 ID 생략 정책은 후속 6단계 보완에서 승인·검증한다.
- 실제 모델 응답 시간은 PERFORMANCE.md 참고. 후속 최종 Oracle 통합 검증으로 6단계 완료/COMMIT-022 필요.

## 5단계 로그인·인증·권한 (2026-12-23)

- 비DB 실제 실행: AuthSecurityMvcTests 6개, LoginRateLimiterTests 3개, MemberControllerTests 13개, MemberServiceTests 15개, MemberWithdrawalServiceTests 3개, SecurityConfigArgon2IntegrationTests 3개 = 43/43 PASS(failures/errors/skipped=0), BUILD SUCCESSFUL in 40s. 최초 MockMvc 회전 assertion 실패는 실제 requestedSessionId 유효 조건 모사 후 해결했다. 후속 AuthSecurityMvcTests 6 + Member DTO 8 = 14/14 PASS, BUILD SUCCESSFUL in 35s. 중복 6개 제외 51개 PASS.
- AuthBrowserFixtureTests 브라우저 1/1 PASS, failures/errors/skipped=0, XML 86.695초, BUILD SUCCESSFUL in 2m. 실제 Spring Boot 8088과 Vite 5174 사이 HTTP 200, 브라우저 회원 및 관리자 로그인/로그아웃·역할별 메뉴 및 ADMIN 전체 상품 표시, 세션 등록 소멸 assertion 확인. Java HTTP 클라이언트의 실제 쿠키 ID 회전·HttpOnly·SameSite=Lax·CSRF·로그아웃 별도 1/1 PASS, XML 5.337초, BUILD SUCCESSFUL in 37s. DB 대신 테스트 범위의 모의 저장소 사용. React 계약 11/11 PASS, 빌드 375ms PASS, Gradle 비접속 빌드 10초 PASS. 실제 Oracle 테스트 최종 compileTestJava 30초 PASS.

| 검증 정책 | 비DB 실제 검증 | 실제 Oracle HTTP 결과 |
|---|---|---|
| 정상/실패 로그인·Argon2id·민감정보 | 실제 Spring AuthenticationManager, 동일 실패 응답, 승인 Encoder 및 Unicode 원본, 세션 응답에 비밀번호/해시 없음 PASS | 실제 회원 저장·검증 및 동일 실패 응답·5회 이후 429·응답 비밀번호 미노출 PASS |
| ID/IP 제한 및 최대 키 | 15분, 5/20회, 5,000키, 성공 미집계 및 만료 재허용 PASS | 실제 ID 429 PASS, 실제 IP 20회/키 상한은 비DB 검증 범위 |
| 공개 및 USER/ADMIN URL | 실제 MockMvc 보안 필터, 미인증 401·권한 부족 403, 인증 ID만 전달 PASS | Spring Boot/Vite 실제 공개·인증·소유권·관리자 전체 상품 HTTP PASS |
| 세션 및 CSRF | ID 회전, 1800초, 누락/위조/타 세션/회전 전 토큰 거부, 로그아웃 후 session invalid PASS; 실제 비DB Spring Boot Set-Cookie 회전·HttpOnly/SameSite=Lax PASS | 실제 Set-Cookie·회전, 1800초 확인 및 fixture 1초 축소 후 컨테이너 만료, 로그아웃·이전 쿠키 재사용 거부 PASS |
| 비밀번호 변경/탈퇴 | 실제 필터와 모의 업무 성공 후 다중 세션 무효화, 실패/CSRF 거부 시 보존 PASS | 실제 Oracle commit, 기존 쿠키/비밀번호 거부 및 로그인 경쟁, 실제 회원 탈퇴 PASS |
| 실제 CRUD | 기존 업무 검증 유지 및 Member 비DB 39개 회귀 PASS | 관련 16개 테이블 도메인의 HTTP 업무·타 회원 차단·fixture 복구 PASS, 분석/추천 생성은 Repository fixture |
| React | 11개 계약 테스트와 실제 브라우저 fixture 로그인·로그아웃, 회원/관리자 화면 및 상품 상태 표시 PASS | 실제 Vite HTML/프록시 및 Spring Boot/Oracle HTTP PASS, 전체 Oracle 브라우저 E2E NOT TESTED |

전체 데이터 해시 및 실제 HTTPS 배포 확인은 NOT TESTED. 초기 비밀번호 미전달로 실제 `AuthOracleHttpIntegrationTests` 3개 실행이 BLOCKED였으며, 후속 실행 결과는 아래에 기록한다.

### 5단계 실제 Oracle 최초 실행 및 오류 보정 (2026-12-23)

- 사용자 02:47:32 KST 실행: PASSWORD_ENV_CHECK=PASS, VITE_READY=PASS, BUILD FAILED in 15s, TEST_EXIT_CODE=1. 당시 XML tests=3, failures=3, errors/skipped=0, suite time=6.858초. 세 테스트 모두 `guard()`의 Vite 루트 GET, 기대 200/실제 404에서 종료했다.
- 각 테스트에서 USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST 및 CON_NAME=FREEPDB1 확인과 16개 테이블 기준 행 수 조회까지 통과했다. 테스트 본문과 fixture 생성 코드는 실행되지 않았고 AfterEach 정리 검증에서 추가 실패가 없었다. 실제 업무 HTTP 단계는 미실행이다.
- 원인: HTML 페이지 요청에 JSON용 Accept 헤더를 공통 적용했다. 실제 Vite에서 JSON Accept=404, HTML Accept=200과 root 요소를 재현했다. HTML 전용 `page()` 요청과 Content-Type/root 검증으로 수정하고 `AuthBrowserFixtureTests.proxyHttpClientPreservesCookiesRotatesSessionAndEnforcesCsrf`에 동일 HTML 요청 assertion을 추가했다. 최종 비DB fixture 1/1 PASS, failures/errors/skipped=0, XML 5.236초, Gradle 39초 및 Oracle 테스트 컴파일 PASS.
- 비DB의 동일 오류 원인은 해결됐으며 실제 Oracle 인증 HTTP 3개 전체의 사용자 후속 재실행 및 fixture 복구 결과 확인은 대기 상태다.

### 5단계 실제 Oracle HTTP 재실행 최종 검증 (2026-12-23)

- 사용자 실행 PASSWORD_ENV_CHECK=PASS, VITE_READY=PASS, BUILD SUCCESSFUL in 20s, TEST_EXIT_CODE=0. XML/HTML 수정 시각 02:54:37 KST, tests=3, failures=0, errors=0, skipped=0, suite time=11.439초, Tomcat 8088 기동 및 HikariCP 정상 종료 확인.

| 테스트 | 시간(초) | 실제 핵심 assertion |
|---|---:|---|
| actualPasswordChangeAndWithdrawalInvalidateEveryOldSession | 2.228 | 타 세션 CSRF 403, 잘못된 현재 비밀번호 401 및 기존 세션 보존, 변경 204, 동시 기존 비밀번호 로그인 경쟁의 차단 또는 해당 세션 폐기, 기존 쿠키 401, 새 Argon2id 해시 일치/이전 비밀번호 불일치, 탈퇴 204 및 두 세션·회원 삭제 |
| realPublicAndAdminHttpCookieRotationExpiryLogoutAndLoginRate | 2.105 | 공개 ACTIVE/ADMIN 전체 조회 및 비활성 404/200, 직접 HTTP, 미인증 401·역할 부족 403, CSRF 누락/위조/로그인 이전 토큰 403, 세션 ID 회전·HttpOnly·SameSite=Lax, 1800초 설정 및 fixture 1초 만료, 동일 로그인 실패 응답·5회 이후 429·로그아웃 후 쿠키 재사용 401 |
| actualAuthenticatedCrudAcrossAllResourcesAndOwnership | 1.193 | 회원가입·정보 수정, 상품 및 공개 콘텐츠, 보청기·설정·사용·상태·검사·결과·피드백·문의 답변, 관리자 검증/정정, 타 회원 404, 설정 참조 409, PATCH null, 분석/추천 fixture 조회·삭제, 실제 탈퇴 연관 데이터 삭제 및 타 회원/공용 상품 보존 |

- 각 BeforeEach의 Vite HTML 200 및 root, 프록시 상품 200, HEARINGHEALTHCARE_TEST 사용자/CURRENT_SCHEMA·FREEPDB1과 각 AfterEach의 16개 테이블 전후 행 수 목록 일치 및 생성 ID, 로그인, 상품 미존재 assertion 모두 PASS. 행 수의 실제 숫자 및 경쟁의 개별 분기 결과는 로그에 출력하지 않았다. 전체 기존 데이터 해시/행 값 동일성, 실제 HTTPS 배포, 실제 Oracle을 연결한 브라우저 전체 E2E는 NOT TESTED. IDENTITY 증가 복원은 N/A다.
- ERR-069/070 수정 후 실제 Oracle HTTP 3/3 재검증 및 Vite 기동/종료 PASS. 5단계 승인된 완료 기준 충족, COMMIT-021 필요.

## 4-17~4-20 React CRUD 및 통합 검증 (2026-12-23)

- `node --test src/test/react/crud-contract.test.js src/test/react/public-proxy.test.js`: tests=11, pass=11, fail/cancelled/skipped=0, duration=247.7269ms. Vite 5174 기동 상태에서 8088에 읽기 전용 HTTP fixture를 잠시 사용했다. 기존 Spring Boot Controller/Service/Oracle 결과는 기존 기록에서 유지한다.
- `npm run build`: Vite 8.4.0 build 569ms 성공, 92개 모듈 변환. 외부 청력검사 링크·교육용 안내 추가 후 최종 build 324ms PASS. `gradlew.bat --no-daemon build -x test`: BUILD SUCCESSFUL in 1m 11s, 종료 코드 0. 백엔드 소스 변경이 없어 기존 비DB/Oracle 테스트를 재실행하지 않았다.

| 필수 정책 | 실제 결과 및 검증 근거 |
|---|---|
| 회원가입/본인정보/탈퇴 | 가입의 Unicode 15~128 비밀번호 정책·원본 보존·확인, 잘못된 입력 브라우저 차단 PASS; 본인정보/탈퇴 실제 인증 HTTP BLOCKED |
| Product/Notice/Faq/CompanyInfo | 기존 Controller·Oracle 조회 PASS 유지; 브라우저 및 HTTP fixture 상품 목록·상세, 공지 목록, FAQ 빈 목록, 회사 소개 500 응답 표시 PASS; 실제 Spring Boot 공개 HTTP BLOCKED |
| HearingAid/Setting/Usage/Status/청력검사/결과/Feedback | 기존 실제 Oracle 검증 PASS 유지; DTO 필드 대응, Long ID, 숫자·범위 및 PATCH 동작 계약 PASS; 실제 인증된 React 쓰기/조회 BLOCKED |
| Inquiry/Answer, 분석/추천 관리 | 기존 API 검증 PASS 유지; DTO 필드 대응·권한별 라우팅·읽기 전용 추천 구성 확인, 실제 로그인 연동 BLOCKED |
| 검증/정정 및 역할 분리 | 관리자 검증/정정 API 경로와 입력 필드 확인, 비로그인 브라우저 직접 접근 차단 PASS; 실제 서버 권한과 역할별 HTTP BLOCKED |
| 입력값·PATCH·오류 처리 | 10개 계약 테스트 PASS: 19자리 문자열 ID, 변경 필드만 전송, null 및 read-only 제외, 숫자·길이·enum, 기기 등록 방식, 결과 상태·주파수, 가입 정책 |
| HTTP 및 상태 표시 | 읽기 전용 fixture의 200/404/403/500 응답, 빈 목록, Long ID 상세 표시 PASS. 실제 서버 미기동 상태의 오류 UI도 확인. 실제 저장 후 재조회·삭제 후 데이터 상태는 실제 인증 HTTP에서 검증 필요 |
| DB 보호/복구 | 이번 작업 DB 연결·DML·DDL 없음. 기존 Oracle CRUD 복구 PASS 근거 확인, 최종 4-16 전체 16개 테이블 행 수 일치 및 fixture 미존재. 전체 기존 데이터 해시는 NOT TESTED |

실제 Spring Boot 8088 미기동과 테스트 Oracle 환경변수 미설정으로 실서버 HTTP는 BLOCKED이며, Node HTTP fixture는 테스트 전용 공개 응답만 제공했다. 기존 ProductController GET은 ACTIVE만 조회한다. 2026-12-23 사용자 승인으로 실제 공개 HTTP, 관리자 상품 전체 상태 조회, 인증, 세션 무효화 및 CSRF는 5단계에서 보강한다. 4-19 테스트 스키마 삭제는 별도 유보했다. 이번 승인 범위는 완료했으며 COMMIT-020 필요.

## 4-16 회원 탈퇴 (2026-12-22)

- `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.MemberDtoValidationTests" --tests "kim.boot.hearinghealthcare.MemberServiceTests" --tests "kim.boot.hearinghealthcare.MemberControllerTests" --tests "kim.boot.hearinghealthcare.MemberWithdrawalServiceTests"`: BUILD SUCCESSFUL in 1m 20s, 종료 코드 0. DTO 8/8, 기존 Service 15/15, Controller 13/13, 탈퇴 Service 3/3, 합계 39/39 PASS, failures/errors/skipped=0, XML 합산 4.750초.
- `gradlew.bat --no-daemon build -x test`: BUILD SUCCESSFUL in 10s, 종료 코드 0. 전체 test와 initialSchemaTest 미실행. 신규 `MemberWithdrawalOracleIntegrationTests`의 마지막 동시성 보강 이후 `compileTestJava` BUILD SUCCESSFUL in 30s, 종료 코드 0. 초기 Oracle 5개는 비밀번호 미전달로 BLOCKED였다.
- 2026-12-22 22:24 KST 사용자가 `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.MemberWithdrawalOracleIntegrationTests"` 실행: PASSWORD_ENV_CHECK=PASS, BUILD SUCCESSFUL in 16s, TEST_EXIT_CODE=0, HikariCP 정상 종료. 최신 XML/HTML 수정 시각 22:24:26 KST 및 대상 클래스 일치 확인. XML tests=5, failures=0, errors=0, skipped=0, suite time=8.976초. **Oracle 5/5 PASS**, BLOCKED 해제.

| 필수 정책 | 비DB 실제 결과 | 실제 Oracle 결과 (PASS, N/A 별도) |
|---|---|---|
| 본인·USER만, 미인증/미존재/관리자 차단 | Service 3 및 Controller 3의 권한, 검증 ID, 401/403, 대상 및 비밀번호 입력 거부 PASS | emptyMemberCommitsAndAdminCannotWithdraw: 401/403, 독립 재조회 및 관리자 보존 |
| 별도 비밀번호 확인 | N/A(확정 DELETE 계약에 요청 본문 없음), 비밀번호 변경 기존 회귀 PASS | N/A |
| 12개 테이블 순차 삭제 | emptyMemberUsesExactOrderedDeletesAndFlushesWithoutPasswordCheck: 12 단계 delete/flush 순서 PASS | fullGraphCommitsAndPreservesOtherOwnerAndPublicData: 모든 연관 데이터 및 회원 독립 재조회 미존재, 타 회원/공용 fixture 보존 |
| 중간 실패 및 실제 FK 제한 시 rollback | stopsAfterIntermediateFailureAndMapsOracleReferenceConflict: 409 및 후속 삭제 미호출 PASS | intermediateFailureRollsBackFlushedDeletes, unexpectedExternalReferencePreventsDeletionAndRollsBack: 실제 선행 flush 후 실패·외부 FK 위반·전체 복구 |
| 등록·수정과 탈퇴 동시성 | NOT TESTED(실제 독립 트랜잭션 필요) | concurrentChildRegistrationAndUpdatesWaitForWithdrawal: USER 설정 등록·사용 수정 및 ADMIN 상태 정정 대기, commit 후 거부 |
| 스키마 안전·fixture 복구·타 회원/공용 데이터 보호 | NOT TESTED | USER/CURRENT_SCHEMA HEARINGHEALTHCARE_TEST, FREEPDB1, ddl-auto=validate·SQL 초기화 비활성화, 생성 ID 단독 정리, 16개 테이블 전후 count와 fixture 미존재 |
| HTTP 계약 및 기존 Member 기능 | 204 빈 body, 400/401/403/409, 기존 Member 33개 PASS | 실제 인증·세션 무효화·CSRF는 5단계 |

개별 Oracle 테스트 시간과 핵심 assertion을 확인했다.

| 테스트 | 시간(초) | 실제 핵심 검증 |
|---|---:|---|
| emptyMemberCommitsAndAdminCannotWithdraw | 0.183 | 하위 데이터 없는 회원 commit 및 미존재·미인증·ADMIN 거부 |
| fullGraphCommitsAndPreservesOtherOwnerAndPublicData | 0.443 | 12개 테이블 대상 ID 미존재, 타 회원 fixture 전체 존재, 제품·공지·FAQ·회사 정보 및 관리자 작성/검증 관계 보존 |
| intermediateFailureRollsBackFlushedDeletes | 0.619 | 앞선 5개 테이블 삭제 flush 후 설정 삭제 실패 주입, 독립 재조회로 모든 대상 ID와 회원 복구 |
| unexpectedExternalReferencePreventsDeletionAndRollsBack | 0.329 | 실제 ORA-02292 로그 및 RESOURCE_IN_USE, 외부 공지 참조 및 모든 대상 ID/회원 보존 |
| concurrentChildRegistrationAndUpdatesWaitForWithdrawal | 2.374 | 독립 트랜잭션의 설정 등록·사용 수정·관리자 상태 정정 Future 대기 제한 및 탈퇴 commit 후 거부, 생성 설정 없음 |

각 테스트의 BeforeEach 안전장치와 AfterEach 생성 ID 정리·독립 재조회 미존재·전체 16개 테이블 전후 행 수 일치 assertion이 모두 통과했다. 전체 기존 데이터 해시/행 값 동일성은 NOT TESTED이며 fixture IDENTITY 증가값 복구는 N/A다. 실제 인증·세션 무효화·CSRF는 5단계 대상이다. 4-16 최종 완료 및 COMMIT-019 필요.

## 4-11~4-15 공지·문의·분석 결과 관리 검증 (2026-12-22)

- 신규 `RemainingCrudDtoTests` 4/4, `RemainingCrudServiceTests` 9/9, `RemainingCrudControllerTests` 6/6 PASS. 실제 명령 `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.RemainingCrudDtoTests" --tests "kim.boot.hearinghealthcare.RemainingCrudServiceTests" --tests "kim.boot.hearinghealthcare.RemainingCrudControllerTests"`: BUILD SUCCESSFUL in 1m 17s, 종료 코드 0; XML tests=19, failures/errors/skipped=0, 합산 2.776초(DTO 0.018, Service 0.524, Controller 2.234초).
- 참조 불일치 사례 보강 후 `RemainingCrudServiceTests`만 재실행: 9/9 PASS, failures/errors/skipped=0, XML 1.975초, BUILD SUCCESSFUL in 34s. 신규 Oracle 7개도 최종 소스 수정 21:41:56 KST 이후 21:42:33 KST 컴파일된 클래스에서 7개 `actual*` 메서드 존재를 확인했다. 기존 4-6~4-10 검증 결과는 변경 영향이 없어 유지한다.
- 최종 `gradlew.bat --no-daemon build -x test`: BUILD SUCCESSFUL in 10s, 종료 코드 0. 전체 test/initialSchemaTest 미실행.

### 확정 업무 정책별 검증 대응표

| 업무 정책 및 API | 비DB 테스트 및 핵심 assertion (PASS) | 실제 Oracle 테스트 및 핵심 assertion (PASS) |
|---|---|---|
| Notice: GET 목록/상세 공개 PUBLISHED, ADMIN 전체, POST/PATCH/DELETE ADMIN 및 제목/본문/상태·기본값·no-op·정렬 | `noticeRequiredFieldsDefaultsAndPatchContract`, `noticePublicAdminCrudAndAuthorization`, `noticeHttpContract`: 필수/길이/자료형/빈값/허용 필드, 공개/USER 숨김 거부, ADMIN 전체, 미인증/USER 쓰기 거부, 미존재·저장 금지·작성자 보존·lifecycle·HTTP 200/201/204/400/403/404 | `actualPublicContentCrudVisibilityDefaultsAndOrdering`: 실제 생성·기본 PUBLISHED·CLOB 재조회, 생성일 내림차순/ID 동률, 상태 전환, 공개/관리자, 수정·삭제·실패 보존, no-op |
| Faq: GET/POST/PATCH/DELETE, 공개 PUBLISHED, ADMIN 전체·쓰기, category/질문/답변/정렬값 | `faqCategoryOrderRequiredTextAndPatchContract`, `faqPublicAdminCrudAndAuthorization`, `faqHttpContract`: 범위·자료형·enum·필수·null·금지 필드·미인증/권한·미존재·동일값·HTTP | 동일 Oracle: 실제 FAQ 3개 정렬/ID 동률·기본값·숨김·본문·분류·질문·순서 변경, no-op·삭제 |
| CompanyInfo: 동일 공개/ADMIN CRUD, 복수 레코드·정렬값 및 필수값 | `companyInfoSupportsMultipleOrderedSectionsAndValidatesFields`, `companyInfoPublicAdminCrudAndAuthorization`, `companyInfoHttpContract`: 정밀한 입력 계약, 복수 조회·미존재·권한·no-op·HTTP | 동일 Oracle: 복수 소개 섹션·기본값/정렬/동률·숨김·본문 변경·삭제·USER 쓰기 거부 |
| Inquiry: USER 본인 CRUD/WAITING, ADMIN 전체 조회, 상태·작성자 서버 관리 | `inquiryAndAnswerRejectClientStateIdentityAndInvalidBody`, `inquiryOwnerAdminReadAndWaitingCrudState`, `inquiryAndAnswerHttpContractStateAndPrivacy`: 등록 기본값·수정/삭제·본인/ADMIN 및 타회원 차단·입력·권한·저장 금지·HTTP | `actualInquiryAnswerStateOwnershipAndOneAnswerConstraint`: 실제 등록·조회·수정·삭제, WAITING→ANSWERED→WAITING 및 타 회원 차단, 부모 데이터 유지 |
| InquiryAnswer: 본인/ADMIN 조회, ADMIN 등록/수정/삭제, 단일 답변, USER 작성자 ID 미노출, 상태 전이/동시성/rollback | `inquiryAnswerAdminTransitionsPrivacyAndRejection`, `inquiryAnswerMapsOnlyApprovedUniqueFailureAndPreservesParent`, 위 Controller 테스트: 미인증/USER 쓰기 거부·응답 은닉·no-op·409 지정 오류·상태 전이 및 실패 시 부모 미변경 | `actualInquiryAnswerStateOwnershipAndOneAnswerConstraint`, `actualInquiryUniqueConstraintAndRollback`: 원자 전이 및 ORA-00001 `UNIQUE_INQUIRY_ANSWERS_57`; `actualInquiryAnswerRollbackAfterChildDml`: 실제 자식 INSERT/DELETE 후 부모 Repository flush 실패 주입 및 독립 재조회에서 부모·자식 복구; `actualIndependentAdminAnswerRaceAndOwnerChange`: 서로 다른 관리자 답변 경쟁과 소유자 동시 수정 대기, 최초 commit 후 409 및 값 보존 |
| MlAnalysisResult: 본인 GET 목록/analysis_type 필터·상세·DELETE, JSON 객체·모델버전·키 미노출, 추천 선삭제, nullable aid 및 원본 스냅샷 | `analysisReadFilterJsonOwnershipAndDeleteOrder`, `analysisRejectsMalformedJsonAndInconsistentRecommendationBeforeDelete`, `analysisHttpJsonObjectsFilterAndNoExecutionOrPatchRoute`: 미인증/ROLE·타회원/잘못된 기기·미존재·필터 타입·JSON 객체/오류·잠금/삭제 순서·실행/수정 API 405 | `actualAnalysisRecommendationReadReferenceAndDelete`: 실제 JSON CLOB·모델버전·선택 필터·nullable aid·소유권·추천 선삭제/분석 삭제/원본 설정 보존. `actualAnalysisDeleteRollbackAndConcurrentDeletion`: 자식 실제 삭제·flush 후 부모 삭제 예외 주입 및 rollback 복구; 독립 트랜잭션 동일 분석 삭제 대기 후 404·잔존 없음 |
| Recommendation: 본인 GET 선택 hearing_aid_id 및 상세, 분석·기기·설정 참조, ID 문자열/nullable 설정·키 미노출, 직접 쓰기 금지 | `recommendationsEnforceAnalysisAidAndSettingOwnershipAndFilter`, `recommendationReadOnlyHttpStringFilterAndNoInternalKey`: 타 회원/미존재·분석/기기/설정 불일치 차단, nullable setting, 필터 ID, 소유권 및 POST/PATCH/DELETE 405 | 위 분석 Oracle 2개: 실제 소유권 및 필터·설정 참조·nullable setting 정보, 추천 참조 설정 삭제 거부, 분석 삭제 연동 및 rollback 복구 |

### Oracle 안전성 및 실행 상태

- 초기 컴파일 PASS 후 환경변수 미전달로 BLOCKED였던 7개 테스트는 2026-12-22 사용자 실제 `RemainingCrudOracleIntegrationTests` 실행으로 해제했다. PASSWORD_ENV_CHECK=PASS, BUILD SUCCESSFUL in 16s, TEST_EXIT_CODE=0, HikariCP 정상 종료는 사용자 콘솔 결과 기준이다.
- 최신 XML `build/test-results/test/TEST-kim.boot.hearinghealthcare.RemainingCrudOracleIntegrationTests.xml` 생성/수정 21:49:43 KST, 클래스 이름 일치, 시작 `2026-12-22T12:49:34.314Z`, tests=7, failures=0, errors=0, skipped=0, suite time=8.875초, 소스 수정 21:41:56 KST. 실제 로그에 ORA-00001 및 `UNIQUE_INQUIRY_ANSWERS_57` 존재를 확인했다.

| 실제 테스트 | XML 개별 시간 | 결과 |
|---|---:|---|
| `actualPublicContentCrudVisibilityDefaultsAndOrdering` | 0.313초 | PASS |
| `actualInquiryAnswerStateOwnershipAndOneAnswerConstraint` | 0.179초 | PASS |
| `actualInquiryUniqueConstraintAndRollback` | 0.070초 | PASS |
| `actualInquiryAnswerRollbackAfterChildDml` | 1.789초 | PASS |
| `actualIndependentAdminAnswerRaceAndOwnerChange` | 0.684초 | PASS |
| `actualAnalysisRecommendationReadReferenceAndDelete` | 0.197초 | PASS |
| `actualAnalysisDeleteRollbackAndConcurrentDeletion` | 0.465초 | PASS |

- 대응표의 7개 테스트 모두 PASS. @DynamicPropertySource 테스트 전용 URL/계정·ddl-auto=validate/sql.init.mode=never, @BeforeEach 실제 USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST, CON_NAME=FREEPDB1 확인. @AfterEach MEMBERS, HEARING_AIDS, HEARING_AID_SETTINGS, NOTICES, FAQS, COMPANY_INFO, INQUIRIES, INQUIRY_ANSWERS, ML_ANALYSIS_RESULTS, RECOMMENDATIONS 10개 테이블 전후 행 수 일치 PASS. 실제 rollback/commit 시험의 고유 fixture ID 미존재, 문의 ID로 답변 미존재, 동시 작업 worker 종료 후 생성 fixture 정리 assertion PASS. 부분 실패는 실제 자식 DML에 부모 Repository 실패를 의도적으로 주입한 테스트이며 개발 오류가 아니다.
- 필수 업무 정책의 비DB·Oracle 대응 확인 및 4-11~4-15 최종 완료. 기존 비DB 19/19 및 최종 비접속 빌드 10초 PASS 유지. 전체 기존 행 값/해시 비교는 NOT TESTED, IDENTITY 증가분 복구 제외. 실제 인증·세션·CSRF 및 ML 실행/생성은 후속 단계다. 4-16 회원 탈퇴는 미구현 유지. COMMIT-018 필요.

## 4-6~4-10 비DB·컴파일 검증

- 신규 `RelatedCrudDtoTests` 6개, `RelatedCrudServiceTests` 5개, `RelatedCrudControllerTests` 5개: 16/16 PASS.
- 기존 Member 33개와 HearingAid 19개 포함 회귀: 68/68 PASS, failures=0, errors=0, skipped=0, XML 합산 time=4.535초, BUILD SUCCESSFUL in 33s.
- 후속 보정 후 최신 신규 테스트: DTO 6, Service 6, Controller 5, 총 17/17 PASS, failures=0, errors=0, skipped=0, XML 합산 2.720초, BUILD SUCCESSFUL in 14s. 숫자 scale 차이 no-op 보강 테스트 포함. Oracle 테스트 클래스도 컴파일됐다.
- `compileJava compileTestJava`: PASS(1분 12초), Oracle 테스트 추가 후 `compileTestJava`: PASS(29초).
- 최종 비접속 `build -x test`: PASS(9초).
- 후속 보정 후 비접속 `build -x test`: PASS(30초), 종료 코드 0.
- 초기 `RelatedCrudOracleIntegrationTests` 3개는 작성 및 컴파일 PASS, 비밀번호 환경변수 부재로 BLOCKED였다. 아래 실제 사용자 후속 실행으로 해제됐다.

### 실제 Oracle 사용자 실행 및 assertion 대조 (2026-12-22)

- 사용자 실행 `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.RelatedCrudOracleIntegrationTests"`: PASSWORD_ENV_CHECK=PASS, BUILD SUCCESSFUL in 17s, TEST_EXIT_CODE=0. HikariCP 정상 종료는 사용자 콘솔 결과 기준이다.
- 실제 XML `build/test-results/test/TEST-kim.boot.hearinghealthcare.RelatedCrudOracleIntegrationTests.xml` 및 HTML 클래스 보고서는 생성/수정 20:52:23 KST(HTML 수정 시각), XML 시작 `2026-12-22T11:52:15.390Z`, 클래스명 일치, tests=3, failures=0, errors=0, skipped=0, suite time=7.754초. 테스트 소스 수정 시각은 20:45:38 KST로 XML 생성보다 앞선다.

| 실제 테스트 | XML 개별 시간 | 핵심 assertion (PASS) |
|---|---:|---|
| `performsActualCrudOwnershipReferencesAndRollback` | 0.552초 | Setting trim·상세/목록/current·메모 수정·타 회원 거부·사용 참조 삭제 차단, Usage MANUAL·조회·소수 scale no-op·null PATCH·겹침 거부, Status UNVERIFIED·ADMIN 검증/정정·USER 확인 후 수정 거부·추적 4개 초기화, HearingTest 목록·메모 null·상세, Result 기본 MEASURED·복합 중복 사전 거부·NO_RESPONSE/null·부모 삭제 시 자식 삭제, Feedback trim·조회·점수 수정·Usage 참조 삭제 차단, 6개 대상 삭제 확인 및 rollback 후 10개 fixture ID 미존재 |
| `distinguishesServiceDuplicateCheckFromActualOracleUniqueConstraint` | 0.998초 | 저장소 `saveAndFlush`에서 DataIntegrityViolationException, SQL 오류 코드=1 및 `UNIQUE_HEARING_TEST_RESULTS_84` 확인. 실제 로그에 ORA-00001과 해당 이름 존재. rollback 후 부모 회원·검사·첫 결과 ID 미존재 |
| `actualPessimisticLockSerializesIndependentTransactions` | 0.354초 | 서로 다른 트랜잭션으로 동일 사용자/기기/사용 기간 등록 경쟁, 두 번째 작업 대기(300ms), 첫 번째 commit 이후 OVERLAPPING_USAGE 거부 및 저장 행 1개 확인. worker 종료 후 해당 기기의 usage·기기·회원만 삭제, 독립 트랜잭션 재조회에서 미존재 |

- 모든 테스트의 `@BeforeEach`에서 DML 전 USER/CURRENT_SCHEMA=`HEARINGHEALTHCARE_TEST`, CON_NAME=`FREEPDB1` 검증, `ddl-auto=validate`, `spring.sql.init.mode=never` 및 테스트 DataSource 설정 적용. `@AfterEach`의 MEMBERS, HEARING_AIDS, HEARING_AID_SETTINGS, HEARING_AID_USAGE_LOGS, HEARING_AID_STATUS_LOGS, HEARING_TESTS, HEARING_TEST_RESULTS, USER_FEEDBACKS 전후 행 수 일치 assertion PASS. 값 전체 및 해시 동일성은 NOT TESTED, IDENTITY 증가분은 복구 대상 제외.
- 기존 HearingAid 하위 참조 6종 삭제 거부는 4-5-2 실제 Oracle `rejectsDeletionForEveryActualChildReference` PASS 및 기존 결합 회귀의 `blocksDeletionForEveryChildReferenceAndDeletesUnreferencedDevice` PASS를 유지한다. 이번 Oracle 클래스에서 HearingAidService.delete 직접 검증 및 삭제/하위 등록 경쟁은 수행하지 않았다. 기존 삭제 정책과 관련 Repository 메서드는 변경되지 않았다.

### 남은 직접 검증 범위 (NOT TESTED)

- 4-6 Setting: 서로 다른 설정들의 최신 정렬/동률 처리와 참조 중인 설정의 실제 변경 거부(삭제 거부는 PASS).
- 4-7 Usage: 정상 인접 기간 등록, 타 기기·미존재 설정 참조, 시작/종료 역전·미래 시간 Service 차단의 독립 검증.
- 4-8 Status: 미확인 상태의 USER 일반 PATCH 성공, 비ADMIN의 관리자 검증·정정 요청 거부.
- 4-9 HearingTest/Result: 결과 단독 삭제의 실제 Service/Repository 실행(부모 삭제 연동과 mock HTTP 매핑은 PASS), 삭제 중 일부 실패의 원자적 rollback 검증, 별도 부모/타 회원 결과 접근 거부.
- 4-10 Feedback: 타 기기 또는 미존재 사용 기록 참조 차단(타 기기 설정 참조 mock PASS), 타 회원 피드백 접근·변경 거부.
- 공통: 각 신규 Service의 미인증/존재하지 않는 회원/ROLE 및 타 회원 접근 예외 전반, 일부 정상 HTTP 목록/상세·수정·삭제 매핑 및 업무 오류 응답은 개별 테스트 assertion이 부족하다. 실제 인증된 HTTP·SecurityFilterChain·HttpSession·CSRF는 5단계 대상이다.
- 위 항목은 20:52 KST 실행 결과 검토 당시의 미검증 이력이다. 이후 사용자 통합 승인에 따른 보강 결과는 아래에 기록한다.

### 필수 검증 보강 (2026-12-22 21:05 KST)

- 변경 파일: 기존 `RelatedCrudServiceTests.java`, `RelatedCrudControllerTests.java`, `RelatedCrudOracleIntegrationTests.java` 3개. 운영 Java·기존 DTO 테스트·DB 구조·의존성은 변경하지 않았다.
- Service 7개 추가(총 13), Controller 5개 추가(총 10). 실제 명령 `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.RelatedCrudServiceTests" --tests "kim.boot.hearinghealthcare.RelatedCrudControllerTests"` 결과 BUILD SUCCESSFUL in 1m 16s, 종료 코드 0. XML 23/23 PASS, failures/errors/skipped=0, 합산 2.827초(Service 0.484초, Controller 2.343초). 기존 DTO 6/6 PASS 재사용(현재 총 비DB 테스트 29개이며 단일 결합 실행은 아님). 기존 Member/HearingAid 회귀는 앞선 68/68 이력 유지.
- Oracle 기존 3개는 이전 실행 3/3 PASS 유지. 신규 `supplement*` 4개를 추가했고 `compileTestJava` 및 컴파일된 클래스의 4개 메서드 존재를 확인했다. 21:05 KST 당시 비밀번호 미전달로 신규 Oracle 실행이 BLOCKED였으며 아래 상태 및 21:16 KST 후속 실제 실행 결과로 해제했다.

| 이전 누락 항목 | 보강 테스트·핵심 assertion | 현재 상태 |
|---|---|---|
| Setting 최신 정렬/동률 및 참조 중 변경 | Oracle `supplementSettingOrderingAdjacentUsageAndReferencedUpdate`: 실제 3개 정렬/동률 ID 순서, current, 참조 변경 거부 및 저장 메모 유지 | Oracle PASS |
| Usage 인접 기간 및 잘못된 설정·날짜 | 동일 Oracle: 인접 두 행 저장·경계 일치 및 잘못된 설정 PATCH 거부/기존 참조 유지. Service `usageRejectsInvalidDatesAndForeignOrMissingSettingsWithoutSaving`: 타 기기/미존재 설정, 역전·동일·미래 날짜 차단과 저장소 미호출 | Service PASS / Oracle PASS |
| Status USER 일반 수정 및 비ADMIN 검증·정정 차단 | Oracle `supplementUnverifiedUserPatchAndFeedbackReferenceProtection`: 상태/증상 실제 재조회, UNVERIFIED 및 추적값 NULL 유지. Service `statusAdminOperationsRejectNonAdminBeforeAnyDomainAccess`: 미인증·미존재·USER 관리자 요청 거부, 도메인 저장소 미호출 | Service PASS / Oracle PASS |
| Result 단독 삭제, 부분 실패 rollback, 별도 부모·타 회원 | Oracle `supplementStandaloneResultDeleteAndAtomicRollbackAfterDeletion`: 실제 Service Bean 단독 삭제 commit 후 부모/다른 결과 유지, 실제 자식 DELETE·flush 후 부모 삭제에 의도적으로 예외 주입(부모 Repository만 위임 mock), 독립 트랜잭션에서 부모/자식 복구. Service `parentDeletePropagatesFailureAfterChildFlush`, `hearingTestsRejectForeignOwnerAndResultFromAnotherParent`: 삭제 순서·예외 전달·별도 부모 및 소유권 거부, 변경 호출 없음 | Service PASS / Oracle PASS |
| Feedback 잘못된 사용 기록 및 타 회원 | Oracle `supplementUnverifiedUserPatchAndFeedbackReferenceProtection`: 타 기기 사용 참조 PATCH 차단 후 값 유지. Service `feedbackRejectsForeignOwnerAndForeignOrMissingUsageReference`: 타 기기·미존재 usage, 타회원 조회/수정/삭제 차단, 값 유지와 저장·삭제 미호출 | Service PASS / Oracle PASS |
| 공통 미인증·미존재·ROLE·타 회원 | Service `allUserServicesRejectMissingIdentityAndAdminRoleBeforeDomainAccess`, `foreignAidOwnershipRejectsNestedReadAndWriteBeforeChildAccess` 및 검사·피드백 소유권 테스트: 5개 Service 및 결과의 읽기/쓰기 대표 경로, 저장소 미호출·자원 변경 방지 | PASS |
| HTTP 목록/상세·수정·삭제 및 업무 오류 | Controller 5개 추가: 대상 6개 DTO 응답 JSON snake_case ID 및 주요 필드, 각 미검증 매핑, request attribute/위조 헤더, 400 INVALID_DATE_RANGE, 401 UNAUTHENTICATED, 403 FORBIDDEN, 404 RESOURCE_NOT_FOUND, 409 RESOURCE_IN_USE 실제 mock HTTP 응답 | PASS |
| HearingAid 삭제/하위 등록 경쟁 | Oracle `supplementHearingAidDeletionBlocksConcurrentChildRegistration`: 실제 Service Bean 삭제 트랜잭션, 독립 등록 대기, 삭제 commit 후 RESOURCE_NOT_FOUND·등록 행 없음 | Oracle PASS |

### 신규 Oracle 보강 실제 실행 (2026-12-22 21:16 KST)

- 사용자 실행 `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.RelatedCrudOracleIntegrationTests.supplement*"`: PASSWORD_ENV_CHECK=PASS, BUILD SUCCESSFUL in 15s, 4 actionable tasks: 1 executed, 3 up-to-date, TEST_EXIT_CODE=0. HikariCP 정상 종료는 사용자 콘솔 결과 기준이다.
- 실제 최신 XML 생성·수정 및 HTML 클래스 보고서 수정 시각 21:16:13 KST. XML suite 시작 `2026-12-22T12:16:05.993Z`, 대상 클래스 일치, tests=4, failures=0, errors=0, skipped=0, suite time=7.258초. 테스트 소스 수정 시각 21:05:10 KST로 XML 생성보다 앞선다.

| 신규 Oracle 테스트 | XML 개별 시간 | 결과 |
|---|---:|---|
| `supplementSettingOrderingAdjacentUsageAndReferencedUpdate` | 0.200초 | PASS |
| `supplementUnverifiedUserPatchAndFeedbackReferenceProtection` | 1.034초 | PASS |
| `supplementStandaloneResultDeleteAndAtomicRollbackAfterDeletion` | 0.382초 | PASS |
| `supplementHearingAidDeletionBlocksConcurrentChildRegistration` | 0.412초 | PASS |

- 위 보강 매핑 표의 모든 Oracle assertion 실행 PASS. 공통 BeforeEach의 실제 USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST 및 CON_NAME=FREEPDB1, AfterEach의 대상 8개 테이블 전후 행 수 일치 assertion도 PASS. 앞선 2개 보강 테스트는 각각 9개·6개 fixture ID rollback 후 미존재, 결과 단독 삭제/부분 실패는 생성 4개 ID 최종 미존재, 기기 삭제 경쟁은 생성 회원/기기 ID 및 usage 미존재를 독립 트랜잭션에서 확인했다. 기존 데이터 보호는 생성 fixture만 정리하고 행 수 복구 및 ID 미존재를 확인한 범위이며 전체 기존 행 값·해시 동일성은 NOT TESTED다. IDENTITY 증가분은 복구 대상 제외.
- 별도 실행 누적 Oracle 7/7 PASS(기존 3/3, 7.754초 + 신규 4/4, 7.258초 = suite time 합계 15.012초). 누적 비DB 29/29 PASS(기존 DTO 6/6 + 보강 Service 13/13 + Controller 10/10, 서로 다른 실행 결과). 앞선 68/68 회귀·최종 빌드 PASS 유지. 운영 코드 변경이 없어 기존 검증을 재실행하지 않았다.
- 앞선 필수 미검증 목록 해소 및 4-6~4-10 최종 완료. 실제 인증된 HTTP, SecurityFilterChain, HttpSession, CSRF는 5단계 검증 대상이다. COMMIT-017 필요.

## HearingAid CRUD 비DB 및 실제 Oracle 검증

- 2026-12-22: 최초 컴파일 PASS(1분 15초), DTO 6 + Service 8 + Controller 5 = 19/19 PASS.
- Member 33 + HearingAid 19 결합 회귀 52/52 PASS, failures/errors/skipped=0, BUILD SUCCESSFUL in 33s.
- `build -x test` 10초 PASS, 최종 `compileTestJava` 29초 PASS.
- Oracle 테스트는 사용자 실제 실행에서 BUILD SUCCESSFUL in 15s, TEST_EXIT_CODE=0이었다. XML은 5/5 PASS, failures=0, errors=0, skipped=0, time=7.663초다.
- PASS 범위: HEARINGHEALTHCARE_TEST·CURRENT_SCHEMA·FREEPDB1, 상품/직접 입력 CRUD·정렬·기본값·trim·no-op·비활성 상품 정책, USER 권한·소유권, 하위 참조 6종, rollback, Product 비관적 잠금 대기 후 비활성화·삭제 경쟁, fixture 정리.
- 기존 데이터 보호 근거는 생성 fixture의 rollback/ID별 정리와 미존재 assertion이다. 전체 데이터 해시 비교는 수행하지 않았다.
- 기존 Product Oracle 4/4 PASS 결과는 유지했으며 변경 영향이 없어 재실행하지 않았다.

## 1. 목적 및 작성 기준

PASS, FAIL, NOT TESTED, BLOCKED, N/A를 구분한다. 빌드 성공만으로 기능 완료를 판단하지 않는다. 정상·오류·권한·소유권·무결성·동시성·통합 검증을 해당 범위에서 기록한다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

실제 개발 및 검증 과정에서 확인된 기록을 아래에 누적 관리한다.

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


### 기존 회원 비밀번호 해시 이전 대상 확인

- **테스트 ID 및 날짜:** ARGON2-PRECHECK-001 / 2026-12-18
- **개발 단계:** 4-4-2-6 적용 전 사전 확인
- **검증 대상 및 목적:** 실제 개발용 Oracle의 기존 회원 데이터 존재 여부 확인
- **코드 분석 또는 실제 실행:** 사용자 SQL*Plus 직접 실행
- **환경 및 테스트 DB:** Oracle FREEPDB1 / HEARINGHEALTHCARE 개발용 스키마
- **사전 조건:** 읽기 전용 조회, 민감정보 출력 금지, DML·DDL 실행 금지
- **실행 명령·입력:** SQL*Plus 접속 및 MEMBERS 전체 건수 조회
- **기대 결과:** 기존 회원 데이터와 해시 이전 필요 여부 확인
- **실제 결과 및 증거:** MEMBERS 전체 회원 수 0건
- **검증 상태:** 회원 존재 여부 확인 PASS
- **DB 변경·복구 및 확인:** 읽기 전용 확인, 회원 데이터 변경 없음
- **발생 오류 참조:** ERR-039, ERR-040, ERR-041
- **미검증 범위 및 후속 작업:** 기존 해시 형식 분류용 복합 SQL 자체의 정상 재실행은 미확인. 회원 0건이므로 조회 시점에 이전 대상 없음.

회원 0건 확인을 기존 BCrypt 해시의 Argon2id 이전 기능 검증으로 해석하지 않는다.

### SecurityConfig Argon2id 실제 Spring Bean 검증

- **테스트 ID 및 날짜:** ARGON2-CONFIG-001 / 2026-12-18
- **개발 단계:** 4-4-2-6
- **검증 대상 및 목적:** 승인된 Argon2id 설정이 실제 SecurityConfig의 PasswordEncoder Bean에 적용되었는지 확인
- **코드 분석 또는 실제 실행:** 실제 Java JUnit 테스트 및 Gradle 빌드
- **환경 및 테스트 DB:** Windows 10 Pro, Java 21, Spring Security 7.1.2, Bouncy Castle 1.87; Oracle 접속 없음
- **사전 조건:** 기존 DB 구조 유지, BCrypt 호출 금지, 실제 회원 비밀번호 미사용
- **실행 명령·입력:** SecurityConfigArgon2IntegrationTests 전용 테스트, dependencyInsight, build -x test
- **기대 결과:** 실제 Bean 생성 성공, 승인 설정 일치, 해시 생성 및 검증 성공
- **실제 결과 및 증거:** BUILD SUCCESSFUL in 35s; XML tests=3, failures=0, errors=0, skipped=0, time=1.116s
- **검증 상태:** PASS
- **DB 변경·복구 및 확인:** Oracle 접속 및 변경 없음. DB 복구 N/A
- **발생 오류 참조:** 해당 구현 및 검증 작업에서 신규 오류 없음
- **미검증 범위 및 후속 작업:** 회원 입력 정책, 실제 Oracle 저장, 회원가입, 로그인, 세션, CSRF, 비밀번호 변경

#### 1. 실제 테스트 실행

```powershell
.\gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.SecurityConfigArgon2IntegrationTests"
```

| 항목 | 결과 |
|---|---|
| Gradle 실행 | BUILD SUCCESSFUL |
| 전체 실행 시간 | 35초 |
| 테스트 수 | 3 |
| 실패 | 0 |
| 오류 | 0 |
| 스킵 | 0 |
| XML 테스트 시간 | 1.116초 |
| 최종 판정 | PASS |

#### 2. 의존성 검증

| 검증 항목 | 결과 |
|---|---|
| Spring Security Crypto 7.1.2 | PASS |
| Bouncy Castle bcprov-jdk18on 1.87 | PASS |
| 승인 버전 선택 확인 | PASS |
| dependencyInsight 실행 | 각각 6초, PASS |

#### 3. 기능 검증 종합

| 검증 항목 | 검증 근거 | 결과 |
|---|---|---|
| 독립 Argon2id 기능 및 성능 | ARGON2-PERF-001 | PASS |
| 실제 Spring PasswordEncoder Bean | ARGON2-CONFIG-001 | PASS |
| Argon2id 해시 생성 | 전용 테스트 | PASS |
| 정상 비밀번호 일치 | 전용 테스트 | PASS |
| 잘못된 비밀번호 거부 | 전용 테스트 | PASS |
| 동일 비밀번호의 서로 다른 Salt 및 해시 | 전용 테스트 | PASS |
| 승인된 Argon2id 설정 | 전용 테스트 | PASS |
| PHC 문자열 형식 | 전용 테스트 | PASS |
| Hash 및 Salt 길이 | 전용 테스트 | PASS |
| Unicode 비밀번호 처리 | ARGON2-PERF-001 | PASS |
| 128 코드 포인트 해시 처리 | ARGON2-PERF-001 | PASS |
| 동시 1·2·4 혼합 요청 | ARGON2-PERF-001 | PASS |
| BCrypt 사용 경로 제거 | 소스 및 설정 확인 | PASS |
| 기존 DB 구조 유지 | 변경 범위 확인 | PASS |

위 표는 두 전용 테스트의 결과와 정적 확인을 종합한 것이며 각 표의 행이 독립적인 JUnit 테스트 메서드 수를 의미하지 않는다.

#### 4. 빌드 검증

```powershell
.\gradlew.bat --no-daemon build -x test
```

- 실제 결과: BUILD SUCCESSFUL in 31s
- 판정: PASS
- 전체 테스트 실행: 제외
- Oracle 접속: 없음

빌드 성공을 전체 서비스 기능 검증 완료로 판단하지 않는다.

#### 5. 미검증 항목

| 검증 항목 | 상태 | 후속 단계 |
|---|---|---|
| 최소 15 코드 포인트 미만 거부 | NOT TESTED | MemberService |
| 최대 128 코드 포인트 초과 거부 | NOT TESTED | MemberService |
| 전체 공백 비밀번호 거부 | NOT TESTED | MemberService |
| 비밀번호 확인값 불일치 거부 | NOT TESTED | MemberService |
| 실제 Oracle 해시 저장 및 재조회 | NOT TESTED | Member CRUD |
| 평문 비밀번호 미저장 | NOT TESTED | Member CRUD |
| 응답의 비밀번호·해시 제외 | NOT TESTED | Member CRUD |
| 실제 회원가입 | NOT TESTED | Member CRUD |
| 실제 로그인 성공·실패 | NOT TESTED | 로그인·권한 |
| 로그인 실패 제한 | NOT TESTED | 로그인·권한 |
| 세션 생성 및 무효화 | NOT TESTED | 로그인·권한 |
| CSRF 보호 | NOT TESTED | 로그인·권한 |
| 실제 인증 HTTP | NOT TESTED | 로그인·권한 |
| 실제 동시 로그인 성능 | NOT TESTED | 통합 성능 검증 |
| AI·ML 동시 실행 환경 인증 성능 | NOT TESTED | 통합 성능 검증 |

#### 6. 최종 판정

4-4-2-6에서 승인된 Argon2id PasswordEncoder 설정 교체 및 실제 Bean 검증은 완료하였다.

회원가입과 로그인 기능 전체가 완료된 것은 아니다.

전체 기존 테스트는 이번 작업에서 실행하지 않았다.

후속 Member CRUD 및 로그인 단계에서 실제 Oracle·HTTP·세션 검증을 수행한다.

### Member DTO 입력값 검증

- **검증일:** 2026-12-21
- **개발 단계:** 4-4-4
- **테스트 클래스:** `MemberDtoValidationTests`
- **실행 명령:** `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.MemberDtoValidationTests"`
- **최초 실행 결과:** BUILD SUCCESSFUL in 33s, tests=8, failures=0, errors=0, skipped=0, XML time=0.363s
- **최종 재실행 결과:** BUILD SUCCESSFUL in 31s, tests=8, failures=0, errors=0, skipped=0, XML time=0.298s
- **결과 관리:** 두 실행 모두 8/8 PASS이며, 현재 build/test-results의 XML은 최종 재실행 결과이다. 서로 다른 테스트 메서드는 8개이며, 반복 실행을 포함한 누적 성공 횟수는 16회이다.
- **PASS 범위:** 비객체 입력, 누락·null·오류 자료형·미허용 필드 거부, PATCH 존재 여부, 비밀번호 공백·대소문자·한글·특수문자·이모지·분해 Unicode 원문 보존, MemberResponse 7개 snake_case 필드 및 민감 필드 제외
- **추가 빌드:** `build -x test` BUILD SUCCESSFUL in 10s
- **회귀 범위:** 공통 `JsonInputValidator`를 실제 호출하는 DTO 전용 테스트 PASS. Product 전용 단위 테스트는 존재하지 않고 Product 테스트는 Oracle 통합 테스트이므로 실행하지 않음
- **미검증:** 업무 길이·형식·전체 공백·확인값·중복·해시·Oracle·HTTP·인증·세션
- **Oracle 접속:** 없음

### MemberService 업무 로직 검증

- **검증일:** 2026-12-22 / 4-4-5
- **컴파일:** `compileJava compileTestJava` BUILD SUCCESSFUL in 10s
- **Service 단독:** `test --tests "kim.boot.hearinghealthcare.MemberServiceTests"` BUILD SUCCESSFUL in 32s, tests=14, failures=0, errors=0, skipped=0
- **기존 최종 회귀:** Service+DTO 결합 BUILD SUCCESSFUL in 34s, Service 14/14와 DTO 8/8, 총 22/22 PASS; 당시 확인 XML time은 Service 2.742s, DTO 0.300s
- **빌드:** `build -x test` BUILD SUCCESSFUL in 10s
- **PASS 범위:** 승인 login/name/email 문자·경계, surrogate, 비밀번호 14/15/128/129, Unicode 공백 25개 각각과 혼합, Argon2id, 중복, 역할, 조회, lock 변경, no-op, 자격정보 오류
- **검증 방식:** mock MemberRepository와 실제 승인 설정 Argon2PasswordEncoder 사용
- **NOT TESTED:** Oracle 저장·rollback·UNIQUE 경쟁·HTTP·실제 인증·세션·CSRF

### MemberService 최종 보완 검증

- **검증일:** 2026-12-22 / 4-4-5-8
- **컴파일:** `compileJava compileTestJava` BUILD SUCCESSFUL in 1m 11s
- **최종 결합:** BUILD SUCCESSFUL in 11s, Service 15/15와 DTO 8/8, 총 23/23 PASS
- **최종 XML:** Service tests=15/failures=0/errors=0/skipped=0/time=2.826s; DTO tests=8/failures=0/errors=0/skipped=0/time=0.311s
- **빌드:** `build -x test` BUILD SUCCESSFUL in 28s
- **추가 검증:** 이모지 포함 15·128·129 코드 포인트, 실제 변경 객체·save 인자·응답, updatedAt 변경/유지, 동일 email 중복 조회 미호출, 비밀번호 실패 3경로 저장·해시 변경 없음, ID 0·음수 및 ADMIN 허용
- **검증 방식:** mock 기반. 운영 `MemberService`는 이번 보완 작업에서 수정하지 않음
- **NOT TESTED:** Oracle·실제 transaction·lock·UNIQUE 경쟁·HTTP·인증·세션·CSRF

### MemberController 격리 HTTP 검증

- **검증일:** 2026-12-22 / 4-4-6
- **컴파일:** `compileJava compileTestJava` BUILD SUCCESSFUL in 9s
- **Controller 단독:** tests=10, failures=0, errors=0, skipped=0, time=2.357s
- **최종 회귀:** Controller 10 + Service 15 + DTO 8 = 33/33 PASS, BUILD SUCCESSFUL in 33s
- **비접속 빌드:** `build -x test` BUILD SUCCESSFUL in 9s
- **PASS:** 4개 매핑, 201/200, DTO 변환과 Service 위임, 요청 속성 회원 ID 전달, 400·401·403·409, malformed JSON 400, snake_case 7개 응답 필드, 비밀번호·해시 제외, 비밀번호 URL 미매핑 404
- **NOT TESTED:** 실제 SecurityFilterChain, HttpSession, CSRF, Oracle 저장·조회·트랜잭션, 전체 테스트 모음
- **검증 방식:** standalone MockMvc + mock `MemberService`; 실제 인증 성공을 의미하지 않음

### MemberService 실제 Oracle 통합 검증

- **검증일:** 2026-12-22 / 4-4-7
- **전용 실행:** BUILD SUCCESSFUL in 17s, TEST_EXIT_CODE=0
- **XML:** tests=7, failures=0, errors=0, skipped=0, time=9.397s
- **PASS:** `HEARINGHEALTHCARE_TEST`·CURRENT_SCHEMA·FREEPDB1, 실제 Service Bean/Repository, IDENTITY, commit·독립 재조회, rollback, Oracle UNIQUE, 비관적 잠금 대기·해제, 동시 중복 1승 1패, Argon2id 저장·matches, 수정/no-op, 비밀번호 실패 원자성
- **복구 PASS:** 매 테스트 전후 기존 회원 ID 집합 일치 및 `m47_` 실행 prefix 잔존 0건
- **회귀:** DTO 8 + Service 15 + Controller 10 = 33/33 PASS, failures=0, errors=0, skipped=0, BUILD SUCCESSFUL in 33s
- **빌드:** `build -x test` BUILD SUCCESSFUL in 7s
- **NOT TESTED:** 실제 SecurityFilterChain·HttpSession·CSRF·비밀번호 변경 HTTP, 회원 탈퇴, 동시 UNIQUE 실패의 정확한 HTTP 409 변환
