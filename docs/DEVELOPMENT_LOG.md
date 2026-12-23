# 개발 과정

## 11단계 최종 빌드 및 제출 준비 (2026-12-23)

- COMMIT-025 d690529f71a4e25b73a73220d279235c78c310f6 반영 확인. Vite generated static 포함 WAR/허용 UI forwarding 및 GET/HEAD 보호, 테스트 실행 스크립트·회귀. 실제 React/Gradle 빌드, Java 37/37, React 11/11, Python 15/15, 7개 모델/CSV 해시 7/7 PASS. 실행/설치·모델 재현·백업·시연/회고 문서 보완, 최초 실제 외부 WAR Oracle 검증 대기.
- 16:41 KST 실제 외부 Tomcat 11.0.25 ROOT.war 배포·브라우저/정적·CRUD/인증/AI·ML·Oracle 1/1 PASS. 동일 WAR SHA/16개 count/hash 복구/유효 shutdown 및 프로세스 종료 확인. Oracle JDBC ThreadLocal 종료 경고 3건은 부분 해결 ERR-084로 기록, 운영 코드/의존성 변경 없음. 11단계 완료·COMMIT-026 필요.

## 9~10단계 통합 검증 준비 (2026-12-23)

- COMMIT-024 60ce5a5943c25b1b6d636d3dfaf6fe382d9f82f6 확인. 기존 1~8단계 실제 검증 결과 유지. 필수 누락 범위의 Oracle E2E·데이터 해시·독립 UNIQUE·자원 수집용 테스트 준비 및 컴파일, Java 38/38 및 실제 HTTP 장애 fixture 2/2, Python 15/15·React/Gradle 빌드 PASS. 최초 신규 실제 Oracle/브라우저 실행 및 COMMIT-025 판단 대기.
- 13:24 KST 사용자 Oracle 스크립트 실행 및 Codex 실제 React E2E 완료, 최신 XML 1/1 PASS, suite 263.825초, 실제 Gradle daemon BUILD SUCCESSFUL in 4m 33s. 7개 모델 저장/공존, UNIQUE 3종 rollback 및 AI 읽기 전용, fixture 51개/16개 테이블 데이터 해시 복구, 실제 자원·HTTP 측정 확인, 9~10단계 완료·COMMIT-025 필요.

## 8단계 비지도학습 통합 개발 (2026-12-23)

- COMMIT-023 SHA e6d3dd51df4834a83b15b5d84e508528f3c91e7c 및 origin/main 일치 확인. 사용자 승인된 3종 분석의 합성 CSV 생성·학습·평가·저장/예측, 기존 단일 캐시 및 API/저장 구조 확장, React 화면 연결. 실제 Python/Java/HTTP/브라우저 fixture 및 빌드 PASS. 결과는 TEST_RESULTS.md와 PERFORMANCE.md, 오류는 TROUBLESHOOTING.md에 기록. 신규 Oracle 테스트 컴파일 성공, 당시 실제 실행/복구 대기 및 COMMIT-024 보류.
- 11:54 KST 사용자 실제 Oracle HTTP 1/1 PASS(Gradle 1m 56s, XML 107.792초). Codex가 3종 비지도학습 및 소음 모델 저장·중복·rollback·AI/ML 경합, 16개 테이블 fixture 복구와 모델/CSV 해시를 대조했다. 실제 Oracle BLOCKED 해제, 8단계 완료·COMMIT-024 필요. 최종 확인은 관련 MD 갱신만 수행했다.

## 2026-12-23 — 7단계 지도학습

- COMMIT-022 반영 확인. 합성 CSV 4개 및 4개 scikit-learn 모델 순차 학습/평가, 메타데이터 및 Joblib 재로딩 검증. Spring 분석 요청/스냅샷/결과 검증/중복 및 원자 저장, FastAPI 내부 모델 API/공통 실행권·단일 캐시, React 개별 분석 화면 구현.
- 실제 FastAPI 모델 HTTP 4/4, AI/ML 경쟁 차단, 실제 React 소음 분석 fixture PASS. 비DB 회귀 및 Oracle 통합 테스트 컴파일 확인. 사용자 실제 Oracle 실행 1/1 PASS(Gradle 2m 27s, suite XML 138.178초), 4종 분석·추천 저장/중복/rollback·AI 연동 및 16개 테이블 fixture 복구 확인. ERR-074~076 및 ERR-055·068 기록 유지, ERR-075 근본 원인 미확정. 7단계 완료 및 COMMIT-023 필요.

### 대상 자동 선택 보완

- 사용자 정책 승인 후 4개 필수 ID Action에 Spring 후보 0/1/복수 처리, 명시 ID 검증, 요청에 따른 구체적 Ollama Schema, React 안내를 보강했다. Java 20개·Python 8개·React/Gradle 빌드 PASS. Oracle assertion 보강 및 컴파일 PASS 후 사용자 실제 실행 1/1 PASS(Gradle 4m 45s, XML 277.010초). 9개 Action, 자동 선택/권한, 16개 테이블 count/fixture 정리 확인. ERR-073 해결 확인, 6단계 완료 및 COMMIT-022 필요.

## 2026-12-23 — 6단계 AI Agent

- COMMIT-021 반영 확인 후 기존 AI Java placeholder 및 Python main.py를 구현했다. 9개 기존 읽기 Service 재사용, USER 보호 /api/ai/chat, 내부 FastAPI 2단계, 상태 관리 및 Ollama 구조화 응답, React 질문·답변 화면.
- 실제 Ollama 9개 분류, 한국어 답변, SQL 삭제 요청 차단, 동시 429 확인. 비DB Service/Security 14개·Python 6개·최종 브라우저 fixture 1개·React/Gradle 빌드 PASS. 실제 Oracle HTTP 1개 테스트 컴파일 PASS 후 대상 선택 보강 및 최종 검증 완료. 상세 assertion과 성능은 TEST_RESULTS.md/PERFORMANCE.md 참조.
- 실제 오류 기록 ERR-037·068 갱신, ERR-071·072 해결. 다음 7단계 미착수.

## 2026-12-23 — 5단계 로그인·인증·권한

- COMMIT-020 SHA `1380bd131184d97f6fd638c42c893559257a1f51` 확인. Spring Security 인증/권한·세션·CSRF, 로그인 실패 제한, 비밀번호 변경 및 탈퇴 commit 후 모든 세션 폐기, 관리자 상품 전체 조회 및 React 인증 흐름을 구현했다.
- 실제 보안 필터 비DB 테스트 및 기존 Member 회귀 51개 PASS, Spring Boot 비DB 브라우저 fixture 및 Java HTTP 쿠키 검증 별도 2/2 PASS, React 계약 11/11 및 React/Gradle 빌드 PASS. ERR-063 실제 프록시 연결 해결, 신규 시험 오류 ERR-064~068 해결. 테스트 전용 Oracle HTTP 3개 컴파일 PASS, 실행 결과 대기 상태다.
- 사용자 02:54 KST 재실행 Oracle HTTP 3/3 PASS(BUILD SUCCESSFUL in 20s, XML 11.439초). ERR-069·070 실제 재검증 해결, 데이터 복구 확인, 5단계 최종 완료 및 COMMIT-021 필요. 최종 확인에서는 기존 코드·테스트·빌드 변경이나 재실행을 하지 않았다.

## 2026-12-23 — 4-17~4-20 React CRUD 및 통합 확인

- COMMIT-019 반영(HEAD=origin/main `5280116cb0136f8cbca40329c572709488b41e83`) 확인 후 기존 App.jsx에 라우팅 및 화면을 연결했다. 공개, 회원 및 관리자 화면, API 요청, 오류와 상태 처리 및 테스트용 공개 HTTP fixture를 구현했다.
- 계약 및 HTTP fixture 11/11 PASS, React 빌드 569ms 및 Gradle 비접속 빌드 1분 11초 PASS. 실제 Spring Boot 미기동·Oracle 환경변수 부재로 실서버 HTTP는 BLOCKED. 기존 Oracle 증거 확인 및 사용자 승인에 따른 테스트 스키마 삭제 유보.
- 사용자 승인으로 실제 공개 HTTP와 관리자 상품 전체 조회를 5단계로 이관하여 현재 승인 범위를 완료했다. ERR-063 부분 해결 기록 및 COMMIT-020 필요.

## 2026-12-22 — 4-16 회원 탈퇴

- COMMIT-018 SHA `d4370a91b952ea7a4e8b73f871f292760e4a732a` 및 origin/main 일치, 작업 시작 clean을 확인했다.
- MemberController의 DELETE /me와 MemberService의 본인 USER 검증, 부모 잠금, 순차 삭제 및 flush를 구현했다. 기존 Repository Query Method를 재사용했다.
- 기존 Member 테스트에 생성자 의존성과 HTTP 탈퇴 검증을 반영하고 탈퇴 Service 및 Oracle 테스트를 추가했다. 비DB 39/39 PASS, 최종 비접속 빌드 PASS. 실제 Oracle 5개 및 fixture 복구는 비밀번호 미전달로 BLOCKED. COMMIT-019는 필수 Oracle 검증 확인 후 판단한다.
- 22:24 KST 사용자 실제 Oracle 5/5 PASS(BUILD SUCCESSFUL in 16s, XML 8.976초), Codex가 테스트 assertion과 fixture 복구 및 전체 16개 테이블 행 수 일치 근거를 대조했다. BLOCKED 해제, 4-16 최종 완료 및 COMMIT-019 필요. 최종 확인에서는 기존 코드·테스트·빌드를 변경하거나 재실행하지 않았다.

## 2026-12-22 — 4-11~4-15 통합 구현

- COMMIT-017 실제 HEAD와 원격 추적 ref 일치 및 작업 시작 clean 확인. 공지/FAQ/회사 소개, 문의/답변 상태 전이, 분석 조회·삭제 및 추천 조회의 DTO·Service·Controller·정렬 Query Method와 비DB/Oracle 테스트를 작성했다.
- 비DB 19/19 PASS, 추가 참조 검증 보강 후 Service 9/9 PASS. Oracle 테스트 7개를 컴파일했으며 비밀번호 미전달로 실행 BLOCKED. 실제 검증 대응 및 후속 확인은 `TEST_RESULTS.md`를 참조한다.
- 21:49 KST 사용자 실제 Oracle 7/7 PASS, XML 8.875초 및 fixture 복구 assertion 확인. BLOCKED 해제, 4-11~4-15 완료, COMMIT-018 필요. Codex는 최신 실행 증거와 코드 대조 및 관련 MD만 갱신했다.

## 2026-12-22 — 4-6~4-10 통합 구현 및 비DB 검증

- 6개 Entity 범위의 5개 Service·Controller, 19개 DTO와 HearingTestResult Repository 중복/잠금 Query Method를 구현했다.
- 설정 참조 제한, 사용 시간 겹침, 상태 관리자 검증·정정, 청력검사 부모/자식 원자성, 결과 UNIQUE, 피드백 동일 보청기 참조 정책을 적용했다.
- 신규 비DB 16/16 및 Member·HearingAid 포함 68/68 회귀, `build -x test`를 통과했다.
- 후속 계약 대조에서 숫자 scale 차이 no-op 및 검사 결과 중복 오류 코드를 보정했고 신규 비DB를 17/17로 재검증했다. Oracle 테스트에 구체적 제약 위반, 실제 사용 기록 경합 및 대상 테이블 복구 assertion을 보강해 컴파일했다.
- Oracle 통합 테스트 3개는 작성·컴파일했으며 환경변수 부재로 실제 실행하지 않았다. 개발 DB 접속과 DML은 없었다.
- ERR-060 테스트 코드 계약명 불일치를 수정하고 동일 범위 재실행으로 해결 확인했다.

### 후속 Oracle 결과 확인 (2026-12-22 20:52 KST)

- 사용자가 테스트 전용 Oracle 실행을 완료했다. 실제 XML/HTML 3/3 PASS 및 fixture 복구 assertion을 Codex가 대조했다. 환경변수 부재 BLOCKED 해제.
- 확인된 실행 근거와 미검증 시나리오는 `TEST_RESULTS.md`에 기록했다. COMMIT-017은 남은 필수 시나리오 확인 후 판단하며 이번에는 관련 MD만 갱신했다.

### 필수 검증 보강 후속 승인 (2026-12-22 21:05 KST)

- 기존 Service·Controller·Oracle 테스트 3개 파일에 누락 검증을 보강했다. Service/Controller 23/23 PASS, Oracle 신규 4개 컴파일 PASS, 환경변수 부재로 신규 Oracle 실행 BLOCKED. 운영 Java 변경은 없으며 실행 결과와 assertion은 `TEST_RESULTS.md`에 기록했다.

### 최종 완료 (2026-12-22 21:16 KST)

- 신규 Oracle 보강 테스트 사용자 실제 실행 4/4 PASS, XML 7.258초, fixture 복구 확인. 별도 실행 합산 Oracle 7/7 및 비DB 29/29 PASS로 앞선 필수 미검증 항목을 해소했다. 4-6~4-10 최종 완료, COMMIT-017 필요. Codex는 실제 코드와 XML/HTML을 대조하고 관련 문서만 갱신했다.

## 2026-12-22 — 4-5-2 HearingAid CRUD 구현 및 검증 완료

- 사용자 파일 경로·import 수정을 실제 컴파일로 확인하고 승인된 HearingAid Repository·DTO·Service·Controller와 테스트를 구현했다.
- 비DB 19/19, Member 포함 회귀 52/52, 비접속 빌드와 테스트 컴파일을 통과했다.
- 사용자 실제 Oracle 실행은 5/5 PASS, BUILD SUCCESSFUL in 15s, TEST_EXIT_CODE=0이다. 테스트 전용 스키마 보호, CRUD·rollback·참조 6종·Product 상태 경쟁·fixture 정리를 검증했다.
- 최초 환경변수 null/blank 중단은 ERR-051 재발로 갱신했고, 단일 PowerShell 블록 재실행으로 해결했다.

## 1. 목적 및 작성 기준

날짜별 실제 작업과 진행 이력을 기록한다. 현재 단계 요약은 PROGRESS.md에서 관리한다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

실제 개발 및 검증 과정에서 확인된 기록을 아래에 누적 관리한다.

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
- **Git 반영 상태:** 작업 당시 미반영 상태였으며 이후 COMMIT-008 및 COMMIT-009를 통해 Product CRUD 구현·검증 및 관련 기록을 반영하였다. 상세 Commit SHA와 Push 상태는 PROGRESS.md 제4장을 참조한다.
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
- **Git 반영 상태:** 작업 당시 미반영 상태였으며 이후 COMMIT-008 및 COMMIT-009를 통해 Product CRUD 구현·검증 및 관련 기록을 반영하였다. 상세 Commit SHA와 Push 상태는 PROGRESS.md 제4장을 참조한다.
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
- **Git 반영 상태:** 2026-12-18 COMMIT-010 반영 완료. Commit SHA는 `024a110a3c6e0381c364264d1cc123af672fb5f2`이며 로컬 HEAD, origin/main 및 실제 원격 HEAD 일치를 확인하였다.
- **다음 작업:** 사용자 승인 후 4-4-2-5에서 최종 정책과 설정 확정

### SecurityConfig Argon2id 적용 및 실제 Bean 검증

- **작업일:** 2026-12-18
- **개발 단계:** 4-4-2-6
- **작업 목적 및 승인 범위:** 기존 BCrypt 기반 DelegatingPasswordEncoder를 승인된 Argon2id 설정으로 교체하고 실제 Spring Bean을 DB 없이 검증
- **실제 수행 작업:** `SecurityConfig` import·Bean 생성식 교체, 최소 AnnotationConfig Context 테스트 3개 추가, BCrypt 경로와 의존성 선택 재확인
- **변경 파일:** `SecurityConfig.java`, `SecurityConfigArgon2IntegrationTests.java`, 진행·개발·기여도 문서
- **실행 명령 및 결과:** 전용 테스트 BUILD SUCCESSFUL in 35s, tests=3/failures=0/errors=0/skipped=0/time=1.116s; dependencyInsight 각 6초 PASS; `build -x test` 31초 PASS
- **미완료·차단 사항:** 회원 입력 정책, Oracle 저장, 실제 로그인·세션·HTTP 인증은 후속 단계
- **관련 기록 참조:** `PROGRESS.md` 25장, 후속 `docs/TEST_RESULTS.md`·`docs/SECURITY_AND_INTEGRITY.md` 사용자 정리 대상
- **Git 반영 상태:** COMMIT-011 후보, 사용자 반영 전
- **다음 작업 및 후속 결과:** ChatGPT 결과 검토와 문서 정리 후 COMMIT-011을 완료하였다. 2026-12-21 IntelliJ IDEA를 통한 Push 및 원격 반영 검증을 완료하였으며, 이후 사용자 승인에 따라 Member 상세 명세 확정과 DTO 구현을 진행하였다. 상세 Git 반영 결과는 PROGRESS.md 제4장을 참조한다.

### Member DTO 입력값 검증 구현

- **작업일:** 2026-12-21
- **개발 단계:** 4-4-4
- **작업 목적 및 승인 범위:** 기존 Member DTO 기본 구조를 유지하면서 요청 DTO 4개의 JSON 구조 검증 및 전용 테스트 구현
- **실제 수행 작업:** 허용 필드·필수 필드·명시적 null·문자열 자료형 검증, PATCH 빈 객체 거부, 비밀번호 원문 보존, 응답 직렬화 검증
- **변경 파일:** Member 요청 DTO 4개, `MemberDtoValidationTests.java`, 관련 진행·명세·검증·학습 문서
- **실행 명령 및 결과:** 컴파일 PASS, 전용 테스트 8/8 PASS, `build -x test` 10초 PASS
- **미완료·차단 사항:** Member 업무 검증, Service·Controller, Oracle 저장, 인증·세션 NOT TESTED
- **다음 작업:** 사용자 및 ChatGPT 검토 후 4-4-5 Member Service 구현 범위 확정

### MemberService 상세 업무 로직 구현

- **작업일:** 2026-12-22
- **개발 단계:** 4-4-5
- **실제 수행 작업:** 회원가입·본인 조회·이름/이메일/비밀번호 변경, 문자 범위·Unicode·Argon2id·중복·lock·no-op 검증 구현
- **변경 파일:** `MemberService.java`, `MemberServiceTests.java`, 관련 문서
- **실행 결과:** 컴파일 10초 PASS, Service 단독 14/14 PASS, Service+DTO 22/22 PASS(34초), `build -x test` 10초 PASS
- **미완료:** Oracle·실제 트랜잭션·HTTP·인증·세션 및 동시 UNIQUE 오류 변환
- **다음 작업:** 사용자와 ChatGPT 검토 및 오류 문서 사용자 반영 후 Commit 판단

### MemberService COMMIT-013 전 테스트 보완

- **작업일:** 2026-12-22 / 4-4-5-8
- **목적:** 운영 코드를 유지하면서 코드 포인트 경계, 변경 객체·응답·updatedAt, no-op, 비밀번호 실패 경로, ID·역할 검증을 강화
- **변경 파일:** `MemberServiceTests.java` 및 검증 결과 관련 문서
- **최종 결과:** 컴파일 1분 11초 PASS, Service 15개+DTO 8개 총 23/23 PASS(11초), `build -x test` 28초 PASS
- **미완료:** 실제 Oracle·rollback·lock·UNIQUE 경쟁·HTTP·인증·세션 검증

### MemberController 상세 구현 및 검증

- **작업일:** 2026-12-22 / 4-4-6
- **작업 목적 및 승인 범위:** 회원가입·본인 조회·이름 변경·이메일 변경 HTTP 진입점을 구현하고 비밀번호 변경 매핑은 보류
- **실제 수행 작업:** 4개 매핑, DTO 변환, `verifiedMemberId` 전달, 201/200 응답 및 격리 MockMvc 10개 검증
- **변경 파일:** `MemberController.java`, `MemberControllerTests.java`, 관련 문서
- **실행 명령 및 결과:** 컴파일 PASS, Controller·Service·DTO 총 33/33 PASS, `build -x test` PASS
- **미완료·차단 사항:** 실제 SecurityFilterChain·세션·CSRF·Oracle·비밀번호 변경 HTTP·전체 test NOT TESTED
- **관련 기록 참조:** `PROGRESS.md` 28장, `docs/TEST_RESULTS.md`
- **Git 반영 상태:** COMMIT-014 `feat: MemberController 구현 및 HTTP 요청·응답 검증`을 2026-12-22 11:03:09 KST Commit, 11:04 KST Push 완료
- **다음 작업:** 4-4-7 Member 실제 Oracle 통합 검증

### MemberService 실제 Oracle 통합 검증

- **작업일:** 2026-12-22 / 4-4-7
- **목적:** 실제 Spring Service Bean과 테스트 전용 Oracle로 Member 기본 CRUD·보안 저장·트랜잭션·동시성·복구 검증
- **변경 파일:** `MemberServiceOracleIntegrationTests.java` 및 관련 문서
- **실제 결과:** Oracle 7/7 PASS(9.397초, BUILD SUCCESSFUL in 17s), Member 회귀 33/33 PASS(33초), `build -x test` PASS(7초)
- **데이터 복구:** 테스트별 기존 회원 ID 집합 일치와 실행 prefix fixture 잔존 0건 assertion PASS
- **초기 실패:** 환경변수 미전달로 7/7 FAIL했으나 DB 접속 전 보호 검사에서 중단; 코드 수정 없이 전달 방식을 바로잡아 해결
- **미완료:** 실제 인증·세션·CSRF·비밀번호 변경 HTTP, 회원 탈퇴, 동시 UNIQUE 실패의 HTTP 409 변환
- **Git 상태:** COMMIT-015 후보, Add·Commit·Push 미수행
