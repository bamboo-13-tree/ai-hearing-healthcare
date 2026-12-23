# 실행 및 배포 가이드

## 11단계 최종 빌드·실행 및 제출 안내

### 필수 환경과 새 작업공간 준비

- Windows 10 Pro 22H2, JDK 21, Gradle Wrapper 9.9.3, Node 24.22.2/npm 11.19.1, React 19.3.1/Vite 8.4.0, Oracle 26ai FREEPDB1, Python 3.12.10, 외부 Apache Tomcat 11.0.25, Ollama 현재 설치 0.40.25(gemma3:4b), 기존 Python 및 Java 의존성을 확인했다. 설치 링크/관리 방식은 기존 승인 환경을 유지한다. 새 PC에서 아래 설치 및 복제 후 재현 절차 전체를 직접 수행하지 않았으며 설치 검증은 NOT TESTED.
- 사용자가 GitHub 접근 권한을 가진 환경에서 private 저장소를 복제한다. 프로젝트 루트에서 `npm ci`, `.venv`가 없는 경우 `python -m venv .venv`, `.\.venv\Scripts\python.exe -m pip install -r python/requirements.txt`, `.\.venv\Scripts\python.exe -m pip check`를 사용한다. 기존 가상환경의 설치 버전과 `pip check`는 실제 확인했다. 패키지를 임의 업그레이드하지 않는다.
- Oracle 26ai 리스너 localhost:1521/FREEPDB1. 승인된 신규 빈 개발 스키마를 DB 관리자와 별도 구성해야 하는 경우 SQL Developer에서 연결한 스키마/PDB를 확인하고 동결 `database/schema.sql`을 최초 한 번만 적용한다. `database/data.sql`은 현재 실행 SQL 없음. 현재 개발/테스트 스키마에는 재실행하지 않는다. `ddl-auto=validate`, `spring.sql.init.mode=never` 유지. 개발 계정은 application.properties의 설정, 비밀값은 `HEARING_DB_PASSWORD` 환경변수 사용. 테스트는 `HEARINGHEALTHCARE_TEST`·`FREEPDB1` 및 `HEARING_TEST_DB_PASSWORD` 전용, 운영 데이터 변경 금지. 비밀번호는 사용자 SecureString 입력 및 실행 프로세스 환경으로만 전달한다.

### 모델 준비 및 재현

- Ollama 서버가 설치 및 시작된 환경에서 `ollama list`로 `gemma3:4b` 존재 확인. 모델이 없는 새 환경의 `ollama pull gemma3:4b`는 사용자 설치 절차이며 이번 실제 실행에서는 기존 모델 ID 68ceab7e468a를 사용한다. Ollama는 localhost:11434에서 실행한다.
- Git에는 교육용 CSV 7개와 생성·학습 코드만 포함한다. 로컬 Joblib·metadata.json은 Git 제외 대상이다. 새 복제 환경의 모델 버전 디렉터리가 없고 FastAPI 및 Ollama 추론이 동작하지 않는 상태에서 아래 명령을 순서대로 실행한다. 이미 있는 모델 버전은 train 코드가 보호하므로 그대로 유지한다. 기존 데이터셋 출처/Feature/버전 및 seed 학습·검증·테스트 분리가 재현 기준이며 다른 런타임 환경의 바이너리 SHA가 동일하다고 보장하지 않는다.

```powershell
.\.venv\Scripts\python.exe -m python.machine_learning.supervised.train
.\.venv\Scripts\python.exe -m python.machine_learning.unsupervised.train
```

- FastAPI의 모델 파일·CSV SHA-256 및 feature schema/모델 버전 검증을 통해 로딩한다. 현재 7개 모델 실제 학습·평가·추론 및 SHA 7/7 검증 완료. 설치부터 전체 재학습은 새 환경에서 수행할 절차이며 이번 기존 7개 모델을 재학습하지 않았다.

### 개발 실행과 배포 빌드

1. Oracle 및 Ollama 서비스 실행/기동 확인. 프로젝트 루트에서 `.\.venv\Scripts\python.exe -m uvicorn python.main:app --host 127.0.0.1 --port 8000 --workers 1 --no-access-log` 실행. CPU 우선, AI·ML 동시 실행 1 및 모델 캐시 1 유지.
2. 개발용 실행은 SecureString으로 개발 계정 비밀번호를 읽고 `HEARING_DB_PASSWORD`를 해당 프로세스에만 설정 후 `.\gradlew.bat bootRun` 실행(기존 루트 설정). 별도 터미널에서 `npm run dev`, `http://localhost:5174` 접속. Vite /api 프록시가 8088로 연결한다. 종료 시 해당 터미널 Ctrl+C 및 환경변수 제거. 비밀번호를 명령 인수·파일·Git에 기입하지 않는다.
3. 최종 WAR는 `.\gradlew.bat --no-daemon bootWar` 실행. `reactBuild`/`processResources`가 dist를 build generated static에 포함한다. `build/libs/hearinghealthcare-0.0.1-SNAPSHOT.war`를 사용한다. plain WAR와 plain JAR는 보조 산출물이며 주 배포 파일은 Boot WAR이다. Vite dev server 없이 배포 UI가 Spring/Tomcat 8088에서 제공된다.
4. 외부 Tomcat 11.0.25는 승인된 별도 CATALINA_BASE를 준비하고 지정된 빈 ROOT 컨텍스트에 WAR를 `ROOT.war` 이름으로 배치한다. 기존 ROOT 앱이나 서버 설정을 덮어쓰지 않는다. ROOT(`/`)에서 React Router와 `/api`가 일치한다. HTTP connector 8088, 필요한 기존 `CATALINA_HOME`/`JAVA_HOME` 및 DB 연결 환경변수 지정. `catalina.bat run`으로 실행, `catalina.bat stop`으로 정상 종료. 테스트용 스크립트는 isolated CATALINA_BASE, loopback 8088, shutdown 18005 사용. WAR의 WarLauncher 실행 방식 `java -jar build/libs/hearinghealthcare-0.0.1-SNAPSHOT.war`도 구성되어 있으나 실제 외부 Tomcat 실행과 구분한다. HTTPS 공개 환경은 별도 보안 검증 후 배포.

### 실제 배포 산출물 확인

- 현재 최종 Boot WAR `build/libs/hearinghealthcare-0.0.1-SNAPSHOT.war`, 71,091,788 bytes, SHA-256 `96f6411abf1d4d8e3a2bf625b096836e636e7036d909affd34bff3660deb31e1`; plain WAR 59,345,790 bytes, SHA `e5475195c7f25784d54551f6c4cc4e2ac3d56c782c794e3575229b5c09999baa`; plain JAR 449,886 bytes, SHA `e95781a94e3f4825c57879089effa33ab3ec7c72ce750f6475978d68d39c4f9c`. 생성물을 변경하거나 다시 빌드하면 SHA를 재확인한다.
- 외부 패키지 실제 검증은 아래 단일 PowerShell 명령 실행, 테스트 계정 비밀번호 한 번 입력, PACKAGED_BROWSER_READY 표시 후 Codex 실제 브라우저 확인. 테스트가 동일 WAR의 ROOT.war 복사본 SHA, 실제 앱 스키마/PDB 로그, 독립 연결 보호를 확인한 후 DML 수행한다. 16개 count 및 해시 복구와 종료를 검증한다. 2026-12-23 16:41 KST 실제 외부 ROOT.war 실행 1/1 PASS, 44.665초, Gradle 53초, 브라우저 8088 화면/상품 및 로그인 새로고침, 16개 count/hash 복구 및 shutdown 로그 확인. 주 WAR 복사본 SHA 일치. 외부 Tomcat 공유 lib에 기존 ojdbc11 23.9.0.25.07 및 WAR ojdbc17 23.26.3.0.0가 확인되었고 드라이버 세부 런타임 로딩 버전은 별도 계측하지 않았다. 종료 시 Oracle JDBC ThreadLocal 제거 미확인 SEVERE 3건(부분 해결 ERR-084), 실제 JVM 종료 완료. 동일 JVM의 hot redeploy는 미검증이며 검증된 전체 종료 방식을 사용한다. 빌드 산출물 테스트 로그는 Git 제외.

```powershell
& 'C:\HearingHealthcare\hearinghealthcare\src\test\PackagedWarVerification.ps1'
```

### 시연 준비 및 안전한 백업

- 1) 공개 조회 및 회원가입·로그인, 2) 자신의 보청기/설정/사용·상태/검사·결과/피드백/문의 CRUD, 3) AI 개인 데이터 조회(9개 Action 범위, 소유 대상 한 개/여러 개/없음), 4) 지도학습 4종(교육용 소음, 청력 변화, 설정 추천, 고장 감지) 및 결과·추천 확인, 5) 비지도 3종(청력 패턴, 생활환경, 비정상 사용), 6) 로그아웃/관리자 상품·공지·FAQ·회사 정보·문의 답변 및 상태 검증, 7) 승인된 시연용 시험 회원만 탈퇴/정리. 7종 분석 필요 데이터: 동일 귀 4주파수 검사 2세트(30~180일 간격), 승인 범위 기기 DEMO_A/B 및 설정, 상태 이력 24시간, 21일 이상 실제 관측일(30일)과 완료된 분석 대상일. 실제 시연 영상 촬영/사용자 발표와 개인 학습은 후속 작업.
- 최종 사용자 Commit/Push 후 읽기 전용 `git archive --format=zip --output build/hearinghealthcare-source.zip HEAD`로 승인된 추적 소스/문서/CSV/DDL만 보관할 수 있다. 별도 승인된 백업 위치에 최종 WAR와 SHA, 확정 개발계획서, 선택적으로 교육용 Joblib+metadata 7개를 저장. 모델은 재현 절차 제공, Git 제외. 실제 DB/회원 개인정보/해시 원문·비밀번호·로그·가상환경·node_modules·캐시를 제출 자료에 포함하지 않는다. 테스트 스키마는 유지하며 데이터 삭제/초기화/재생성을 수행하지 않는다. 실제 제출 및 백업 복사본 생성은 사용자 최종 제출 범위에서 수행.
- 문제 해결: Oracle 스키마/환경변수 보호(HEARING_TEST_DB_PASSWORD null/blank), 포트 점유/Vite lock(ERR-063/070), 모델 hash·version·Feature 이름 불일치(ERR-074/077), 실행 중 AI/ML 429/503와 종료 불명 보수적 잠금, ROOT context/API 경로 검토. 상세 실제 오류는 TROUBLESHOOTING.md와 PROGRESS.md 참조.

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
- 이전 개발 단계 당시 WAR 패키징 검증은 후속 단계 대상이었으며 위 11단계에서 빌드 및 ROOT 배포를 진행한다.

## 1. 목적 및 작성 기준

확정 환경과 실제 확인한 실행·배포 절차를 구분한다. 비밀값은 환경변수 이름만 기록한다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

위 단계별 실제 검증 및 11단계 실행/배포 준비 기록을 유지한다. 미완료 환경 실행은 실제 결과 확인 후 갱신한다.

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
