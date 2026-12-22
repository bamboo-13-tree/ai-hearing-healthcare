# 실행 및 배포 가이드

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
