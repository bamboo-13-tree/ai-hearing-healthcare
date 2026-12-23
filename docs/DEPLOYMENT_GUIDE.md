# 실행 및 배포 가이드

## 9~10단계 실제 Oracle 및 React 브라우저 검증 실행

- 2026-12-23 13:24 KST 사용자 실제 실행 후 Codex 브라우저 검증 완료. XML 1/1 PASS·RESTORE_PASS fixture_ids=51 및 실제 Gradle daemon BUILD SUCCESSFUL in 4m33s, 자원 CSV 60행 확인. 종료 후 시험 포트 0·Vite lock 0. 테스트 스키마 유지.

PowerShell에서 아래 한 블록을 실행한다. 기존 테스트 전용 Oracle 계정 비밀번호 입력은 한 번이며, Vite·FastAPI·자원 수집 프로세스가 시작된 이후 Gradle 테스트 프로세스에만 전달한다. 테스트 종료 후 해당 프로세스와 환경 변수를 정리한다.

```powershell
& 'C:\HearingHealthcare\hearinghealthcare\src\test\FinalSystemVerification.ps1'
```

- `FINAL_STAGE BROWSER_READY`를 Codex에 알리면 실제 브라우저 테스트를 계속한다. `build/final-e2e-stage.txt`에는 합성 fixture 아이디 및 진행 단계만 기록한다. 기존 테스트와 마찬가지로 운영 DB를 사용하지 않는다. 시험 중 Gradle을 강제 중단하면 teardown 복구가 확인되지 않으므로 결과는 BLOCKED로 관리한다.
- `BROWSER_READY`: 시스템이 생성한 prefix의 owner 가입(이메일 owner@example.test), 로그인, DEMO/A/LEFT 수동 보청기 등록, 설정 음량 2·소음 감소 1, 날짜 target 13:00~15:00 NOISY 사용 기록 입력. 테스트 전용 fixture 비밀번호는 테스트 클래스의 고정 문자열을 사용한다.
- `BROWSER_MODELS_READY`: 표시된 검사·보청기를 선택해 QUIET 설정 추천, 표시된 기준일 생활환경 분석, 추천 결과 조회. 나머지 5종을 테스트 Java HTTP로 수행한다. `BROWSER_AI_READY`: 브라우저에서 지정된 질문으로 실제 조회 및 한국어 답변 확인.
- `BROWSER_PROFILE_READY`: 이름 `Final fixture changed`, 표시 이메일로 변경, 테스트 고정 변경 비밀번호로 변경. `BROWSER_ADMIN_READY`: 변경 비밀번호로 로그인을 다시 수행하고 로그아웃, 지정 관리자 로그인/제조사 prefix·모델 FINAL·상품 유형 RIC의 시험 상품 등록 및 로그아웃. `BROWSER_WITHDRAW_READY`: owner 재로그인 후 해당 시험 회원 탈퇴.
- `RESTORE_PASS`는 cleanup 및 전체 행 count/hash 확인이며 최종 성공은 별도 Gradle XML 및 TEST_EXIT_CODE=0과 실제 브라우저 결과로 판단한다. 자원 표본은 `build/final-system-resources.csv`에 기록하며 빌드 산출물은 Git 제외.

## 5단계 테스트 전용 HTTP 통합 실행

- 테스트 전용 Oracle은 `HEARING_TEST_DB_PASSWORD`를 프로세스 환경변수로만 전달하고 개발용 DB 대체를 금지한다. 실제 HTTP 테스트 클래스 `AuthOracleHttpIntegrationTests`는 8088의 embedded Spring Boot와 test-only 동적 DataSource 설정, 스키마/PDB 검증 후 fixture DML을 수행한다.
- 5174·8088이 비어 있는지 먼저 확인한 후 5174에는 `node node_modules/vite/bin/vite.js --host 127.0.0.1 --bypass-lock`로 Vite를 별도 실행한다. 기존 strictPort 설정을 유지하고 종료 후 남는 생성 lock을 방지한다. Java HTTP 클라이언트는 127.0.0.1 및 HTTP/1.1을 사용하며 Vite 루트 HTML 요청은 Accept: text/html, API는 Accept: application/json을 사용한다. 해당 HTML 200 및 lock 미생성/종료 후 포트 해제를 실제 확인했다.
- `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.AuthOracleHttpIntegrationTests"`는 실제 Oracle 실행 대상이다. 5174·8088이 비어 있는지 확인하고 테스트 종료 후 자체 Vite 프로세스와 비밀번호 환경변수를 정리한다. 2026-12-23 사용자 후속 실행 3/3 PASS 및 실제 HTML/프록시 검증을 확인했다.

## React CRUD 개발 실행 (2026-12-23 실제 확인)

- 프로젝트 루트에서 `npm run dev` 실행 후 `http://localhost:5174` 접속. 기존 proxy는 `/api`를 8088로 전달한다. Spring Boot는 확정 Oracle 설정과 인증 정책이 준비된 후 실행하며, 이번 단계는 개발용 DB로 대체하지 않았다.
- `npm run build`로 Vite dist 생성. `node --test src/test/react/crud-contract.test.js`는 비접속 실행. `node --test src/test/react/public-proxy.test.js`는 Vite가 실행 중이고 8088이 비어 있을 때만 사용하며 테스트 전용 읽기 fixture를 기동/종료한다.
- WAR의 React 정적 파일 패키징 및 외부 Context Path 배포 검증은 후속 배포 단계 대상이다.

## 1. 목적 및 작성 기준

확정 환경과 실제 확인한 실행·배포 절차를 구분한다. 비밀값은 환경변수 이름만 기록한다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

초기 양식만 구성됨. 과거 이력 및 실제 작업 기록은 아직 입력하지 않았다.

## 3. 표준 기록 양식

아래 양식을 복사하여 실제 근거가 확인된 항목을 작성한다. 이 양식 자체는 실제 기록이 아니다.

### [기록 제목]

- **기록일 및 대상 버전:**
- **환경 및 선행 조건:**
- **설치·설정 절차:**
- **환경변수 이름 및 포트:**
- **DB 준비:**
- **실행 순서 및 명령:**
- **빌드·배포 산출물:**
- **실제 실행 확인:**
- **종료·복구 절차:**
- **알려진 제한:**
- **미검증 사항:**
