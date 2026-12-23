# PROGRESS.md — 개발 진행 기록

## 40. 11단계 최종 빌드 및 제출 준비 완료 (2026-12-23)

### 40.1 실제 외부 WAR 최종 실행 (2026-12-23 16:41 KST)

- 사용자 `PackagedWarVerification.ps1` 실행/Oracle 비밀번호 입력, PACKAGED_BROWSER_READY 확인 후 Codex 실제 8088 브라우저 홈·상품 목록 0건·로그인 화면 및 각 새로고침 검증 PASS, Vite 미사용. ROOT.war 배포 복사본과 기존 Boot WAR SHA 동일 `96f6411abf1d4d8e3a2bf625b096836e636e7036d909affd34bff3660deb31e1` (71,091,788 bytes). 실제 Apache Tomcat 11.0.25 로그, 배포 14.311초, Spring 시작 9.198초. HikariCP 실제 연결 Oracle JDBC driver, DB version 23.26.2, HEARINGHEALTHCARE_TEST/FREEPDB1. WAR/exploded WEB-INF/lib ojdbc17 23.26.3.0.0 포함 및 외부 Tomcat 공유 lib 기존 ojdbc11 23.9.0.25.07 존재 확인. 앱에서 로딩된 JDBC 세부 버전 자체는 직접 계측하지 않았다.
- 최신 XML/HTML 16:41:09 KST `PackagedWarHttpIntegrationTests` tests=1, failures/errors/skipped=0, XML 44.665초, 메서드 `actualExternalWarStaticSecurityOracleAndAiMlWithRestore` 44.489초 PASS. 동일 Gradle daemon 로그 16:41:10 BUILD SUCCESSFUL in 53s. 실제 ROOT HTML/JS/CSS, UI route 5개 직접 GET/동일 index, 미존재 asset 404 및 미등록 경로 401, 공개 API·CSRF/비인증 차단, 가입·인증/세션 ID 회전/HttpOnly, 보청기 POST/GET/PATCH, 일반 회원 상품 등록 403, 모델 분석/저장/재조회·동일 ID 200, 실제 Ollama 한국어 fixture 기반 답변, 로그아웃/재로그인/탈퇴·401 PASS. 실제 테스트 스키마 보호 및 복구: 동결 구조 검사, 생성 회원 ID·보청기/분석 결과는 실제 API 검증. 16개 테이블 전후 0행 및 SHA 동일 16/16, fixture 로그인 미존재 확인; nonempty 초기 데이터 복구는 대상 없음, 이전 9~10단계 중간 nonempty 해시/rollback 결과 유지. 스키마 유지.
- 실제 WAR AI API 36.665초, 분석 POST 1552.271ms, 중복 10.300ms. 기존 9~10 system peak 14966.16 MiB, VRAM 999 MiB, 60개 표본·AI 36.531초 유지. 상세 실제 API 시간은 PERFORMANCE.md. 이번 외부 프로세스 메모리 별도 미측정.
- Tomcat 16:41:10 유효 shutdown 수신, HikariCP 정상 종료 16:41:10.773, HTTP stop/destroy, 시험 Tomcat/FastAPI PID 종료·8000/5174/8088/18005 리스너 0·비밀번호 환경변수 Codex 환경에서 부재. 사용자 콘솔 exit code 독립 미확인이나 동일 Gradle 성공 로그/최신 XML 및 실제 서버 종료 확인. 외부 Tomcat의 Oracle JDBC `AutoKeyInfo$1` ThreadLocal 제거 미확인 SEVERE 3건(회원/보청기/분석 INSERT 관련) 실제 관측. 전체 JVM 종료와 DB 복구는 PASS, 동일 JVM 장기 hot redeploy 메모리 누수 여부/근본 원인 미검증·ERR-084 부분 해결. ERR-068 브라우저 비활성 초기화 재발 해결. 전체 84건, 해결 80건, 부분 해결 4건, 해결률 95.24%, 다음 ERR-085. 기존 3건 유지. 승인 없이 드라이버/컨테이너 버전 또는 로딩 정책 변경하지 않았다.
- 개발 및 제출 준비 완료. 실제 제출/시연 촬영/사용자 학습·PDF/면접은 미완료 후속. 실제 신규 환경 설치·실제 HTTPS 운영·운영 Ollama 강제 취소 및 재시작·동일 JVM hot redeploy는 NOT TESTED. 주 제출용 WAR는 실제 외부 방식으로 검증했으며 별도 java -jar 실행 모드는 실행하지 않았다. 최종 관련 MD만 갱신, 기존 모델 및 소스·테스트 추가 수정/재실행 없음.
- COMMIT-026 필요. 신규 2개: `src/test/PackagedWarVerification.ps1`, `src/test/java/kim/boot/hearinghealthcare/PackagedWarHttpIntegrationTests.java`. 수정 20개: build.gradle, PROGRESS.md, README.md, docs/CODE_ANALYSIS.md, CONTRIBUTIONS.md, DEPLOYMENT_GUIDE.md, DESIGN_HISTORY.md, DEVELOPMENT_LOG.md, IMPROVEMENTS.md, INTERVIEW_PREPARATION.md, PERFORMANCE.md, RETROSPECTIVE.md, SECURITY_AND_INTEGRITY.md, STUDY_NOTES.md, TECHNICAL_DECISIONS.md, TEST_RESULTS.md, TROUBLESHOOTING.md, src/main/java/kim/boot/hearinghealthcare/common/WebMvcConfig.java, src/main/java/kim/boot/hearinghealthcare/security/WebSecurityConfig.java, src/test/java/kim/boot/hearinghealthcare/AuthSecurityMvcTests.java. 삭제 0·staged 0. WAR/빌드·모델 14파일·로그·가상환경·개인정보 제외. 추천 메시지 `build: 최종 빌드 및 프로젝트 제출 준비 완료`. 사용자 Git 및 실제 제출 후 학습/코드 분석/면접/PDF/시연 보완.

### 40.2 초기 빌드 및 준비 내역

- COMMIT-025 `d690529f71a4e25b73a73220d279235c78c310f6`, 2026-12-23 16:19:16 KST, 25개, HEAD=origin/main·시작 clean 확인. AGENTS.md 로컬 전체 74,610 bytes/40,746 chars, SHA-256 B4D1D9C8619AA7435238A5B629AE22C4FB76589FE3CADA996B98361BD0025D94, config 131072 bytes 설정 확인. 내부 자동 인식 범위 독립 확인 불가. 개발계획서 로컬 확인 및 제19장 WAR/외부 Tomcat 계약 적용. 별도의 PROJECT_GUIDELINES.md는 지정 프로젝트 및 상위 프로젝트 경로 검색에서 발견하지 못했으며 AGENTS.md B/C/D에 통합된 전체 기준을 적용했다.
- 1~10단계 실제 완료 증거 유지. 기존 Gradle WAR에 React 결과물이 누락되던 배포 작업을 `reactBuild`→`processResources`의 generated static 복사로 연결했다. 기존 WebMvcConfig에 실제 React UI 경로만 index.html forward, 상응하는 GET/HEAD UI·정적 리소스만 허용. 기존 API 인증 및 권한·CSRF 유지. 컨텍스트는 ROOT.war(/)로 일치, 기존 React Router와 API base 계약 유지.
- 실제 `reactBuild bootWar war` 성공 35초, Vite 빌드 455ms, `compileTestJava build -x test` 성공 31초. 실제 AuthSecurityMvcTests 9·MemberControllerTests 13·RemainingCrudControllerTests 6·SupervisedMlTests 6·UnsupervisedMlTests 3 총 37/37 PASS(Gradle 38초), React 계약 11/11, Python AI/ML 15/15, pip check PASS. 7개 모델/CSV SHA 검증 7/7, 기존 모델 재학습 없음.
- 배포 주 산출물 `build/libs/hearinghealthcare-0.0.1-SNAPSHOT.war` 71,091,788 bytes, SHA-256 `96f6411abf1d4d8e3a2bf625b096836e636e7036d909affd34bff3660deb31e1`. Boot WarLauncher, JDK 21, WEB-INF/classes/static/index.html·JS/CSS 각 1개(원본 dist와 바이트 일치), Oracle ojdbc17 23.26.3.0.0 및 provided Tomcat 11.0.27 확인. 외부 설치 Tomcat 11.0.25 버전 정보 확인. plain WAR 59,345,790 bytes, SHA `e5475195c7f25784d54551f6c4cc4e2ac3d56c782c794e3575229b5c09999baa`는 보조 산출물. 당시 실제 외부 ROOT.war 실행 및 복구는 사용자 비밀번호 입력 후 진행 예정이었으며 아래 실제 검증으로 BLOCKED 해제.
- Python 3.12.10, 기존 requirements 설치 일치, Node 24.22.2/npm 11.19.1, React 19.3.1/Vite 8.4.0 확인. 이전 계획 Ollama 0.40.21, 현재 사용자 설치 실제 0.40.25(임의 설치/버전 변경 없음), gemma3:4b ID 68ceab7e468a 3.4 GB 확인. 신규 환경 설치/실제 HTTPS 배포 미검증.
- 추적 파일 241개 및 전체 reachable Git 객체 경로 912개 대상 민감정보 패턴 검토. 21개 역사 blob 후보와 현재 2개 후보는 SecureString/환경변수 참조 또는 비밀값 없는 자리표시 구문으로 확인. 실제 비밀번호·토큰 후보 없음, 제외 경로 추적 0개. 바이너리/metadata 제외 유지. 실제 데이터는 합성 CSV만 사용. 코드·DB 스키마 및 의존성 변경 범위 확인.
- ERR-083 최초 결합 Gradle 명령에서 `-x test`로 실제 테스트 제외됨을 확인하고 별도 실제 회귀 실행 성공으로 해결. 전체 83건/해결 80건/부분 해결 3건/96.39%, 다음 ERR-084. 기존 ERR-013/040/075 근본 원인 미확정 유지.
- 실행·배포, 모델 재현, 시연 및 안전 백업 절차, 18개 기록 영역 확인/누락 문서 보완. 신규 외부 WAR `PackagedWarHttpIntegrationTests`·`PackagedWarVerification.ps1` 작성 및 Java compileTestJava/PowerShell parse PASS. 당시 실제 Oracle/외부 Tomcat 실행 대기였으며 아래 실제 최종 실행에서 완료했다. 실제 제출/사용자 학습 완료는 별도.
- 현재 후보 신규 2개(`src/test/PackagedWarVerification.ps1`, `src/test/java/kim/boot/hearinghealthcare/PackagedWarHttpIntegrationTests.java`), 수정 19개(`build.gradle`, `WebMvcConfig.java`, `WebSecurityConfig.java`, `AuthSecurityMvcTests.java`, PROGRESS.md, README.md, docs/CODE_ANALYSIS.md, CONTRIBUTIONS.md, DEPLOYMENT_GUIDE.md, DESIGN_HISTORY.md, DEVELOPMENT_LOG.md, IMPROVEMENTS.md, INTERVIEW_PREPARATION.md, RETROSPECTIVE.md, SECURITY_AND_INTEGRITY.md, STUDY_NOTES.md, TECHNICAL_DECISIONS.md, TEST_RESULTS.md, TROUBLESHOOTING.md), 삭제/staged 0. Git/index 공백·신규 파일 후행 공백·비밀값 정규식 검사 PASS. 주 WAR 및 전체 빌드 출력, Joblib/metadata, 가상환경/캐시/로그/개인정보 Git 제외. 아래 실제 결과로 Commit 대상 확정.

## 39. 9~10단계 전체 시스템 통합 및 최종 검증 완료 (2026-12-23)

### 39.1 실제 최종 브라우저·Oracle 통합 결과 (2026-12-23 13:24 KST)

- 사용자 PowerShell 실행/비밀번호 입력, `BROWSER_READY` 확인 후 Codex 실제 React 브라우저 조작. 최신 `FinalSystemOracleIntegrationTests` XML/HTML 13:24:31 KST tests=1, failures/errors/skipped=0, suite 263.825초, `actualBrowserSevenModelsUniqueConstraintsAndFullRestore()` 256.005초 PASS. 동일 시각 Gradle daemon 로그 `BUILD SUCCESSFUL in 4m 33s` 직접 확인, HikariCP shutdown 13:24:30.812, 8000/5174/8088 리스너 및 Vite lock 0. 사용자 콘솔 TEST_EXIT_CODE 독립 미확인(빌드 성공 로그와 XML 직접 확인).
- 실제 브라우저 회원가입/로그인, DEMO/A/LEFT 보청기·설정 2/1·사용 기록 NOISY 등록, 지도학습 설정 추천 PROFILE_01/BASIC/2/0·score 0.85, 비지도학습 생활환경 군집 3, 추천 1건 조회, AI 실제 한국어 설정 답변(볼륨 2·소음 감소 1), 이름·이메일·비밀번호 변경/재로그인·로그아웃, 관리자 메뉴/상품 실제 등록, 시험 회원 물리 탈퇴 및 비로그인 UI 확인 PASS. 테스트 Java HTTP로 나머지 5개 ML·필요 기록을 준비·검증, 7종 실제 저장·동일 요청 200/재추론 미호출·타 회원 404, AI 중 ML 429, 일반 회원 상품 등록 403, 비밀번호 변경·탈퇴 후 기존 세션 401 PASS.
- 실제 DML 전 HEARINGHEALTHCARE_TEST/FREEPDB1·동결 구조 16테이블/152컬럼/PK16/FK23/CHECK58/단일 UNIQUE6/복합 UNIQUE1/NOT NULL119/NULL33/DEFAULT14/IDENTITY16/View0 assertion PASS. 실제 ORA-00001 분석키 UNIQUE_ML_ANALYSIS_RESULTS_44, 추천 분석ID UNIQUE_RECOMMENDATIONS_36, 추천키 UNIQUE_RECOMMENDATIONS_39 PASS. UNIQUE rollback/AI SQL 삭제 요구 차단/최종 cleanup 각 16개 데이터 해시와 행 수 일치(48/48); 중간 실제 51개 생성 ID 미존재·3개 fixture 로그인 미존재. 테스트 전 baseline 16개 모두 0행이므로 기존 비어 있는 테이블의 복구를 확인했고, 중간 nonempty 데이터의 rollback/AI 읽기 전용 해시 동일성도 확인. 전체 테이블 실제 값과 비밀번호 해시 미출력, IDENTITY 증가값 복구 대상 제외. 스키마 유지.
- 실제 성능 60개 표본/274.198초, 평균 간격 4.647초, 전체 RAM 최대 표본 14966.16 MiB, VRAM 999 MiB, GPU 사용률 23%. Spring/Vite/FastAPI 관측 프로세스 lifetime peak 각각 448.04/450.23/169.44 MiB. FastAPI 전체 모델 전환 전후 표본 49.07→169.37 MiB. 실제 7개 모델 호출 및 CRUD/ML/AI 세부 시간은 PERFORMANCE.md 참조. 개별 모델 교체 순간 메모리·학습 peak·실제 HTTPS·실제 Ollama 강제 취소/운영 재시작 복구는 NOT TESTED. 실제 HTTP 장애 fixture 3/3 PASS 유지.
- 9~10단계 완료, COMMIT-025 필요. 1~8단계 실제 증거 유지. 이번 최종 실행 후 운영 코드·테스트 코드 변경 및 재실행 없음. ERR-068 재발 및 ERR-082 브라우저 답변 대기 제한 발생/해결. 최종 전체 82건, 해결 79, 부분 해결 3, 96.34%, 다음 ERR-083. 기존 세 부분 해결 근거 미확인 유지.
- COMMIT-025 대상 신규 5개: `python/tests/final_transport_fixture.py`, `src/test/FinalSystemVerification.ps1`, `src/test/java/kim/boot/hearinghealthcare/FinalOracleSnapshot.java`, `FinalSystemOracleIntegrationTests.java`, `FinalTransportTests.java`. 수정 13개: PROGRESS.md, README.md, docs/CODE_ANALYSIS.md, CONTRIBUTIONS.md, DEPLOYMENT_GUIDE.md, DEVELOPMENT_LOG.md, IMPROVEMENTS.md, PERFORMANCE.md, SECURITY_AND_INTEGRITY.md, STUDY_NOTES.md, TECHNICAL_DECISIONS.md, TEST_RESULTS.md, TROUBLESHOOTING.md. 삭제 0·staged 0·모델/metadata 14개 및 build/로그/비밀값 제외. 추천 메시지 `test: 전체 시스템 통합 및 최종 검증 완료`. 사용자 Git 반영 후 11단계 최종 빌드 및 제출 준비.

### 39.2 최초 준비 및 비DB 검증 이력

- COMMIT-024 `60ce5a5943c25b1b6d636d3dfaf6fe382d9f82f6`, 2026-12-23 12:05:25 KST, 24개, HEAD=origin/main·시작 clean 확인. AGENTS.md 로컬 전체 74,610 bytes/40,746자, SHA-256 B4D1D9C8619AA7435238A5B629AE22C4FB76589FE3CADA996B98361BD0025D94, config 131072 bytes 설정 기록 확인. 내부 자동 인식 범위 독립 확인 불가.
- 1~8단계 실제 검증 증거 유지. 필수 신규 검증: 실제 Oracle 브라우저 연속 흐름, 7종 동시 시스템 분석, 독립 UNIQUE 충돌, 16개 스키마 및 기존 전체 행 해시, 실제 Oracle 통합 성능. 신규 `FinalSystemOracleIntegrationTests`, `FinalOracleSnapshot` 및 `FinalSystemVerification.ps1` 작성·컴파일/스크립트 파싱 PASS. 테스트 전용 JDBC 읽기 검증 및 JpaRepository 사용, DB 구조 및 운영 코드 변경 없음.
- 실제 Java 회귀 38/38, Python 15/15, React build PASS(559ms), Gradle build -x test PASS(28초, UP-TO-DATE 포함). 실제 연결 거부 503/슬롯 반환 1/1 및 시험용 FastAPI HTTP 지연/취소 2/2 PASS(XML 134.526초, 실제 HTTP timeout 130.013초, 취소 4.174초). Java 취소 시 종료 미확인 슬롯을 보수적으로 유지하고 새 ExecutionGate·완료된 원격 fixture 재요청 성공 확인; 실제 Ollama 취소 전파·운영 서버 재기동 복구는 별도 한계. 신규 운영 기술 및 어노테이션 없음.
- 7개 기존 모델/CSV SHA-256 7/7 동일, 재학습 없음. RAM/VRAM 수집기 시험 2행 PASS(GPU 839/836 MiB 확인), 실제 통합 자원 측정은 신규 Oracle 실행과 함께 수행한다.
- ERR-056 재발 해결 및 ERR-081 자원 측정기 GPU 누락 원인 확인/해결. 전체 81건/해결 78/부분 해결 3/96.30%, 다음 ERR-082. 기존 부분 해결 3건의 원인 미확정 유지.
- 실제 Oracle 및 React 브라우저 E2E는 최초 실행 전 BLOCKED였으며 아래 실제 최종 검증으로 해제했다. 테스트 전용 스키마 유지. 11단계 미착수.
- 실행 명령 `& 'C:\HearingHealthcare\hearinghealthcare\src\test\FinalSystemVerification.ps1'`, 브라우저 시작 표시 `BROWSER_READY` 및 단계 파일 `build/final-e2e-stage.txt`. 이전 프로세스 종료 및 비밀번호 환경변수 부재 확인. COMMIT-025 후보: 신규 테스트 5개(`python/tests/final_transport_fixture.py`, `src/test/FinalSystemVerification.ps1`, `src/test/java/kim/boot/hearinghealthcare/FinalOracleSnapshot.java`, `FinalSystemOracleIntegrationTests.java`, `FinalTransportTests.java`) 및 관련 MD 13개. 모델/metadata·빌드 및 테스트 수집 산출물 제외. 아래 실제 검증 결과를 근거로 COMMIT-025 대상 확정.

## 38. 8단계 비지도학습 3개 통합 개발 및 최종 완료 (2026-12-23)

- COMMIT-023 `e6d3dd51df4834a83b15b5d84e508528f3c91e7c`, 23개, HEAD=origin/main, 시작 clean. 사용자 Commit/Push 확인. AGENTS.md 전체 로컬 열람 74,610 bytes, SHA-256 B4D1D9C8619AA7435238A5B629AE22C4FB76589FE3CADA996B98361BD0025D94. 자동 인식의 내부 범위는 독립 확인 불가. 개발계획서 11장 Feature 16개 계약 적용.
- 사용자 승인: KMeans 2~5 후보 검증 Silhouette Score 최대 기준, IsolationForest contamination=auto/n_jobs=1. 두 KMeans k=2/4, IsolationForest 실제 학습·평가·Joblib 저장/재로딩 PASS. 합성 CSV별 400행/100 subject, 280/60/60행 및 70/15/15 subject 분리. 기존 지도학습 4개 모델/metadata SHA-256 변경 없음.
- 기존 분석 POST/인증/CSRF/Member 잠금·스냅샷 재검증·분석키·저장 구조, 단일 Python 모델 캐시 및 AI/ML 슬롯 재사용. 청력 변화 4주파수·생활환경 30일 관측·개인 기준 대비 사용 패턴 3종, ML_ANALYSIS_RESULTS UNSUPERVISED 저장 및 추천 생성 없음. React 3개 분석 경로와 AI 결과 projection 반영.
- Java 비DB 31/31, Python 15/15, 실제 FastAPI 7/7 HTTP 200, React 실제 브라우저 fixture 3종 결과 표시 및 logout 1/1, React build PASS, Oracle 통합 테스트 컴파일 및 Gradle `compileTestJava build -x test` PASS(33초). 모델별 성능 및 HTTP 순간/peak RAM은 PERFORMANCE.md 참조.
- 실제 Oracle HTTP/AI·ML 경합/저장·중복·rollback/16개 테이블 fixture 정리 검증은 비밀번호 입력 후 신규 테스트 `UnsupervisedMlOracleHttpIntegrationTests` 실행 대기(BLOCKED)였으며 아래 실제 Oracle 최종 검증으로 해제했다. 전체 기존 데이터 해시, 학습 peak RAM/VRAM 미측정. 스키마 유지.
- ERR-025·063·068·074 재발 해결 및 ERR-077~079 신규 기록. 전체 79건·해결 76·부분 해결 3·96.20%, 다음 ERR-080. ERR-075 근본 원인 미확정 상태 유지.

- `config.toml`에 `project_doc_max_bytes = 131072` 실제 기록 확인, 파일 전체 읽기 범위 내이나 실행 엔진의 적용 여부를 독립 확인할 수 없음. 신규 어노테이션 없음.

### 38.1 실제 Oracle HTTP 최종 검증 (2026-12-23 11:54 KST)

- 사용자 실행 FASTAPI_READY/VITE_READY/PASSWORD_ENV_CHECK=PASS, BUILD SUCCESSFUL in 1m 56s, TEST_EXIT_CODE=0. 최신 XML/HTML 11:54:42 KST, `UnsupervisedMlOracleHttpIntegrationTests` 1/1 PASS, failures/errors/skipped=0, suite 107.792초, `actualThreeModelsOracleViteSecurityAndRollback()` 100.674초. Tomcat 8088 및 HikariCP 정상 종료 11:54:41.453 확인.
- 실제 비지도학습 3종 및 기존 소음 모델 POST 201/독립 Repository·본인 HTTP 조회, UNSUPERVISED/MEMBER_RECORD 및 지도학습 SUPERVISED/SYNTHETIC 구분, 64자리 키·교육용 결과·추천 미생성 PASS. 청력 90일·4000Hz +5 dB HL, 사용시간 합집합 평균 60분·QUIET 비율 1, 대상일 +60분·세션 변화 0·오전 -1/오후 +1 및 is_anomaly boolean 확인. 동일 요청 4종 200/동일 ID·재추론 미호출 PASS.
- 실제 비인증 401·관리자/CSRF 누락 403·타 회원 검사 및 분석 404·타 회원 자신의 데이터 부족 422·잘못된 대상일 400·비교 검사 부족 422. Oracle TransactionTemplate에서 신규 분석 실제 저장/조회 후 rollback하고 분석키 미존재 및 전후 16개 count 일치 PASS. AI 분석·추천 조회 actual Service spy/HTTP 200, AI 실행 중 추가 ML 429 PASS. 기존 7종 실제 FastAPI 요청, 단일 캐시 교체 및 공유 슬롯 Python 검증과 구분한다.
- DML 전 실제 USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST, CON_NAME=FREEPDB1, ddl-auto=validate·SQL 초기화 비활성·16개 baseline count. 종료 시 생성 USER 탈퇴/ADMIN 제거, fixture login 및 생성 ID 44개 미존재, 16개 count 목록 동일 PASS. 개별 count·전체 데이터 해시 미기록/미비교. 실제 테스트용 스키마 유지.
- 사용자 테스트는 신규 실패/ERROR 없음. 기존 Hibernate fetch size/Mockito 동적 agent 경고 확인. 최종 확인 중 ERR-056 정적 검색 재발 및 ERR-080 XML 로그 결합 오류 해결. 전체 80건/해결 77/부분 해결 3/96.25%, 다음 ERR-081, ERR-075 미확정 상태 유지. 8000/5174/8088 수신 0, 비밀번호 환경변수 없음, Vite lock 0.
- 8단계 최종 완료, COMMIT-024 필요. 기존 비DB·브라우저 fixture·빌드 통과 유지, 7개 모델/CSV metadata SHA 재계산 7/7 일치. 실제 Oracle 직접 React 브라우저 E2E, 전체 기존 데이터 해시, 개별 Oracle HTTP 응답 시간, 학습/Oracle 통합 peak RAM 및 VRAM은 NOT TESTED. 새로운 코드나 테스트 실행 없이 실제 결과 및 문서만 갱신. 사용자 Git 작업 후 9~10단계 전체 통합 및 최종 검증.

### COMMIT-024 대상 (사용자 선택)

| 구분 | 경로 기준 | 파일 |
|---|---|---|
| 신규 CSV 3 | data/training/ | abnormal_usage_patterns.csv, hearing_change_patterns.csv, user_environment_patterns.csv |
| 신규 Python 3 | python/ | machine_learning/unsupervised/contracts.py, machine_learning/unsupervised/train.py, tests/test_unsupervised.py |
| 신규 Java 1 | src/main/java/kim/boot/hearinghealthcare/service/ | UsageAggregation.java |
| 신규 Java 테스트 2 | src/test/java/kim/boot/hearinghealthcare/ | UnsupervisedMlOracleHttpIntegrationTests.java, UnsupervisedMlTests.java |
| 수정 Python 1 | python/machine_learning/supervised/ | routes.py |
| 수정 Java 5 | src/main/java/kim/boot/hearinghealthcare/ | dto/MlAnalysisRequest.java, service/AiAgentService.java, service/MlAnalysisInputService.java, service/MlAnalysisSaveService.java, service/MlResponseValidator.java |
| 수정 React 2 | src/main/react/ | App.jsx, pages/MlPage.jsx |
| 수정 Java 테스트 1 | src/test/java/kim/boot/hearinghealthcare/ | AuthBrowserFixtureTests.java |
| 수정 MD 2 | 프로젝트 루트 | PROGRESS.md, README.md |
| 수정 MD 11 | docs/ | CODE_ANALYSIS.md, CONTRIBUTIONS.md, DEVELOPMENT_LOG.md, FEATURE_SPECIFICATIONS.md, IMPROVEMENTS.md, PERFORMANCE.md, SECURITY_AND_INTEGRITY.md, STUDY_NOTES.md, TECHNICAL_DECISIONS.md, TEST_RESULTS.md, TROUBLESHOOTING.md |

- 최종 Oracle 테스트 전용 TransactionTemplate 구성은 기존 PlatformTransactionManager 방식으로 통일했고 `compileTestJava` 30초 PASS. Git diff/index 공백 검사 0, 신규 후행 공백 0, 민감정보 정규식 후보 0. 테스트용 합성 fixture와 실제 비밀번호를 구분한다.
- 신규 9개·수정 22개·삭제 0개·staged 0개. `data/models/` 7개 Joblib·7개 metadata, .venv, node_modules, dist, build, 로그, 민감정보 제외. DB/AGENTS.md/의존성 변경 없음. 추천 메시지 `feat: 비지도학습 모델 3개 구현 및 분석 시스템 연동`. Git 작업 사용자 담당.


## 37. 7단계 지도학습 4개 통합 개발 및 최종 완료 (2026-12-23)

- COMMIT-022 확인: 284fa827130f5637fba13a8dc528b7ad0440a12b, feat: AI Agent 9개 Action 구현 및 로컬 LLM 통합 연동, 2026-12-23 10:46:39 KST, HEAD=origin/main, 누적 22개, 시작 clean. AGENTS.md 전체 열람, 74,610 bytes, SHA-256 B4D1D9C8619AA7435238A5B629AE22C4FB76589FE3CADA996B98361BD0025D94. 내부 자동 인식 범위 독립 확인 불가.
- Python 3.12.10, scikit-learn 1.9.1, pandas 3.1.2, numpy 2.5.5, joblib 1.6.0 및 FastAPI/Uvicorn 기존 설치 확인. 추가 설치/버전 변경 없음. 개발계획서 11장 Feature 19개(1/5/9/4), Label, 버전, 공개 분석 API, SHA-256 키 및 저장 계약 적용.
- 합성 CSV 4개, 각 400행/100 가명 교육용 subject, 280/60/60행 및 70/15/15 subject 분리, 학습 데이터로 전처리 fit. 모델 4개 순차 실제 학습·검증·테스트·Joblib 저장 및 재로딩 예측 PASS. 모델/데이터 SHA-256, Feature 순서/타입, 버전·평가 메타데이터 저장. 실제 회원 데이터 학습용 복제 없음. 수치와 버전은 PERFORMANCE.md 참조.
- 기존 Service/Repository 기반 입력 스냅샷 생성, 외부 POST /api/ml/analyses, 실제 USER 인증/CSRF/소유권, 외부 호출 외부 쓰기 트랜잭션 금지, Member→관련 잠금 후 원본/중복 재검증, 분석·설정 추천 동일 트랜잭션과 동일 키 기존 결과 반환(201/200), AI 교육용 표시 및 React 4개 화면 구현. 8단계 기능 미착수. 측정 의미 근거가 없는 기존 수동 소음 기록은 422, 교육용 직접 소음값은 SYNTHETIC. 교육용 DEMO_A/DEMO_B 범주 외는 422, 0~100 설정을 교육 단계로 임의 환산하지 않는다.
- 실제 FastAPI 모델 4/4 HTTP 200, 실제 AI 추론 중 ML 503 ML_BUSY 및 종료 후 200, Python 모델/AI 12/12 PASS, Java 결합 회귀 41/41 PASS(최종 영향 범위 추가 확인은 TEST_RESULTS.md), 실제 브라우저 교육용 소음 분석 및 mock 저장 1/1 PASS, React 빌드 PASS. Oracle 신규 통합 테스트 컴파일 PASS.
- 최종 변경 영향 검증: AI 교육용 출력 보강 AiAgentServiceTests 14/14, SupervisedMlTests 최종 6/6 (XML 1.983초, Gradle 33초), 이전 Security 8/8 및 Remaining CRUD 15/15와 합산 고유 Java 43개 PASS. 최종 Gradle build -x test PASS(7초).
- Oracle 실제 HTTP/DML/16개 테이블 fixture 복구 및 실제 AI 분석·추천 조회는 사용자 비밀번호 입력 후 실행 대기. 스키마 유지. 학습/추론 시간·실측 순간 RAM 기록, peak RAM/VRAM 및 실제 의료 성능 NOT TESTED/N/A. COMMIT-023 보류.
- ERR-055·068 기존 재발 기록 갱신 및 ERR-074~076 신규 기록. 전체 76건·해결 73·부분 해결 3·96.05%, 다음 ERR-077. JVM 일시 오류 재실행 성공, 발생 원인 미확정.

### 37.1 실제 Oracle 통합 최종 검증 (2026-12-23 11:22 KST)

- 사용자 실행 FASTAPI_READY/VITE_READY/PASSWORD_ENV_CHECK=PASS, BUILD SUCCESSFUL in 2m 27s, TEST_EXIT_CODE=0. 최신 XML/HTML 11:22:23 KST, SupervisedMlOracleHttpIntegrationTests 1/1 PASS (tests=1, failures/errors/skipped=0, suite 138.178초, actualFourModelsViteOracleAndAiWithAtomicSaveAndDuplicateReuse 130.331초). Tomcat 8088 및 HikariCP 시작/정상 종료 11:22:23.208 로그 확인.
- 실제 4종 분석 POST 201, 저장 ID 재조회/분석키/회원 ID/교육용 flag, 소음 직접 교육용 입력 SYNTHETIC·측정 근거 없는 사용 기록 422, 청력 변화 이전/현재 30/35 dB HL 및 90일, 이상 감지 24시간 중복 오류 기록 count=1, 설정 추천 1건 및 대상 기기·설정 참조/추천키·기존 볼륨 유지 PASS. 설정·청력·이상 감지는 실제 생성 Oracle fixture 원본 조회; 소음 모델은 합성 교육용 직접 입력으로 분석 결과 저장 PASS.
- 동일 4개 분석 POST 200 및 동일 ID/재추론 미호출, 분석 4건·추천 1건 유지 PASS. 실제 추천 저장 경로에 DataIntegrityViolationException 주입 후 HTTP 500·16개 count 및 분석 4건 그대로 확인하여 분석+추천 rollback PASS. 실제 독립 Oracle UNIQUE 제약 충돌 자체는 이번 테스트에서 유발하지 않았다.
- 미인증 401, ADMIN/CSRF 누락 403, 잘못된 소음 입력 400, 타 회원 원본·분석·추천 조회 404, 부족한 청력 기록 422 PASS. 실제 AI 분석/추천 조회 200 및 Service 호출, AI 실행 중 동시 ML HTTP 429 PASS. 선행 실제 FastAPI ML_BUSY 503 및 Python 단일 모델 캐시 검증 유지.
- 실제 USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST, CON_NAME=FREEPDB1, ddl-auto=validate, SQL 초기화 비활성. @BeforeEach DML 전 16개 테이블 count baseline 확보, @AfterEach fixture USER 탈퇴·ADMIN 삭제·상품 prefix 잔존 검사·생성 ID 23개 미존재 및 16개 테이블 전후 count 일치 PASS. 각 행 수 숫자/전체 데이터 해시는 입력·출력으로 기록되지 않았고 전체 해시는 NOT TESTED. 테스트 전용 스키마 유지.
- Java 고유 43개·Python 12개·실제 브라우저 fixture 1/1, 모델 4개 학습/평가/실제 FastAPI 예측 및 React/Gradle 빌드 PASS 유지. 학습/추론 시간과 순간 RAM 측정값은 PERFORMANCE.md 참조. Oracle 통합 개별 요청 시간, 학습/통합 peak RAM·VRAM, 실제 의료 성능, 실제 장애 강제 단절·취소 복구 NOT TESTED/N/A. 실제 React 브라우저 fixture와 실제 Vite/Oracle HTTP 검증 구분.
- ERR-074·076 후속 실제 통합 성공, ERR-075 Gradle 정상 실행이나 JVM 근본 원인 미확정으로 부분 해결 유지. 신규 실패·ERROR 로그 없음. 전체 76건·해결 73·부분 해결 3·96.05%, 다음 ERR-077 유지. 기존 Hibernate fetch size/Mockito 동적 agent 경고 확인, 테스트 종료 후 8000/5174/8088 수신 0, 현재 비밀번호 환경변수 없음, Vite lock 파일 0.
- 7단계 완료, COMMIT-023 필요. 추천 메시지 `feat: 지도학습 모델 4개 구현 및 분석·추천 시스템 연동`. 신규 14개·수정 31개·삭제 0·staged 0, HEAD=origin/main 및 COMMIT-022 SHA 유지. 모델 바이너리와 로컬 metadata Git 제외 확인. 사용자 Git 반영 후 8단계 비지도학습 3개 통합 개발. 이번 최종 확인 중 코드/테스트 변경 및 재실행 없음.

- 최종 Git 확인: working tree/index 공백 검사 0, 신규 파일 후행 공백 0, 민감정보 정규식 후보 0. 기존 4개 모델 및 CSV의 metadata SHA-256 재계산 일치 4/4. 모델 바이너리 4개·로컬 metadata 4개 모두 ignore, tracked model 0개.

#### COMMIT-023 대상 45개 (신규 14, 수정 31)

| 구분 | 경로 기준 | 포함 파일 |
|---|---|---|
| 신규 CSV 4 | data/training/ | hearing_aid_fault_detection.csv, hearing_aid_setting_recommendation.csv, hearing_change_prediction.csv, noise_environment.csv |
| 신규 Python 4 | python/ | machine_learning/supervised/contracts.py, machine_learning/supervised/routes.py, machine_learning/supervised/train.py, tests/test_supervised.py |
| 신규 Java 3 | src/main/java/kim/boot/hearinghealthcare/ | dto/MlAnalysisRequest.java, service/MlAnalysisInputService.java, service/MlResponseValidator.java |
| 신규 React 1 | src/main/react/ | pages/MlPage.jsx |
| 신규 Java 테스트 2 | src/test/java/kim/boot/hearinghealthcare/ | SupervisedMlOracleHttpIntegrationTests.java, SupervisedMlTests.java |
| 수정 Python 2 | python/ | ai_agent/routes.py, main.py |
| 수정 Java 6 | src/main/java/kim/boot/hearinghealthcare/ | common/GlobalExceptionHandler.java, controller/MlAnalysisController.java, service/AiAgentService.java, service/FastApiClient.java, service/MlAnalysisSaveService.java, service/MlAnalysisService.java |
| 수정 React 3 | src/main/react/ | App.jsx, api/api.js, components/Layout.jsx |
| 수정 Java 테스트 6 | src/test/java/kim/boot/hearinghealthcare/ | AiAgentServiceTests.java, AuthBrowserFixtureTests.java, AuthSecurityMvcTests.java, RemainingCrudControllerTests.java, RemainingCrudOracleIntegrationTests.java, RemainingCrudServiceTests.java |
| 수정 MD 2 | 프로젝트 루트 | PROGRESS.md, README.md |
| 수정 MD 12 | docs/ | ANNOTATIONS.md, CODE_ANALYSIS.md, CONTRIBUTIONS.md, DEVELOPMENT_LOG.md, FEATURE_SPECIFICATIONS.md, IMPROVEMENTS.md, PERFORMANCE.md, SECURITY_AND_INTEGRITY.md, STUDY_NOTES.md, TECHNICAL_DECISIONS.md, TEST_RESULTS.md, TROUBLESHOOTING.md |

- 제외: data/models/ 아래 Joblib 및 metadata.json 로컬 8개, build/, .gradle/, .venv/, node_modules/, dist/, __pycache__/, 로그, 실제 회원 정보·비밀번호·DB 백업. AGENTS.md 및 기존 DB/의존성 무변경.

## 36. 6단계 AI Agent 9개 Action 통합 개발 및 최종 완료 (2026-12-23)

- COMMIT-021 확인: `838308a3ca0187eaefe93de14b1ee3aa149690dd`, feat: 로그인·세션 인증·권한 및 CSRF 보호 구현, 2026-12-23 02:59:16 KST, HEAD=origin/main, 누적 21개, 작업 시작 clean. AGENTS.md 실제 74,610 bytes, SHA-256 B4D1D9C8619AA7435238A5B629AE22C4FB76589FE3CADA996B98361BD0025D94, 전체 열람 및 project_doc_max_bytes=131072 설정 확인. 런타임 내부 자동 인식 범위와 실제 설정 적용은 독립 확인 불가.
- 기존 Python 3.12.10, FastAPI 0.165.0, Uvicorn 0.55.0, requests 2.34.2, pydantic 2.14.4, Ollama 0.40.25 및 gemma3:4b 설치 확인. 추가 설치·버전 변경 없음.
- USER 전용 POST /api/ai/chat, CSRF 및 서버 검증 ID, Java Action 허용 목록/엄격한 파라미터 검증, 기존 9개 읽기 Service 호출, 최소 데이터 projection, FastAPI Action/답변/작업 상태, CPU 추론과 공통 실행권, React /ai 질문·응답 화면을 구현했다. ML 모델 구현은 다음 단계다.
- 실제 FastAPI/Ollama Action 9/9 선택 성공, SQL 삭제 지시 actions=[] 성공, 한국어 보청기·사용 기록 선택 및 실제 동시 요청 429 확인. 한국어 답변 재검증 200(9.56초). 모의 저장소와 실제 인증·CSRF·Vite·Spring Boot·FastAPI·Ollama 브라우저 연동은 별도 기록. 실제 자원 측정은 PERFORMANCE.md 참조.
- 비DB Java Service 7/7 + Security MockMvc 7/7 PASS(별도 실행), Python unittest 6/6 PASS. 최종 브라우저 fixture 한국어 답변 및 로그아웃 1/1 PASS(XML 79.832초, Gradle 1m 50s). React build PASS(366ms), Gradle build -x test PASS(11초), Oracle HTTP 테스트 컴파일 PASS. 테스트 전용 실제 Oracle 연결은 비밀번호 미설정으로 실행하지 않았다.
- 필수 미검증: 실제 Oracle과 9개 Action의 통합, fixture 16개 테이블 전후 count 및 생성 ID 복구, 실제 연결 끊김 및 timeout의 취소·복구 시나리오. 당시 단일 대상 자동 선택 문구와 필수 ID JSON Schema의 계약 충돌은 사용자 확인 대기였으며 후속 36.1에서 승인·반영한다. 전체 기존 데이터 해시 비교 NOT TESTED.
- ERR-037·068 재발 기록 갱신, 신규 ERR-071·072 해결 기록. 전체 72건, 해결 70건, 부분 해결 2건, 해결률 97.22%, 다음 ERR-073. 테스트 스키마 유지. COMMIT-022 보류, 다음 7단계 착수 없음. 신규 5개·수정 25개·삭제 0개·staged 0개, Git diff/index 공백 검사 및 신규 파일 후행 공백 검사 PASS, 민감정보 패턴 후보 0개. 테스트용 8000/5174/8088 수신 포트 종료 확인.

### 36.1 대상 자동 선택 정책 승인 및 보강 (2026-12-23)

- USER 검증 ID와 기존 소유권 Service만 사용한다. 대상 ID 명시 시 조회 허용·실패 404, 생략 시 대상 0/1/2개 이상에 따라 없음/자동 선택/선택 안내. 질문에서 명시한 ID와 모델 출력 불일치 또는 임의 ID는 502, 잘못된 질문 ID는 400. 4개 필수 대상 Action에만 자동 선택 적용하고 선택적 피드백/추천 필터는 유지했다.
- 실제 모델의 ID·기간 임의 생성이 확인되어, 검증된 명시 ID만 내부 선택 스키마의 const로 전달하고 생략 시 ID 속성을 제외했다. 날짜·기간 표현 없는 질문의 기간 필드도 제외한다.
- Java Service 13/13 및 Security MockMvc 7/7 PASS, XML 2.274/4.990초, failures/errors/skipped 0, Gradle 42초. Python unittest 8/8 PASS, React build 482ms, Gradle build -x test 13초 PASS. Oracle 통합 보강 테스트 컴파일 PASS.
- 최종 실제 FastAPI/Ollama 변경 검증: ID 생략 4/4, 명시 2/2, ML 분석 전체 조회 선택 1/1, SQL 삭제 요청 차단, 한국어 답변 200 PASS. ERR-073 임의 ID/기간 생성 실패 2회 후 동적 스키마 수정으로 최종 실제 재검증 exit 0. 전체 73건·해결 71·부분 해결 2·97.26%, 다음 ERR-074.
- 최종 실제 브라우저 fixture: ID 생략 질문 → USER 세션·CSRF·Vite → Spring 소유 후보 101 자동 선택 → 실제 FastAPI/Ollama 한국어 설정 응답, 로그아웃 확인 1/1 PASS (XML 53.119초, Gradle 1m 25s). ERR-068 기존 재발 해결 갱신.
- 최종 자연어 소수·복수 숫자 ID 거부 보강 후 AiAgentServiceTests 13/13 (XML 1.672초, Gradle 33초), 최종 Gradle build -x test 10초 PASS. Oracle 컴파일 완료. Git 신규 5·수정 25·삭제 0·staged 0, 공백 검사 및 비밀값 패턴 후보 0, 테스트 포트 종료 확인.
- 실제 Oracle HTTP 및 16개 테이블 fixture 복구는 사용자 비밀번호 실행 대기. 데이터 해시/실제 장애 취소 및 복구는 미검증. COMMIT-022 보류, 7단계 미착수.

### 36.2 실제 Oracle HTTP 최종 검증 완료 (2026-12-23 10:17 KST)

- 사용자 직접 실행 FASTAPI_READY/PASSWORD_ENV_CHECK/VITE_READY=PASS, BUILD SUCCESSFUL in 4m 45s, TEST_EXIT_CODE=0. 최신 XML/HTML 수정 시각 10:17:13 KST, AiAgentOracleHttpIntegrationTests 1/1 PASS (tests=1, failures/errors/skipped=0, suite 277.010초, 테스트 realNineActionsThroughViteOracleAndOllama 269.613초). Tomcat 8088, HikariCP 시작 및 10:17:12.828 정상 종료를 로그에서 확인했다.
- 9개 실제 조회 Action 각각의 Spring Service 호출 spy 검증과 한국어 답변, 실제 USER/ADMIN/미인증·CSRF·잘못된 ID 401/403/400, 기기 및 검사 결과 대상 0/1/복수 처리, 타 회원 및 미존재 명시 ID 404(후보/하위 조회 미호출), SQL 삭제 지시 미지원 응답 및 전후 테이블 count 일치 PASS. 동시 실행 제한은 선행 실제 FastAPI 429 및 Java 모의 경쟁 검증 범위로 유지한다. 최신 Oracle 테스트는 순차 HTTP 요청이며 React 브라우저는 앞선 실제 fixture 검증과 구분한다.
- 테스트 전용 USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST, CON_NAME=FREEPDB1, ddl-auto=validate, SQL 초기화 비활성 확인. @AfterEach에서 사용자 탈퇴/관리자·상품 정리 후 생성 fixture ID 17개 미존재 및 16개 테이블 전후 행 수 목록 동일 assertion PASS. 행 수 숫자와 전체 기존 데이터 해시는 기록/비교하지 않았다. 테스트 전용 스키마 유지.
- 기존 실제 모델 9개 선택, Java 20/20·Python 8/8·최종 브라우저 fixture 1/1, React 및 Gradle 빌드 PASS 결과를 유지한다. 개별 Oracle HTTP 요청 응답 시간·Oracle 구간 자원 peak·실제 장애 강제 단절/취소 복구·전체 데이터 해시 NOT TESTED. 실제 측정치는 PERFORMANCE.md 참조.
- ERR-073 후속 실제 Oracle 재검증 PASS로 해결 완료 확인. 신규 실패·ERROR 로그 없음. 기존 경고 수준(Hibernate fetch size 10 및 Mockito 동적 Java agent)만 확인하여 개선사항에 기록했다. 전체 73건·해결 71·부분 해결 2·97.26%, 다음 ERR-074 유지. 종료 후 8000/5174/8088 수신 0개, 현재 테스트 비밀번호 환경변수 없음, Vite lock 0개.
- 6단계 완료, COMMIT-022 필요. 추천 메시지 `feat: AI Agent 9개 Action 구현 및 로컬 LLM 통합 연동`. HEAD=origin/main 및 COMMIT-021 SHA 유지, 신규 5개·수정 25개·삭제 0개·staged 0개. 사용자 Git 반영 후 다음 7단계 지도학습 4개 통합 구현. 이번 최종 확인 중 테스트·빌드 재실행 및 코드 변경 없음.

## 35. 5단계 로그인·인증·권한 통합 구현 및 최종 검증 완료 (2026-12-23)

- COMMIT-020 확인: `1380bd131184d97f6fd638c42c893559257a1f51`, `feat: React CRUD 화면 구현 및 백엔드 통합 연동`, 2026-12-23 02:14:58 KST, 26개 파일 추가 1,011줄·삭제 16줄, 누적 20개, 시작 HEAD=origin/main, Working Tree clean. AGENTS.md 전체 열람, 74,610 bytes 및 SHA-256 기존 전체 본과 일치, project_doc_max_bytes=131072 확인. 내부 자동 인식 범위 및 실제 적용은 독립 확인 불가.
- 기존 Argon2id Bean을 사용한 Spring Security 인증, REST 로그인/로그아웃/세션/CSRF, 로그인 실패 15분 ID 5/IP 20 및 각 5,000키 제한, 실제 회원 재검증 후 verifiedMemberId 설정 및 USER/ADMIN URL 접근 제어를 구현했다. 30분 HttpSession, 로그인 ID 회전, HttpOnly/SameSite=Lax 및 쿠키 추적만 허용. HTTPS 실제 쿠키 검증은 별도다.
- 비밀번호 변경·탈퇴 트랜잭션 commit 이후 모든 등록 세션을 무효화하고 실패 시 세션을 보존한다. 로그인과 해당 작업을 직렬화하여 기존 비밀번호로 로그인한 세션이 뒤늦게 남는 경쟁을 방지한다. 관리자 상품 조회는 전체 상태, 비관리자는 ACTIVE만 유지한다.
- React 로그인/로그아웃·세션 확인·비밀번호 변경, 역할별 메뉴, CSRF 토큰 요청 및 헤더 전달, 인증 만료 상태를 연결했다. 비밀번호와 토큰을 영구 저장하지 않는다.
- 1차 비DB 43개 중 MockMvc 세션 ID 회전 assertion 한 건 실패, 실제 쿠키 요청 조건을 모사하도록 보정 후 43/43 PASS. 최종 AuthSecurityMvcTests 6 및 기존 Member DTO 8 회귀 14/14 PASS(중복 6개 제외 51개 및 별도 Spring Boot fixture HTTP·브라우저 2개, 합계 53개 PASS). React 계약 11/11 PASS, React 빌드 375ms PASS, Gradle 최종 비접속 build 10초 PASS.
- 실제 Spring Boot 비DB fixture와 Vite 브라우저에서 회원·관리자 로그인·로그아웃, 권한별 메뉴, 관리자 ACTIVE/INACTIVE 상품 확인, 프록시 GET HTTP 200과 세션 정리 assertion 1/1 PASS. 별도 실제 Java HTTP 클라이언트의 쿠키 회전·HttpOnly·SameSite=Lax·CSRF 및 로그아웃 1/1 PASS(37초 Gradle). ERR-063의 Vite/Spring Boot 연결 거부 해결 갱신. 실제 Oracle HTTP와 구분한다.
- 실제 테스트 전용 Oracle과 Vite 프록시 통합 테스트 3개 작성, 최종 compileTestJava 30초 PASS. 인증·세션·CSRF, 상품 상태, 기존 CRUD HTTP 및 전체 16개 테이블 전후 count/생성 ID 복구는 사용자 비밀번호 입력 후 실제 검증한다. 현재 DB 접속·DML·DDL 수행하지 않았고 테스트 스키마는 보존한다.
- 실제 신규 오류 ERR-064~068 해결 기록 및 ERR-063 해결 갱신. 전체 68건, 해결 66건, 부분 해결 2건, 해결률 97.06%, 다음 ERR-069.
- 초기에는 실제 Oracle HTTP 결과 확인 전까지 5단계 최종 완료 및 COMMIT-021을 보류했다. 후속 결과는 35.2에 기록한다. 6단계 AI Agent는 착수하지 않았다.
- Git 검사: 신규 9개, 수정 27개, 삭제 0, staged 0. Working Tree/index 공백 검사와 신규 후행 공백 검사 PASS, 변경 내용의 비밀값 형식 검출 후보 0개. 테스트 프로세스 종료 및 테스트 비밀번호 미설정 확인.

### 35.1 실제 Oracle HTTP 최초 실행 오류 확인 및 재검증 준비 (2026-12-23)

- 02:47:32 KST 사용자 실행은 PASSWORD_ENV_CHECK=PASS, VITE_READY=PASS였으나 Oracle XML tests=3, failures=3, errors/skipped=0, time=6.858초, BUILD FAILED in 15s, TEST_EXIT_CODE=1이었다. 모두 `AuthOracleHttpIntegrationTests.guard` 95행에서 예상 HTTP 200 대신 404를 반환했다.
- 같은 BeforeEach 내 테스트 계정·CURRENT_SCHEMA·FREEPDB1 검증 및 기준 16개 테이블 행 수 조회를 통과한 뒤 Vite 루트 요청에서 실패했다. 테스트 본문과 fixture 생성은 실행되지 않았고 정리 검증에 추가 실패는 없었다. 실제 인증·CRUD·복구 기능 검증은 재실행 전까지 BLOCKED다.
- ERR-069: HTML 루트 GET에 공통 JSON 요청의 Accept: application/json이 적용되는 원인을 실제 Vite에서 재현(404), Accept: text/html은 200 및 React root 확인. HTML 전용 요청을 테스트에 반영하고 동일 조건을 비DB 실제 Spring Boot/Vite fixture에 추가하여 1/1 PASS, BUILD SUCCESSFUL in 39s, 신규 Oracle 테스트 컴파일 PASS. 실제 Oracle 3개 재실행은 대기 중이다.
- ERR-070: 이전 테스트 Vite 강제 종료 후 생성된 비추적 lock의 PID 6800이 이미 종료됐는데도 재기동이 거부됐다. 실제 PID·포트·프로젝트 경로를 검증한 뒤 해당 비추적 lock만 정리하고 재기동 PASS. 다음 사용자 실행은 빈 포트를 먼저 확인하고 strictPort 설정과 `--bypass-lock`으로 실행한다. 동일 방식에서 HTML 200 및 종료 후 lock/포트 0개를 확인했다.
- 오류 집계: 전체 70건, 해결 68건, 부분 해결 2건, 해결률 97.14%, 다음 ERR-071. 실제 Oracle 재검증 전 COMMIT-021 보류 유지.

### 35.2 실제 Oracle HTTP 재검증 및 5단계 최종 완료 (2026-12-23 02:54 KST)

- 사용자 실행 PASSWORD_ENV_CHECK=PASS, VITE_READY=PASS, BUILD SUCCESSFUL in 20s, TEST_EXIT_CODE=0. 최신 XML/HTML 수정 시각 02:54:37 KST, 대상 클래스 일치, XML tests=3, failures/errors/skipped=0, suite time=11.439초. Tomcat 8088 기동 및 HikariCP 정상 종료 로그 확인.
- 실제 Vite HTML/프록시, 공개·ADMIN 상품 상태, 실제 로그인 실패 응답/ID 제한 429, USER/ADMIN 및 소유권 차단, CSRF 누락·위조·타 세션·로그인 전 토큰 거부, 쿠키 ID 회전/HttpOnly/SameSite=Lax/1800초 설정 및 축소된 fixture 만료, logout, password 변경·탈퇴 후 기존 쿠키 거부 및 기존 비밀번호 로그인 경쟁 검증 PASS.
- 16개 테이블의 생성 fixture와 관련 CRUD/참조 제한·관리자 답변 및 검증·정정·분석/추천 조회와 삭제·회원 탈퇴를 실제 HTTP 경로로 검증했다. 분석 및 추천 생성은 테스트 Repository fixture를 이용했다. 각 테스트의 스키마 USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST, CON_NAME=FREEPDB1, 16개 테이블 전후 행 수 목록 일치 및 생성 ID/로그인/상품 미존재 assertion PASS. 실제 행 수 숫자는 로그에 출력하지 않았고 전체 기존 데이터 해시/행 값 동일성은 NOT TESTED다.
- ERR-069·070 해결 상태를 실제 Oracle/Vite 재실행 결과로 최종 확인했다. 집계 70건, 해결 68건, 부분 해결 2건, 해결률 97.14%, 다음 ERR-071 유지. 테스트 전용 스키마 유지.
- 5단계 필수 검증 완료, COMMIT-021 필요. 추천 메시지 `feat: 로그인·세션 인증·권한 및 CSRF 보호 구현`. 실제 HTTPS 배포와 Oracle을 사용하는 실제 React 브라우저 전체 E2E는 NOT TESTED이며 실제 React 브라우저 fixture 및 별도의 실제 Vite/Oracle HTTP 결과로 확인한 범위를 구분한다. 사용자 학습은 개발 완료 후 실시한다. 6단계 AI Agent 착수 없음.
- 최종 변경 신규 9개·수정 28개(학습 대상 누락 보완으로 STUDY_NOTES.md 포함)·삭제 0개·staged 0개. Git 공백 검사 및 신규 후행 공백 검사 PASS, 변경 내용의 비밀값 형식 검출 후보 0개. HEAD와 origin/main 일치, 테스트 포트·Vite lock·테스트 비밀번호 환경변수 잔류 없음 확인.

## 34. 4-17~4-20 CRUD 단계 최종 마무리 (2026-12-23)

- COMMIT-019 확인: `5280116cb0136f8cbca40329c572709488b41e83`, `feat: 회원 탈퇴 및 연관 데이터 순차 삭제 기능 구현`, 2026-12-22 22:42:25 KST, 신규 2·수정 14·삭제 0, 추가 831줄·삭제 7줄, 누적 19개. 시작 시 HEAD와 origin/main 일치 및 Working Tree clean.
- AGENTS.md A~D 지침 전달 확인, 실파일 74,610 bytes와 기존 전체 열람본 SHA-256 `B4D1D9C8619AA7435238A5B629AE22C4FB76589FE3CADA996B98361BD0025D94` 일치. config.toml의 project_doc_max_bytes=131072 확인. 런타임 내부 자동 인식 범위와 설정 실제 적용은 독립 확인 불가.
- 4-17: 확정 계획서 12장 API·14장 화면 및 실제 Controller/DTO에 맞춰 React Router, 공개 및 회원/관리자 CRUD, 가입·본인정보·탈퇴, 분석 이력/추천 조회, 관리자 답변·특정 상태 검증/정정 화면을 구현했다. 로그인·비밀번호 변경 HTTP 및 실제 세션/CSRF는 5단계 연결 대상으로 유지한다. ML/AI 실행은 후속 단계 대상이다.
- 4-18: Node 계약 테스트 10개 및 Vite 읽기 전용 fixture HTTP 테스트 1개, 합계 11/11 PASS. 브라우저에서 홈/공개 메뉴, 가입 비밀번호 오류 및 입력 보존, 비로그인 보호 화면, 실제 fixture 상품 목록·상세와 Long ID 문자열 보존, FAQ 빈 목록, 서버 오류 표시를 확인했다. 기존 Vite 5174→Spring Boot 8088 설정 유지. `npm run build` 0.569초 PASS, 포낙 공식 외부 검사 링크 및 교육용 결과 안내 추가 후 최종 0.324초 PASS. `gradlew.bat --no-daemon build -x test` 1분 11초 PASS.
- 실제 Spring Boot 8088 HTTP는 서버 미기동과 테스트 DB 비밀번호 미전달로 BLOCKED였으며 Vite의 ECONNREFUSED를 확인했다. 프록시 자체는 읽기 전용 fixture에서 200/404/403/500 응답 통과. 2026-12-23 사용자 승인으로 실제 Spring Boot 공개 HTTP와 로그인/세션/CSRF를 5단계에서 검증하고 기존 ACTIVE 전용 Product GET의 관리자 전체 상태 조회도 5단계에서 보강한다. 이번 단계는 fixture 연동 및 기존 실제 Oracle 결과로 마무리한다.
- 4-19: 기존 실제 Oracle CRUD 테스트 결과와 fixture 복구 근거를 확인했다. 특히 4-16 최신 XML 5/5 및 16개 테이블 전후 count/생성 ID 미존재를 확인한 기존 기록을 유지한다. 사용자 승인에 따라 테스트 전용 스키마 삭제는 별도 작업으로 유보하고 현재 DB 접속·DML·DDL·삭제는 수행하지 않았다. 전체 기존 데이터 해시 비교 NOT TESTED.
- 4-20: 변경 사항 중심으로 진행·기능·테스트·보안·기여도·코드 분석 및 실행 안내 문서를 갱신했다. ERR-063(8088 미기동 Vite 프록시 연결 오류)은 fixture 전송 검증 성공, 실제 서버 연결은 5단계 검증 대기로 부분 해결 상태다. 집계 63건, 해결 60건, 부분 해결 3건, 해결률 95.24%, 다음 ERR-064.
- 최신 사용자 이관 승인까지 반영하여 이번 범위의 필수 구현·검증·기록을 완료했다. COMMIT-020 필요, 추천 메시지 `feat: React CRUD 화면 구현 및 백엔드 통합 연동`. 다음은 5단계 로그인·인증·권한 통합 구현이며 현재 작업에서 착수하지 않았다.
- Git 최종 변경 신규 14개(React 11·테스트 3), 수정 12개(App.jsx 및 MD 11), 삭제 0개, staged 0개. Working Tree/index 공백 검사 및 신규 후행 공백 검사 PASS, 추가 내용의 비밀값 형식 검출 후보 0개. 시작한 Vite/fixture 서버 종료 확인.

## 33. 4-16 회원 탈퇴 구현 및 필수 통합 검증 완료 (2026-12-22)

- COMMIT-018 확인: `d4370a91b952ea7a4e8b73f871f292760e4a732a`, `feat: 공지사항·FAQ·회사 소개·문의 및 분석 결과 관리 기능 구현`, 2026-12-22 22:01:11 KST, 신규 20·수정 26·삭제 0, 추가 2,629줄·삭제 6줄, 누적 18개. 작업 시작 HEAD와 origin/main 일치, clean 상태였다.
- AGENTS.md 실제 크기 74,610 bytes, SHA-256 `B4D1D9C8619AA7435238A5B629AE22C4FB76589FE3CADA996B98361BD0025D94`; 기존 전체 열람본과 일치한다. 사용자 config.toml의 project_doc_max_bytes 설정값은 131072로 파일 크기보다 크다. 현재 세션에는 A~D 지침이 전달되었으며 런타임 내부 자동 인식 범위와 해당 설정의 실제 적용은 독립 확인 불가다.
- 확정 개발계획서 8장과 12.3 회원 API, schema.sql의 23개 FK 대조. `DELETE /api/members/me`는 verifiedMemberId의 USER 본인만 허용하며 요청 본문 및 대상 ID·별도 비밀번호 입력은 없다. 성공 204, 세션 폐기는 5단계에서 연동한다.
- MemberService.withdraw에서 Member 및 소유 부모의 비관적 잠금, 정확한 12개 테이블의 순차 물리 삭제와 단계별 flush, 참조 충돌 시 전체 rollback을 적용했다. 기존 Repository를 재사용하고 Cascade, DB 구조, Entity, 의존성, 암호화 정책은 유지했다.
- Member DTO 8, 기존 Service 15, Controller 13(신규 3), 탈퇴 Service 3 = 39/39 PASS, failures/errors/skipped=0. Gradle 1분 20초. 최종 비접속 `build -x test` 10초 PASS.
- 신규 Oracle 테스트 5개 작성 및 최종 `compileTestJava` 30초 PASS. 초기 비밀번호 환경변수 부재로 BLOCKED였으나 2026-12-22 22:24 KST 사용자 실제 실행에서 PASSWORD_ENV_CHECK=PASS, BUILD SUCCESSFUL in 16s, TEST_EXIT_CODE=0, HikariCP 정상 종료를 확인했다. 최신 XML/HTML 수정 시각 22:24:26 KST, tests=5, failures/errors/skipped=0, suite time=8.976초로 BLOCKED 해제 및 Oracle 5/5 PASS.
- 12개 테이블 연관 데이터 실제 삭제 및 독립 재조회, ADMIN/미인증/미존재 차단, 중간 실패 rollback, 공용 데이터 FK 충돌(ORA-02292)과 전체 rollback, USER 설정 등록·사용 수정 및 ADMIN 상태 정정 경쟁에서 commit 전 대기와 commit 후 거부를 확인했다. HEARINGHEALTHCARE_TEST 사용자·CURRENT_SCHEMA·FREEPDB1, 각 테스트의 전체 16개 테이블 전후 행 수 일치 및 생성 fixture ID 미존재, 다른 회원과 공용 fixture 보존 assertion PASS. 상세 결과는 `docs/TEST_RESULTS.md` 참조.
- 읽기 전용 검색 오류 ERR-028, ERR-043, ERR-056 재발을 기존 기록에 반영했다. 해결 상태와 집계 62건, 해결 60건, 부분 해결 2건(96.77%, 다음 ERR-063)은 유지한다.
- 변경 범위: 신규 테스트 2개, 수정 Java 4개 및 MD 10개, 삭제 0, staged 0. Working Tree 및 index 공백 검사와 신규 파일 후행 공백 검사 PASS. 변경 내용의 비밀값 형식 탐지 후보 0개이며 테스트 비밀번호는 환경변수에서만 읽는다.
- 실제 인증된 HTTP, 세션 무효화, CSRF는 5단계 대상이며 전체 기존 데이터 해시/행 값 동일성 비교는 NOT TESTED다. 4-16 최종 완료, COMMIT-019 필요. 추천 메시지 `feat: 회원 탈퇴 및 연관 데이터 순차 삭제 기능 구현`. 다음 범위 4-17~4-20은 착수하지 않았다.

## 32. 4-11~4-15 나머지 CRUD 통합 구현 및 필수 검증 완료 (2026-12-22)

- COMMIT-017 확인: `dc6a73418f775e0a762310e5e72bee888d6b67b9`, `feat: 보청기 설정·사용 기록·청력검사 및 피드백 기능 구현`, 2026-12-22 21:26:20 KST, 신규 23·수정 21·삭제 0(44개), 추가 2,003줄·삭제 13줄, 누적 17개. HEAD와 origin/main 일치, 작업 시작 시 clean. AGENTS.md는 전체 열람 이력의 SHA-256 `B4D1D9C8619AA7435238A5B629AE22C4FB76589FE3CADA996B98361BD0025D94`와 일치하며 내부 자동 인식 범위는 확인 불가다.
- 확정 계획서 8장 삭제/잠금, 11장 분석·추천, 12.3~12.4 API, 14장 관리자 전체 상태 조회, 동결된 schema.sql 및 ERD를 대조했다. Notice·Faq·CompanyInfo 공개 PUBLISHED/ADMIN 전체 조회 및 관리자 쓰기, Inquiry/Answer 본인 조회·WAITING 변경·관리자 답변과 원자 상태 전이, 분석 본인 조회/삭제 및 추천 조회를 구현했다.
- 6개 Service, 6개 Controller, 대상 3개 Repository 정렬 Query Method, DTO 16개, 테스트 4개 클래스를 적용했다. 기존 Entity, DB 구조/제약, 인증 정책, 의존성은 유지했다. ML 실행/생성 및 회원 탈퇴는 후속 단계 대상이다.
- 신규 비DB DTO 4 + Service 9 + Controller 6 = 19/19 PASS (Gradle 1분 17초, XML 합산 2.776초). 참조 불일치 추가 보강 후 Service 9개를 34초 만에 재검증하여 PASS했다. 이전 4-6~4-10 검증은 영향이 없어 유지한다.
- 최종 비접속 `build -x test` 10초 PASS, 종료 코드 0. Oracle 최종 컴파일된 클래스의 7개 테스트 확인 완료.
- 신규 `RemainingCrudOracleIntegrationTests` 7개는 작성·컴파일 후 초기 비밀번호 미전달로 BLOCKED였다. 2026-12-22 21:49:43 KST 사용자 실제 실행 결과 PASSWORD_ENV_CHECK=PASS, BUILD SUCCESSFUL in 16s, TEST_EXIT_CODE=0. 최신 XML tests=7, failures/errors/skipped=0, time=8.875초와 소스 assertion을 확인하여 BLOCKED 해제 및 Oracle 7/7 PASS로 확정했다.
- 필수 대응표의 실제 CRUD·공개/관리자 범위·소유권·상태 전이·단일 답변 UNIQUE·분석/추천 참조·부분 실패 rollback·독립 트랜잭션 경쟁과 테스트 전용 USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST, CON_NAME=FREEPDB1, 각 테스트 전후 대상 10개 테이블 행 수 일치 및 생성 fixture 미존재 assertion 모두 PASS. 전체 기존 행 값/해시 동일성은 NOT TESTED다. 상세 결과는 `docs/TEST_RESULTS.md` 참조.
- 실제 실행 중 ERR-062(종료된 도구 셀 재조회) 해결. 집계 62건, 해결 60건, 부분 해결 2건, 해결률 96.77%, 다음 ERR-063.
- 최종 Git: 신규 20개(16 DTO·테스트 4), 수정 26개(Controller 6·Service 6·Repository 3·MD 11), 삭제 0, staged 0. `git diff --check`, `git diff --cached --check` 및 신규 파일 후행 공백 검사 PASS. 변경 Java 민감정보 후보는 테스트 fixture 및 환경변수 참조였으며 문서 비밀값 형식 검출 없음.
- 4-11~4-15 최종 완료, COMMIT-018 필요. 메시지 `feat: 공지사항·FAQ·회사 소개·문의 및 분석 결과 관리 기능 구현`. 다음 단계는 GitHub 반영 확인 후 4-16 회원 탈퇴이며 이번에는 착수하지 않는다. 실제 인증·세션·CSRF는 5단계 대상이다.

## 31. 4-6~4-10 보청기·청력 관련 CRUD 구현 및 필수 통합 검증 완료 (2026-12-22)

- COMMIT-016은 `4f30cbe2dc1caa03690479575fee58813fb45447`이며 `origin/main`과 일치하고, 작업 시작 시 Working Tree와 index가 clean이었다.
- HearingAidSetting, HearingAidUsageLog, HearingAidStatusLog, HearingTest/HearingTestResult, UserFeedback의 DTO·Service·Controller와 필요한 Repository Query Method를 구현했다.
- API는 USER 소유권, 문자열 외부 ID, PATCH 생략/null, no-op, Asia/Seoul timestamp, MANUAL 데이터 출처, 참조 무결성 및 Member→부모→자식 고정 잠금 순서를 적용한다.
- 사용 기록 겹침 차단, 상태 기록 관리자 검증·정정, 검사 결과 주파수/상태/UNIQUE, 검사 삭제 시 자식 선삭제, 피드백의 동일 보청기 참조 검증을 구현했다.
- 신규 DTO 6 + Service 5 + Controller 5 = 16/16 PASS다. 기존 Member 33개와 HearingAid 19개를 포함한 영향 범위 회귀는 68/68 PASS, failures/errors/skipped=0, XML 합산 time=4.535초다.
- 후속 점검에서 숫자 scale 차이에 따른 no-op, 기존 허용값의 대소문자 계약, 청력검사 결과 중복의 공통 `INVALID_VALUE` 응답을 보정했다. 최신 신규 DTO 6 + Service 6 + Controller 5 = 17/17 PASS (failures/errors/skipped=0, XML 합산 2.720초, Gradle 14초)다. 기존 68개 결합 결과는 앞선 실행 이력이다.
- `compileJava compileTestJava` 1분 12초 PASS, Oracle 테스트 포함 `compileTestJava` 29초 PASS, `build -x test` 9초 PASS다.
- 후속 보정 후 최종 `build -x test` 30초 PASS, 종료 코드 0이다.
- 초기 실제 Oracle 실행은 `HEARING_TEST_DB_PASSWORD` 부재로 BLOCKED였다. 2026-12-22 사용자 실제 실행은 PASSWORD_ENV_CHECK=PASS, BUILD SUCCESSFUL in 17s, TEST_EXIT_CODE=0이었다. XML 및 HTML 수정 시각 20:52:23 KST, 대상 클래스 일치, tests=3, failures/errors/skipped=0, time=7.754초를 확인했다. BLOCKED 해제 및 Oracle 3/3 PASS.
- 대상 6개 Entity의 실제 등록·조회·수정과 삭제 흐름(검사 결과는 부모 삭제 경로), 테스트 전용 스키마 확인, 설정/사용 기록 참조 삭제 제한, 상태 ADMIN 확인·정정, 복합 UNIQUE ORA-00001 및 독립 트랜잭션 중복 사용 기록 경쟁, rollback/commit, fixture 복구가 PASS했다. 대상 8개 테이블의 전후 행 수 일치와 생성 ID 미존재가 확인 범위이며 기존 모든 행의 값·해시는 비교하지 않았다. 상세 assertion과 미검증 범위는 `docs/TEST_RESULTS.md`를 참조한다.
- 기존 HearingAid의 하위 참조 6종 삭제 차단은 4-5-2 Oracle PASS 및 이전 68개 결합 회귀의 mock PASS를 유지한다. 삭제 서비스와 관련 기존 Query Method는 변경되지 않았으며 이번 3개 Oracle 테스트에서는 HearingAidService.delete를 직접 재호출하지 않았다.
- 20:52 KST 실행 당시 미확인 상태 기록의 USER 일반 수정, 검사 결과 단독 삭제, 일부 권한·참조 차단 및 HTTP 매핑의 검증이 부족하여 완료 판정을 보류했다. 후속 보강 및 실제 실행 결과는 31.1~31.2에 기록한다. 실제 인증·세션·CSRF는 5단계 대상이다.
- ERR-060 해결 상태를 유지하고 ERR-042 재발 및 신규 ERR-061(HTML 경로 조회 오류)을 해결 기록했다. 집계는 61건, 해결 59건, 부분 해결 2건, 해결률 96.72%, 다음 ERR-062다.
- 당시 COMMIT-017은 남은 필수 검증 승인 및 보강 후 판단하기로 했다. Git Add·Commit·Push는 수행하지 않았다.

### 31.1 필수 검증 보강 (2026-12-22 21:05 KST)

- 사용자 통합 승인에 따라 기존 Service/Controller/Oracle 테스트 3개 파일에 누락 시나리오를 보강했다. 운영 Java 변경 없음.
- 보강 Service 13/13, Controller 10/10 PASS(총 23, XML 2.827초, Gradle 1분 16초). 기존 DTO 6/6 및 Member/HearingAid 결합 회귀 68/68, 최종 빌드의 앞선 PASS를 유지한다.
- 기존 Oracle 3/3 PASS 이력에 더해 필요한 실제 Oracle 검증 4개(`supplement*`)를 작성·컴파일했다. 당시 비밀번호 미전달로 신규 Oracle 실행은 BLOCKED였으며 해당 신규 4개만 후속 실행 대상으로 지정했다.
- 당시 COMMIT-017은 신규 Oracle 4개 및 fixture 복구 확인 전까지 보류했다. 누락 항목별 결과는 `docs/TEST_RESULTS.md`를 참조한다.

### 31.2 최종 완료 확인 (2026-12-22 21:16 KST)

- 사용자 `RelatedCrudOracleIntegrationTests.supplement*` 실제 실행 성공: PASSWORD_ENV_CHECK=PASS, BUILD SUCCESSFUL in 15s, TEST_EXIT_CODE=0. 최신 XML/HTML 생성·수정 시각 21:16:13 KST, 테스트 4/4 PASS, failures/errors/skipped=0, suite time=7.258초. 이전 3/3과 별도 실행 합산 Oracle 7/7 PASS, suite time 합계 15.012초. 누적 비DB 29/29 PASS도 별도 실행 합산이다.
- 설정 최신 순서/동률·참조 변경 거부, 인접 사용 기록·잘못된 설정 참조, 미확인 상태의 USER 수정·잘못된 피드백 사용 참조, 청력검사 결과 단독 삭제 commit 및 실제 자식 삭제 중 부모 삭제 실패 주입 rollback, 기기 삭제와 하위 기록 등록 경쟁을 검증했다. 이전 미검증 필수 항목은 보강 테스트 및 기존 결과를 통해 해소되었다.
- 테스트 전용 USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST, CON_NAME=FREEPDB1, 각 테스트 전후 대상 8개 테이블 행 수 일치 및 fixture 정리·미존재 assertion PASS. 전체 기존 행 값/해시 동일성은 NOT TESTED, IDENTITY 증가분 제외. 실제 인증·세션·CSRF는 5단계 대상이다.
- 4-6~4-10 최종 완료. COMMIT-017 필요, 추천 메시지 `feat: 보청기 설정·사용 기록·청력검사 및 피드백 기능 구현`. 사용자 실행 결과와 Codex의 증거 대조·문서 갱신을 기록했으며 기존 코드·테스트·빌드 재실행·Git index 변경은 없었다. 다음 범위는 GitHub 반영 확인 후 4-11~4-15 통합 구현이다.

## 30. 4-5-2 HearingAid CRUD 통합 구현 및 검증 완료

- 파일 경로 중복과 Controller import 수정 결과를 확인했으며 최초 `compileJava compileTestJava`가 1분 15초에 PASS했다.
- Repository 정렬 Query Method, DTO 3개, USER 본인 CRUD Service, API 5개 Controller와 테스트 4개 클래스를 구현했다.
- 신규 비DB 19/19 PASS, Member 33개 포함 회귀 52/52 PASS, `build -x test` 10초 PASS, 최종 `compileTestJava` 29초 PASS, `git diff --check` PASS다.
- Oracle 통합 테스트 5개는 사용자 실제 실행에서 BUILD SUCCESSFUL in 15s, TEST_EXIT_CODE=0이었다. XML은 tests=5, failures=0, errors=0, skipped=0, time=7.663초다.
- `HEARINGHEALTHCARE_TEST`·CURRENT_SCHEMA·FREEPDB1, 실제 CRUD·rollback, 권한·소유권, 하위 참조 6종, Product 잠금 대기 후 비활성화·삭제 경쟁, 테스트 fixture 정리 assertion이 모두 PASS했다.
- 기존 데이터 보호는 rollback fixture 미존재와 경합 fixture의 생성 ID 삭제 확인 범위다. 전체 스키마 데이터 해시 또는 모든 기존 행의 완전 동일성 비교는 수행하지 않았다.
- ERR-054~059를 반영해 오류 집계는 59건, 해결 57건, 부분 해결 2건, 해결률 96.61%, 다음 번호 ERR-060이다.
- ERR-051에 동일 환경변수 미전달 재발과 단일 PowerShell 블록 재실행 성공을 추가했다. 신규 오류 번호와 59건 집계는 변경하지 않았다.
- 4-5-2는 완료이며 COMMIT-016 반영 대상이다. Git 작업은 수행하지 않았고 DTO 3개의 기존 staged `A`와 최신 Working Tree 차이를 보존했다.
- 다음 개발 범위는 별도 작업의 4-6~4-10 보청기 설정·사용/상태 기록·청력검사/결과·사용자 피드백 통합 구현이다.

기준일: 2026-12-22

이 문서는 실제 구현 및 검증 결과만 완료로 기록한다. 계획된 작업, 미실행 검증, 차단된 테스트를 구분한다.

## 1. 전체 진행 현황

| 단계 | 작업 | 상태 |
| --- | --- | --- |
| 1 | 초기 개발환경 및 프로젝트 구조 구축 | 완료 |
| 2 | Oracle DB 구축 및 Spring Boot 연결 | 완료 (검증 BLOCKED 3건 별도 기록) |
| 문서 | README.md, AGENTS.md, PROGRESS.md 작성 및 Git 반영 | 완료, COMMIT-003 Push 확인 |
| 3 | Entity 및 Repository 구현 | 완료, COMMIT-004 Push 확인 |
| 4 | Service, Controller, DTO 및 CRUD 검증 | 승인 범위 완료·COMMIT-020 반영 확인 |
| 5 | 로그인 및 권한 관리 | 최종 완료 (비DB 53/53·React 11/11·Oracle HTTP 3/3 PASS, COMMIT-021 대기) |
| 후속 | AI Agent | 예정 |
| 후속 | 지도학습 4개 기능 | 예정 |
| 후속 | 비지도학습 3개 기능 | 예정 |
| 후속 | 통합 검증 | 예정 |

3단계 이후 세부 작업은 최종 제출 개발계획서 및 사용자 승인 기준에 따른다. 초기 스켈레톤 생성은 기능 구현 완료에 포함하지 않는다.

## 2. 2026-12-11 — 초기 개발환경 구축

- 단일 프로젝트 및 Java MVC 스켈레톤, React/Vite, Python/FastAPI 초기 구조 구성.
- `.gitignore` 작성 및 Git 초기화.
- GitHub Private 저장소 연결 및 최초 커밋 구성. 초기 커밋은 94개 추적 파일, 2,271줄이다.
- 최초 커밋 메시지는 2026-12-14 사용자 승인에 따라 정리되었으며, 아래 Git 기록에는 최종 SHA를 사용한다.

## 3. 2026-12-14 — Oracle DB 구축 및 Spring Boot 연결

### 변경 파일

| 파일 | 내용 |
| --- | --- |
| `database/schema.sql` | 최종 DDL, 310줄, CREATE TABLE 16개, 명시적 제약조건 104개 |
| `database/data.sql` | 초기 데이터 정책 기록, 승인된 초기 데이터 없음, 실행 SQL 없음 |
| `docs/ERD.md` | 확정 DB 구조 및 관계 문서 |
| `src/main/resources/application.properties` | Spring Boot와 Oracle 접속 설정 |

`schema.sql` 복구 후 확인된 SHA-256:

```text
55FD4081EDA2EE7541FBBF185372E3FDBC70C0A4E8448E12B325551C1FF38F3A
```

### 실제 검증 결과

| 검증 대상 | 결과 |
| --- | --- |
| Oracle 테이블 | 16/16 일치 |
| 컬럼 | 152/152 일치 |
| PK | 16/16 일치 |
| FK | 23/23 일치 |
| UNIQUE | 7/7 일치 |
| CHECK | 58/58 일치 |
| IDENTITY | 16/16 일치 |
| View | 0/0 일치 |
| 명세 비교 합계 (컬럼·제약조건·IDENTITY) | 272/272 일치 |
| 개발용·테스트용 DB 구조 비교 | 337/337 PASS |
| 실제 제약조건 테스트 | 391건: PASS 388 / FAIL 0 / BLOCKED 3 |
| 테스트 데이터 복구 | 16/16 PASS |
| 개발용 DB 데이터 보호 | PASS, 전체 데이터 0건 |
| 개발용 IDENTITY LAST_NUMBER 확인 | 16개 모두 1, 테스트로 인한 번호 소비 없음 |
| 테스트 전용 스키마 삭제 | PASS |
| SQL Developer 테스트용 접속 정보 삭제 | PASS |
| Spring Boot–Oracle 연결 | PASS |
| HTTP 응답 확인 | 200 |
| 서버 종료 및 테스트 환경변수 제거 | PASS |
| GitHub ERD 실제 렌더링 | PASS (2026-12-14, GitHub Preview 화면 확인) |

### BLOCKED 및 후속 검증

`MEASUREMENT_METHOD`, `RESULT_STATUS`, `VERIFIED_FAULT_STATUS` 관련 단일 CHECK 테스트 3건은 중복 적용된 복합 CHECK가 먼저 동작하여 단일 CHECK의 독립적인 거부 동작을 확인하지 못했다. 잘못된 데이터 자체는 거부되었다. 따라서 391건 전체를 PASS로 기록하지 않는다.

| 후속 검증 | 상태 |
| --- | --- |
| PK 범위 직접 위반 검증 16건 | NOT TESTED |
| Java 입력값 검증 | NOT TESTED |
| JPA Entity 매핑 | NOT TESTED |
| Repository 기능 검증 | NOT TESTED |
| Service 회원 소유권 검증 | NOT TESTED |
| 실제 CRUD 통합 검증 | NOT TESTED |
| Gradle 전체 테스트 | NOT TESTED |

## 4. Git 기록

저장소: `bamboo-13-tree/ai-hearing-healthcare` (Private)

| 번호 | 커밋 메시지 | SHA | 상태 |
| --- | --- | --- | --- |
| COMMIT-001 | chore: 보청기 헬스케어 프로젝트 초기 개발환경 구축 | `42a93e6ecc1cb9bd900d4c719a70f11f5afe8891` | Push 확인 |
| COMMIT-002 | feat: Oracle 데이터베이스 구축 및 Spring Boot 연동 | `425e5ac3089f9e915e246911b0bb2bc0a313f3a8` | Push 확인 |
| COMMIT-003 | docs: 프로젝트 개발 지침 및 진행 기록 작성 | `e7840728d40f8e71835bad8f2b8db5b48738af1c` | Push 확인, `main`과 `origin/main` 일치 |
| COMMIT-004 | feat: Entity 및 Repository 구현 | `e1ddf72d9125291bab2902862a93f5e033a39b3f` | Push 확인, `main`과 `origin/main` 일치 |
| COMMIT-005 | test: 테스트용 DB 연결 보호 및 초기 스키마 검증 분리 | `75412b319ba4afd35ce16ae73f6481eb04866c8e` | 2026-12-16 Push 확인, `main`과 `origin/main` 일치 |
| COMMIT-006 | docs: 프로젝트 공통 개발 지침 및 세션 인수인계 규칙 확정 | `4a48d644570cc09407c93f5573e8547501ebf0cd` | Push 확인, `main`과 `origin/main` 일치 |
| COMMIT-007 | docs: 포트폴리오 관리 문서 구축 및 오류 기록 통합 | `7c9a4087ea22906368923af185e3fe921316140c` | Push 확인, `main`과 `origin/main` 일치 |
| COMMIT-008 | feat: Product CRUD 구현 및 Oracle 통합 검증 | `f7d6d61c40b54f3bc8adb3d11844530d4549282a` | 2026-12-17 Push 확인, `main`과 `origin/main` 일치 |
| COMMIT-009 | docs: Product CRUD 완료 상태 및 오류 기록 갱신 | `bdba3bd835e9af7b1ba1d66828fe55714facb284` | Push 확인 |
| COMMIT-010 | test: Argon2id 의존성 추가 및 성능 검증 | `024a110a3c6e0381c364264d1cc123af672fb5f2` | 2026-12-18 Push 확인, 로컬 및 원격 HEAD 일치 |
| COMMIT-011 | feat: Argon2id 비밀번호 해시 적용 및 보안 검증 | `27455e938e3e6737519c910e2feb59c0e54ff0e6` | 2026-12-21 Push 확인, 로컬 및 원격 HEAD 일치 |
| COMMIT-012 | feat: Member DTO 입력값 검증 구현 | `18c933690baf5cbb0187c4f1122396549f9ad85d` | 2026-12-21 23:55 KST Push 및 로컬·origin/main·실제 원격 SHA 일치 확인 |
| COMMIT-013 | feat: MemberService 상세 업무 로직 구현 | `14d40b6cc47707e8c292635170310b1ee9370dda` | 2026-12-22 01:38 KST Push 및 로컬·원격 HEAD 일치 확인 |

2026-12-14 COMMIT-002 반영 직후 확인: `main`과 `origin/main`이 동일 SHA를 가리켰으며 커밋 2개, 추적 파일 97개, working tree clean, 미반영 커밋 0개였다. 이는 문서 추가 이전 상태이다.

2026-12-18 COMMIT-010 반영 직후 확인된 HEAD는 `024a110a3c6e0381c364264d1cc123af672fb5f2`이며 작업 브랜치는 `main`이다. 당시 전체 Commit은 10개였으며 로컬 HEAD, origin/main 및 실제 원격 HEAD가 일치하였다.

COMMIT-011은 Argon2id 운영 Encoder 적용, 실제 Bean 검증 및 관련 문서 정리 이후 2026-12-20 Commit을 완료하였으며, 2026-12-21 IntelliJ IDEA를 통한 Push 및 원격 반영 검증을 완료하였다.

COMMIT-011 반영 직후 HEAD는 `27455e938e3e6737519c910e2feb59c0e54ff0e6`이며, 로컬 HEAD, origin/main 및 GitHub 원격 HEAD가 일치하였다. 전체 Commit은 11개였다.

2026-12-18 사용자 승인에 따라 COMMIT-011부터 IntelliJ IDEA의 Git 기능을 기본 반영 방식으로 사용한다. Commit 대상 선택, Commit 및 Push는 사용자가 직접 수행하며 ChatGPT와 Codex는 직접 실행하지 않는다.

COMMIT-012는 2026-12-21 23:49:05 KST에 생성되고 23:55 KST에 Push되었다. 신규 6개, 수정 10개, 삭제 0개, 추가 935줄, 삭제 11줄이며 누적 Commit은 12개였다. 반영 당시 Working Tree Clean과 로컬 HEAD·origin/main·실제 원격 SHA 일치를 확인하였다.

COMMIT-013은 2026-12-22 01:34:28 KST에 생성되고 01:38 KST에 Push되었다. 신규 1개, 수정 12개, 삭제 0개, 전체 13개 파일, 추가 1,268줄, 삭제 7줄이며 누적 Commit은 13개였다. 반영 당시 Working Tree Clean과 로컬·원격 HEAD 일치를 확인하였다.

## 5. 2026-12-15 — Entity 및 Repository 구현 결과

### 5.1 실제 산출물과 정적 검토

| 항목 | 결과 | 판정 |
| --- | ---: | --- |
| Entity / Oracle 테이블 | 16 / 16 | PASS |
| 영속 필드 / `@Column` | 152 / 152 | PASS |
| PK `Long` / IDENTITY | 16 / 16 | PASS |
| FK `Long` | 23 | PASS |
| `Long` 필드 합계 | 39 | PASS |
| CLOB / `@Lob` | 11 / 11 | PASS |
| `LocalDate` / `LocalDateTime` | 3 / 36 | PASS |
| 기본 생성자 / Getter / Setter | 16 / 152 / 136 | PASS |
| PK Setter | 0 | PASS |
| Repository | 16 | PASS |
| Query Method | 일반 38 + 비관적 잠금 14 = 52 | PASS |

Entity별 필드 수는 Member 8, Product 9, HearingAid 11, HearingAidSetting 8, HearingAidUsageLog 11, HearingAidStatusLog 15, HearingTest 10, HearingTestResult 9, UserFeedback 9, Recommendation 10, MlAnalysisResult 14, Notice 7, Faq 9, Inquiry 8, InquiryAnswer 6, CompanyInfo 8이다. 16개 모두 `@Entity`, `@Table`, `@Id`, `GenerationType.IDENTITY`, 기본 생성자와 PK를 제외한 Setter를 사용한다. FK는 객체 연관관계 대신 확정 설계대로 `Long` 필드로 유지하며 Cascade를 사용하지 않는다. CHECK, DEFAULT 및 FK 제약조건은 동결된 `schema.sql`과 Service 정책에서 관리하므로 Entity에 중복 선언하지 않는다.

### 5.2 Repository 최종 목록

| Repository | Query Method |
| --- | --- |
| MemberRepository | findByLoginId, findByEmail, existsByLoginId, existsByEmail, findLockedByMemberId |
| ProductRepository | findByStatus, existsByManufacturerAndModelName, findByManufacturerAndModelName, findLockedByProductId |
| HearingAidRepository | findByMemberId, findByHearingAidIdAndMemberId, existsByProductId, findLockedByHearingAidId |
| HearingAidSettingRepository | findByHearingAidIdOrderBySettingAtDescSettingIdDesc, existsByHearingAidId, findLockedBySettingId |
| HearingAidUsageLogRepository | 두 중복 검사 메서드, existsByHearingAidId, existsBySettingId, findByHearingAidId, findLockedByUsageLogId |
| HearingAidStatusLogRepository | findByHearingAidIdOrderByMeasuredAtDesc, existsByHearingAidId, findLockedByStatusLogId |
| HearingTestRepository | findByMemberIdOrderByTestDateDesc, findLockedByHearingTestId |
| HearingTestResultRepository | findByHearingTestId |
| UserFeedbackRepository | findByHearingAidId, existsByHearingAidId, existsBySettingId, existsByUsageLogId, findLockedByFeedbackId |
| MlAnalysisResultRepository | findByAnalysisKey, findByMemberId, existsByHearingAidId, findLockedByAnalysisId |
| RecommendationRepository | findByAnalysisId, findByRecommendationKey, existsByHearingAidId, existsBySettingId, findByHearingAidId |
| NoticeRepository | findByStatusOrderByCreatedAtDesc, findLockedByNoticeId |
| FaqRepository | findByStatusOrderByDisplayOrderAscFaqIdAsc, findLockedByFaqId |
| InquiryRepository | findByMemberId, findLockedByInquiryId |
| InquiryAnswerRepository | findByInquiryId, findLockedByInquiryId |
| CompanyInfoRepository | findByStatusOrderByDisplayOrderAscCompanyInfoIdAsc, findLockedByCompanyInfoId |

모든 Repository는 `JpaRepository<Entity, Long>`을 상속한다. JPQL, Native Query, `@Query`, Custom Repository 및 Lombok은 사용하지 않는다. 14개 잠금 메서드는 `@Lock(LockModeType.PESSIMISTIC_WRITE)`를 사용한다. PartTree 파싱은 52/52 PASS였고 실제 Oracle 실행도 52/52 PASS였다.

## 6. 3-7~3-10 Oracle 통합 검증 기록

### 6.1 3-7 및 3-8

- 테스트 전용 스키마와 개발용 스키마 상세 구조 비교: 337/337 PASS.
- `JpaRepositoryMappingIntegrationTests`: 5개 성공, 실패 0, 오류 0, 스킵 0. 사용자 전달 보고서 기준 전체 7.465초, 클래스 6.477초, 생성 시각 2026-12-15 12:01:04.
- 검증 범위: 접속 사용자·CURRENT_SCHEMA·FREEPDB1, Entity 16/필드 152, Repository Bean 16, Query Method 52, 잠금 선언 14, 초기 데이터 0건과 초기 IDENTITY 상태.
- 현재 로컬 XML은 후속 3-9 실행으로 덮어써져 3-8 결과를 다시 확인할 수 없다. 위 결과는 기존에 확인한 보고서와 사용자 전달 결과이다.

### 6.2 3-9 최초 실패와 최종 성공

- 최초 실행: 4개 중 성공 3, 실패 1. `HearingTestResult.outputLimitDb`에서 `expected: <95.00> but was: <95>` 발생.
- 원인: 값은 같지만 `BigDecimal.equals()`가 scale까지 비교하는데 `assertEquals`를 사용함.
- 수정: `outputLimitDb`와 같은 위험이 있던 `HearingAidSetting.volumeLevel`을 null 확인 후 `compareTo()` 수치 비교로 변경. 반올림·절삭·실수 변환·오차 허용은 사용하지 않음.
- Java 21 수치 비교 사례 5/5 PASS, `compileTestJava` PASS.
- 최종 `RepositoryExecutionIntegrationTests`: 4개 성공, 실패 0, 오류 0, 스킵 0. 현재 XML 기준 클래스 소요 6.952초, timestamp `2026-12-15T05:07:59.254Z`; 사용자 전달 HTML 기준 전체 7.889초, 클래스 6.955초, 생성 시각 2026-12-15 14:08:06.
- 최종 Gradle 콘솔 종료 코드는 전달받지 않아 NOT TESTED로 구분한다. XML/HTML 결과는 4/4 PASS이다.
- 검증 범위: Entity 16개 CRUD, 일반 Query Method 38개, 잠금 Query Method 14개, 사용 시간 중복 11개 사례, Commit/Rollback 잠금 해제 및 Rollback 데이터 복구.
- 14개 잠금 메서드는 각각 쓰기 트랜잭션에서 호출했다. 독립 트랜잭션 간 실제 잠금 경쟁은 `MemberRepository.findLockedByMemberId`를 대표 사례로 검증했으며, 14개 각각에 별도 동시성 경쟁 테스트를 수행한 것은 아니다.

### 6.3 실제 오류 및 경고

1. SQL Developer PL/SQL 데이터 건수 조회에서 `ORA-06550`, `PLS-00103`이 발생했다. `/` 구분자와 실행 방식 차이가 원인이었고 재실행으로 32개 테이블 조회에 성공했다. 소스와 DB 구조 변경은 없었다.
2. BigDecimal scale 비교 오류는 위 6.2와 같이 해결했고 최종 4/4 PASS를 확인했다.
3. Mockito/Byte Buddy Java Agent 동적 로딩 경고가 발생했으나 Java 21 테스트를 중단시킨 오류는 아니었다. 향후 JDK 호환성 검토 대상으로 남기며 현재 build.gradle, JVM 옵션 및 의존성은 변경하지 않았다.

### 6.4 3-10 테스트 스키마 삭제 및 개발 DB 보호

아래 결과는 이번 문서 작업에서 Oracle에 재접속한 결과가 아니라 사용자가 SQL Developer에서 직접 확인한 결과이다.

- 테스트 스키마 삭제 전: TABLE 16, INDEX 34, LOB 11, SEQUENCE 16, 합계 77; 데이터 0건; 제약조건 104개 ENABLED/VALIDATED; IDENTITY LAST_NUMBER 모두 21.
- 의존 객체와 연결 트랜잭션이 없음을 확인하고 `DROP USER HEARINGHEALTHCARE_TEST CASCADE` 실행.
- 삭제 후 TEST_USER_COUNT, TEST_OBJECT_COUNT, TEST_SESSION_COUNT, TEST_QUOTA_COUNT 모두 0.
- 개발 DB: 테이블 16, 컬럼 152, NOT NULL 119, NULL 허용 33, DEFAULT 14, PK 16, FK 23, CHECK 58, UNIQUE 7, 제약조건 104 ENABLED/VALIDATED, IDENTITY 16, 데이터 0건.
- 개발 DB IDENTITY 정책과 내부 시퀀스 이름은 유지됐고 LAST_NUMBER는 모두 1이었다. 이는 메타데이터 확인값이며 과거 SQL 이력이나 다음 실제 발급 번호 전체를 증명하지 않는다.

## 7. 3-11 실제 어노테이션 사용 기록

3-11 작업 당시 `src/main/java`와 `src/test/java`의 실제 코드 출현 횟수이다. 주석 문자열은 제외했다. 이후 개발 단계에서 추가된 어노테이션과 사용 횟수는 관련 후속 기록 및 docs/ANNOTATIONS.md에서 관리한다.

| 어노테이션 | import / 기술 | 횟수 | 실제 위치와 목적 |
| --- | --- | ---: | --- |
| `@Entity` | `jakarta.persistence.Entity` / JPA | 16 | Entity 클래스 16개; 영속 엔티티 선언 |
| `@Table` | `jakarta.persistence.Table` / JPA | 16 | Entity 클래스 16개; Oracle 테이블명과 UNIQUE 제약 지정 |
| `@Id` | `jakarta.persistence.Id` / JPA | 16 | 각 Entity PK 필드 |
| `@GeneratedValue` | `jakarta.persistence.GeneratedValue` / JPA | 16 | 각 PK; `strategy = GenerationType.IDENTITY`로 Oracle GENERATED ALWAYS AS IDENTITY 사용 |
| `@Column` | `jakarta.persistence.Column` / JPA | 152 | 모든 영속 필드; `name`, `nullable`, `length`, `precision`, `scale`로 동결 DDL 매핑 |
| `@Lob` | `jakarta.persistence.Lob` / JPA | 11 | Product 등 CLOB 문자열 필드; 대용량 문자 데이터를 Oracle CLOB로 매핑 |
| `@UniqueConstraint` | `jakarta.persistence.UniqueConstraint` / JPA | 7 | Member 2, HearingTestResult 1, MlAnalysisResult 1, Recommendation 2, InquiryAnswer 1; 단일·복합 UNIQUE 이름과 컬럼 지정 |
| `@Lock` | `org.springframework.data.jpa.repository.Lock` / Spring Data JPA | 14 | 14개 Repository 잠금 조회 메서드; `PESSIMISTIC_WRITE`, 활성 트랜잭션 필요 |
| `@SpringBootTest` | `org.springframework.boot.test.context.SpringBootTest` | 3 | 초기 context 테스트 1개와 통합 테스트 2개; Spring 전체 컨텍스트 구성 |
| `@Autowired` | `org.springframework.beans.factory.annotation.Autowired` | 22 | 3-8에서 3개, 3-9에서 19개 필드 주입 |
| `@Test` | `org.junit.jupiter.api.Test` / JUnit 5 | 10 | 초기 테스트 1, 3-8 테스트 5, 3-9 테스트 4 |
| `@DynamicPropertySource` | `org.springframework.test.context.DynamicPropertySource` | 2 | 두 통합 테스트의 정적 설정 메서드; 테스트 Oracle URL·사용자·환경변수 비밀번호와 `ddl-auto=validate`, SQL init 차단을 우선 적용 |
| `@SpringBootApplication` | `org.springframework.boot.autoconfigure.SpringBootApplication` | 1 | 애플리케이션 시작 클래스; 초기 프로젝트부터 존재 |
| `@Override` | `java.lang.Override` | 1 | ServletInitializer의 configure 재정의; 초기 프로젝트부터 존재 |

3단계에서 Entity 매핑 어노테이션, Repository `@Lock`, 신규 통합 테스트의 `@SpringBootTest`, `@Autowired`, `@Test`, `@DynamicPropertySource`가 작업 변경에 포함됐다. 사용자가 수업에서 처음 배운 어노테이션인지는 확인할 수 없어 미확인이다.

주의사항: `@Column`은 DB CHECK와 DEFAULT를 모두 대체하지 않으며 Service 입력 검증도 대체하지 않는다. `@Lob`은 문자열 길이 검증 자체를 제공하지 않는다. `@UniqueConstraint`는 DB 무결성의 최종 방어선이며 사전 중복 검사와 동시성 처리가 별도로 필요하다. `@Lock(PESSIMISTIC_WRITE)`는 트랜잭션 안에서 사용해야 하며 잠금 순서와 범위를 Service 단계에서 일관되게 설계해야 한다. `@DynamicPropertySource`는 테스트 설정을 덮어쓰지만 대상 스키마의 존재 자체를 생성하지 않는다.

대표 실제 위치와 적용 코드는 다음과 같다. Entity 16개는 대체로 각 파일 13~45행에 클래스·필드 어노테이션이 있고, Repository 잠금은 각 파일 16~33행, 3-8 테스트 어노테이션은 71·139·153~162행, 3-9 테스트 어노테이션은 64·80·94~205행에 있다.

```java
@Entity
@Table(name = "HEARING_TEST_RESULTS", uniqueConstraints = @UniqueConstraint(
        name = "UNIQUE_HEARING_TEST_RESULTS_84",
        columnNames = {"HEARING_TEST_ID", "EAR_SIDE", "FREQUENCY_HZ", "MEASUREMENT_METHOD"}))
class HearingTestResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "HEARING_TEST_RESULT_ID", nullable = false, precision = 19)
    private Long hearingTestResultId;

    @Column(name = "OUTPUT_LIMIT_DB", precision = 6, scale = 2)
    private BigDecimal outputLimitDb;
}

@Lob
@Column(name = "DESCRIPTION")
private String description;

@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<Member> findLockedByMemberId(Long memberId);

@SpringBootTest(properties = { "spring.jpa.hibernate.ddl-auto=validate" })
class RepositoryExecutionIntegrationTests {
    @DynamicPropertySource
    static void registerTestDatabase(DynamicPropertyRegistry registry) { /* 환경변수 등록 */ }

    @Autowired
    private MemberRepository memberRepository;

    @Test
    void executesCrudForAllEntitiesAndAllGeneralQueryMethods() { /* 실제 검증 */ }
}
```

`GenerationType.IDENTITY`는 INSERT 시 Oracle IDENTITY가 생성한 키를 JPA Entity의 `Long` PK에 돌려받는 전략이다. 번호 연속성을 보장하지 않으며 애플리케이션이 PK를 직접 지정하지 않는다. `precision`과 `scale`은 NUMBER 전체 자릿수와 소수 자릿수 매핑이고 `length`는 VARCHAR2 CHAR 길이 계약에 대응한다. `nullable=false`는 JPA 메타데이터 표현이며 확정 DDL의 NOT NULL과 실제 Service 검증을 함께 유지한다.

## 8. 통합 테스트 재현 및 안전성

### 8.1 재현 전제와 순서

`HEARINGHEALTHCARE_TEST`는 4-2-2에서 재구축되어 4단계 최종 검증까지 유지한다. 현재는 실제 테스트 INSERT로 초기 IDENTITY 상태를 벗어났으므로 `initialSchemaTest`를 다시 실행하지 않는다. 신규 스키마를 다시 구축해야 하는 경우에만 SYS/FREEPDB1 확인 → 개발 DB 보호 기준 확보 → CREATE SESSION/TABLE/SEQUENCE와 USERS 500M quota 부여 → 확정 `schema.sql` 적용 → 337개 구조 비교 → 데이터 0건/IDENTITY 초기 상태 확인 → initialSchemaTest 실행 → 결과 보존 → 일반 test 실행 순서를 지킨다. 실제 비밀번호는 기록하지 않고 `HEARING_TEST_DB_PASSWORD`로만 전달한다.

```powershell
$securePassword = Read-Host "HEARINGHEALTHCARE_TEST password" -AsSecureString
$passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
try {
    $env:HEARING_TEST_DB_PASSWORD =
        [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)
    .\gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.JpaRepositoryMappingIntegrationTests"
    if ($LASTEXITCODE -ne 0) { throw "3-8 integration test failed." }
    .\gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.RepositoryExecutionIntegrationTests"
    if ($LASTEXITCODE -ne 0) { throw "3-9 integration test failed." }
}
finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
    Remove-Item Env:HEARING_TEST_DB_PASSWORD -ErrorAction SilentlyContinue
    $securePassword = $null
}
```

각 클래스 실행 직후 XML/HTML 및 콘솔 종료 코드를 별도로 보존한다. 후속 Gradle test 실행은 이전 보고서를 덮어쓸 수 있다.

### 8.2 전체 Gradle test 안전성

4-1에서 `HearinghealthcareApplicationTests`가 main DataSource를 상속해 개발 DB에 접속할 수 있는 구성 위험을 확인했다. 실제 개발 DB 접속 사고가 발생한 것으로 기록하지 않는다. 4-2-1에서 세 테스트 클래스 모두 URL과 사용자를 `HEARINGHEALTHCARE_TEST`로 고정하고 `HEARING_TEST_DB_PASSWORD`가 없으면 실행을 차단하도록 개선했다. 초기 데이터 0건과 LAST_NUMBER=1 검증은 `@Tag("initial-schema")`로 분리했으며 일반 `test`와 `build`에서는 제외한다. 두 Task를 함께 지정하면 `initialSchemaTest`가 먼저 실행되고 각 Test Task의 `maxParallelForks`는 1이다.

## 9. 3-12 최종 검토 및 COMMIT-004 준비

### 9.1 보호 파일

| 파일 | SHA-256 | 결과 |
| --- | --- | --- |
| 개발계획서 | `B2D8D252C85CEAA20D5B916FB7FBDFE16287EF1896CD511148787E16287E0276` | PASS |
| `database/schema.sql` | `55FD4081EDA2EE7541FBBF185372E3FDBC70C0A4E8448E12B325551C1FF38F3A` | PASS |
| `JpaRepositoryMappingIntegrationTests.java` | `F1E1FABF1E71BF71A5D6F54B3B9BE0A2B0E8CAF66614518CC2F57391D008D82F` | PASS |
| `RepositoryExecutionIntegrationTests.java` | `0611454B20C04F91955E26E1671F13CB49ABA4E2AE659A83C5091CE8637362B2` | PASS |

### 9.2 검증 범위와 미완료 항목

- 실제 통합 테스트: 서로 다른 시점에 실행한 3-8 5개와 3-9 4개, 합계 9개 PASS. 전체 Gradle test 한 번으로 9개를 실행한 결과는 아니다.
- 이번 3-11~3-12에서는 Oracle 접속, DDL/DML, 통합 테스트, 전체 test/build를 실행하지 않는다.
- 별도 DB 제약조건 거부·허용 3건과 PK 범위 직접 위반 16건은 기존 기록대로 BLOCKED/NOT TESTED이다.
- CRUD API 입력 검증·소유권·업무 트랜잭션, 로그인·권한, AI Agent, 지도/비지도학습 및 전체 통합은 아직 구현·검증하지 않았다.
- COMMIT-004는 `e1ddf72d9125291bab2902862a93f5e033a39b3f`로 Commit·Push 완료했다.

### 9.3 DB 비접속 컴파일 및 빌드 검증

`assemble --dry-run`에서 compileJava, processResources, classes, resolveMainClassName, bootWar, jar, war, assemble만 확인됐고 test Task는 포함되지 않았다. 이어 실제 실행한 결과는 다음과 같다.

| 명령 | 결과 | 종료 코드 | 소요 시간 | Task 상태 |
| --- | --- | ---: | ---: | --- |
| `.\gradlew.bat --no-daemon compileJava` | BUILD SUCCESSFUL | 0 | 6.821초 | compileJava UP-TO-DATE |
| `.\gradlew.bat --no-daemon compileTestJava` | BUILD SUCCESSFUL | 0 | 7.092초 | compileJava/processResources/classes/compileTestJava UP-TO-DATE |
| `.\gradlew.bat --no-daemon assemble` | BUILD SUCCESSFUL | 0 | 7.170초 | 6 actionable tasks, 6 UP-TO-DATE |

`assemble`은 기존 `build/libs` 산출물을 확인·유지했으며 테스트와 Oracle 접속은 실행하지 않았다. Gradle의 configuration cache 권고 외 컴파일·조립 오류나 경고는 없었다. 컴파일 성공은 향후 CRUD 업무 기능 검증을 의미하지 않는다.

## 10. 2026-12-15 — 4-1 및 4-2 테스트 안전성

### 10.1 4-1 정적 검토

- Controller 16, Service 17, common 7, security 2는 기본 구조이고 DTO Java 파일과 CRUD 전용 테스트는 아직 없다.
- 기존 contextLoads의 개발용 DB 접속 가능성, 초기 IDENTITY 검증과 반복 CRUD 테스트의 순서 의존성을 확인했다.
- ActorContext를 사용하지 않고 서버에서 확인한 `Long` 회원 ID를 Service에 전달하는 계약, PasswordEncoder 최소 선행, 업무별 DTO 패키지와 4-1~4-20 순서를 사용자 승인으로 확정했다.

### 10.2 4-2-1 구현

- `HearinghealthcareApplicationTests`: `@DynamicPropertySource`, 테스트 URL·사용자 고정, 비밀번호 환경변수 누락 차단, USER/CURRENT_SCHEMA/FREEPDB1 확인.
- `JpaRepositoryMappingIntegrationTests`: 초기 전용 `keepsTestSchemaEmptyAndIdentityMetadataUnconsumed`에 `@Tag("initial-schema")` 적용, 반복 가능한 `verifiesRepeatableTestSchemaAndIdentityConfiguration` 추가. 기존 Assertion은 제거하지 않았다.
- `build.gradle`: 일반 test에서 초기 태그 제외, `initialSchemaTest` 등록, 두 Task `maxParallelForks=1`, 함께 실행할 때 초기 Task 우선, build에 초기 Task 자동 포함 없음.
- `RepositoryExecutionIntegrationTests`와 BigDecimal, 잠금, Rollback, 데이터 정리 코드는 변경하지 않았다. 신규 의존성도 추가하지 않았다.
- `compileTestJava`, `tasks --all`, `test/initialSchemaTest/build --dry-run`, `assemble` 및 순서 보완 dry-run 5개는 모두 종료 코드 0이었다.

### 10.3 4-2-2 테스트 스키마 및 실제 검증

사용자가 SQL Developer에서 `HEARINGHEALTHCARE_TEST`를 재구축했다. 권한은 CREATE SESSION/TABLE/SEQUENCE, ADMIN_OPTION 없음, 별도 ROLE 없음, USERS quota 500M이다. 확정 schema.sql을 적용해 TABLE 16, INDEX 34, LOB 11, SEQUENCE 16, 합계 77개 객체를 생성했다. 개발·테스트 DB 구조 비교는 TABLE 16, COLUMN 152, CONSTRAINT 104, KEY_COLUMN 49, IDENTITY 16으로 337/337 PASS였고 길이 위험과 교차 스키마 FK는 0이었다.

| 실행 | 결과 | 테스트 | 성공/실패/스킵 | 사용자 전달 테스트 시간 | Gradle 시간 |
| --- | --- | ---: | --- | ---: | ---: |
| initialSchemaTest | BUILD SUCCESSFUL, exit 0 | 1 | 1/0/0 | 7.223초 | 16초 |
| 일반 test 최초 | BUILD SUCCESSFUL, exit 0 | 10 | 10/0/0 | 10.221초 | 19초 |
| 일반 test 반복 | BUILD SUCCESSFUL, exit 0 | 10 | 10/0/0 | 9.641초 | 18초 |
| 전체 build | BUILD SUCCESSFUL, exit 0 | 10 | 10/0/0 | 9.826초 | 21초 |

현재 로컬 XML에서도 initialSchemaTest 1/1과 최종 build의 HearinghealthcareApplicationTests 1, JpaRepositoryMappingIntegrationTests 5, RepositoryExecutionIntegrationTests 4가 모두 실패·오류·스킵 0임을 확인했다. XML 클래스 시간은 초기 6.160초, 최종 일반 세 클래스 합계 8.831초이며 위 표의 사용자 전달 전체 테스트 시간과 구분한다. 서로 다른 테스트 메서드는 11개이고 반복 실행을 포함한 누적 성공 횟수는 31회이지 서로 다른 테스트 31개가 아니다.

전체 build에서 8개 Task가 실행됐고 `plain.jar` 53,877 bytes, `plain.war` 52,810,586 bytes, 실행 WAR 63,354,424 bytes를 생성했다. 산출물의 실제 배포·실행은 NOT TESTED이다.

최종 데이터는 양쪽 스키마 모두 0건이고 제약조건 104개 ENABLED/VALIDATED이다. 개발 DB LAST_NUMBER는 모두 1, 테스트 DB는 MEMBERS 41과 나머지 15개 21이며 정상적인 테스트 INSERT 결과로 유지하고 초기화하지 않는다. 테스트 스키마는 4단계 종료까지 유지한다.

### 10.4 어노테이션과 미검증

- 신규 `@Tag`: `org.junit.jupiter.api.Tag`, 1회, 초기 스키마 검증 분류. 태그 자체는 실행 순서를 보장하지 않아 Gradle includeTags/excludeTags와 순서 설정을 함께 사용한다.
- `@DynamicPropertySource`는 contextLoads에 추가되어 프로젝트 전체 3회, `@Autowired`는 DataSource 필드에 추가되어 전체 23회이다.
- 단일 CHECK 독립 검증 3건 BLOCKED, PK 범위 직접 위반 16건 NOT TESTED, 비밀번호 미설정 차단 별도 실행 NOT TESTED, 빌드 산출물 배포·실행 NOT TESTED를 유지한다.

## 11. 사용자 승인 및 4단계 계약

- 4단계 동안 테스트 스키마 유지, Rollback 우선, 자신이 생성한 Commit 데이터만 정리, IDENTITY 증가 허용 및 초기화 금지.
- ActorContext 금지, 서버 확인 `Long` 회원 ID 전달, Service에서 회원·ROLE·소유권 검증, 실제 인증은 5단계.
- 회원 업무에 필요한 PasswordEncoder Bean과 해시만 4단계에서 최소 선행.
- 당시에는 DTO 업무별 패키지 14개와 JsonNode PATCH 계약을 승인하였다. 이후 사용자 승인에 따라 DTO 하위 패키지를 생성하지 않고 기존 dto 단일 패키지를 유지하는 방식으로 변경하였다. JsonNode PATCH 계약은 유지한다.
- CRUD 순서는 4-3 Product부터 4-20 기록 정리까지 AGENTS.md 8장의 확정 순서를 따른다.

## 12. COMMIT-005 반영 완료

- 2026-12-16 `75412b319ba4afd35ce16ae73f6481eb04866c8e`로 Commit·Push를 완료했고 로컬·원격 main 일치를 확인했다.
- ERR-017 테스트 실행 순서 오류는 해결됐다. 오류 관리창에 사용자가 실제 반영했는지는 현재 저장소와 작업 로그만으로 확인할 수 없어 별도 완료로 단정하지 않는다.
- COMMIT-005 반영 직후 working tree는 clean이었다.

## 13. 2026-12-16 — 4-2-3 공통 오류 응답 구현

### 13.1 구현

- 기존 `ApiErrorResponse`에 `code`, `message` final 필드, 전체 생성자와 Getter만 구현했다. Setter와 내부 오류 정보 필드는 추가하지 않았다.
- 기존 `GlobalExceptionHandler`에 `@RestControllerAdvice`와 `@ExceptionHandler`를 적용했다.
- 개발계획서 12.2의 오류 코드·HTTP 상태·한글 메시지 22개를 immutable Map 두 개로 관리한다.
- `ResponseStatusException`은 reason이 등록된 오류 코드이고 상태가 계약과 일치할 때만 공통 오류 응답으로 변환한다. 알 수 없는 reason은 원문을 노출하지 않고 기존 상태만 유지한다.
- 잘못된 JSON·본문, 자료형 불일치, 요청 파라미터 누락, Bean Validation 오류를 `INVALID_REQUEST` 또는 `INVALID_DATA_TYPE`으로 처리할 기반을 구현했다.
- 405·415 등 Spring `ErrorResponse`의 HTTP 상태와 헤더를 유지한다. 업무 오류로 매핑되지 않는 프레임워크 응답의 본문은 비워 둔다.
- 입력 검증 실패는 400, 반환값 검증 실패와 내부 메서드 검증 예외는 500으로 처리한다.
- reason이 없거나 등록 코드와 상태가 일치하지 않으면 예외의 상태와 헤더를 유지하고 빈 본문을 반환한다.
- 인증·접근 거부 예외는 기존 Spring Security 흐름으로 전달한다. 그 밖의 예상하지 못한 예외는 고정 메시지로 `INTERNAL_SERVER_ERROR` 500을 반환한다.
- DB 오류 메시지 파싱, 로그인·CSRF·AI·ML 실제 발생 처리, DTO·Controller·Service 구현은 수행하지 않았다.

### 13.2 검증

| 항목 | 결과 |
| --- | --- |
| 오류 상태 Map | 22/22 정적 일치 PASS |
| 오류 메시지 Map | 22/22 정적 일치 PASS |
| `ApiErrorResponse` 필드 | 2개 PASS |
| 보완 전 `compileJava compileTestJava` | BUILD SUCCESSFUL, exit 0, 73.422초 |
| 보완 전 `assemble` | BUILD SUCCESSFUL, exit 0, 12.325초 |
| 보완 후 `compileJava compileTestJava` | BUILD SUCCESSFUL, exit 0, 9초 |
| 보완 후 `assemble` | BUILD SUCCESSFUL, exit 0, 9초 |
| 실제 HTTP 오류 응답 | NOT TESTED |
| Oracle 접속·DDL·DML | 수행하지 않음 |

Java main/test 파일 수는 76/3으로 유지되고 common 7, Entity 16, Repository 16, Controller 16, Service 17, security 2도 변하지 않았다. 신규·삭제·이동 클래스와 신규 의존성은 0개이다.

### 13.3 어노테이션 및 후속 검증

- `@RestControllerAdvice` (`org.springframework.web.bind.annotation.RestControllerAdvice`) 1회: 전역 REST 예외 처리 클래스 지정.
- `@ExceptionHandler` (`org.springframework.web.bind.annotation.ExceptionHandler`) 6회: 예외 유형별 처리 메서드 지정.
- 실제 HTTP에서 오류 코드와 JSON 직렬화, 입력·반환 검증 상태, 405·415 상태 및 헤더, 상태 예외의 폴백, 원본 예외 미노출과 정상 응답 영향은 4-2-9에서 요청 매핑과 안전한 테스트 DataSource 부재로 BLOCKED 판정됐다.
- 기존 미검증인 단일 CHECK 3건 BLOCKED, PK 범위 16건 NOT TESTED, 비밀번호 누락 차단 별도 실행 NOT TESTED, 빌드 배포·실행 NOT TESTED를 유지한다.

4-2-3 v2 보완 후 두 빌드는 모두 PASS했다. 4-2-9 실제 HTTP 검증은 BLOCKED였으며 GitHub 반영 범위와 시점은 아직 확정하지 않았다.

## 14. 2026-12-16 — 4-2-4 JacksonConfig 구현

### 14.1 실제 의존성과 구현

- runtimeClasspath 실제 선택 버전은 `tools.jackson.core:jackson-databind:3.1.7`, `org.springframework.boot:spring-boot-jackson:4.1.2`이며 Jackson BOM도 3.1.7이다.
- 기존 빈 `JacksonConfig`에 `@Configuration(proxyBeanMethods = false)`와 `JsonMapperBuilderCustomizer` Bean을 구현했다. 별도 `JsonMapper`나 HTTP 메시지 컨버터 Bean은 만들지 않아 Spring Boot MVC 자동 구성을 유지한다.
- POJO snake_case, 미등록 필드 거부, float→integer 및 scalar coercion 금지, textual 대상의 숫자·Boolean coercion 금지, JsonNode BigDecimal·명시적 null 보존을 설정했다.
- `JsonNode`와 Map의 키를 임의 변경하지 않으며 날짜·ID·범위·PATCH 업무 검증은 구현하지 않았다.

### 14.2 검증 결과

| 항목 | 결과 |
| --- | --- |
| `compileJava compileTestJava` | BUILD SUCCESSFUL, exit 0, 29.747초 |
| `assemble` | BUILD SUCCESSFUL, exit 0, 10.200초 |
| `12.3400` / `12.345` 보존 | Mapper 직접 검증 PASS |
| `12.0` / `1e2` → Integer | 거부 PASS |
| 문자열→숫자, 숫자·Boolean→문자열 | 거부 PASS |
| 명시적 null / 누락 구분 | PASS |
| POJO snake_case / Map 키 유지 | PASS |
| 미등록 POJO 필드 거부 | PASS |
| ApiErrorResponse `code`, `message` | PASS |
| Spring MVC 실제 HTTP 경로 | 4-2-9 BLOCKED; 요청 매핑·테스트 DataSource 준비 후 재검증 |
| Java 시간 모듈 실제 직렬화 | NOT TESTED; Boot 자동 구성을 교체하지 않음 |
| Oracle 접속·test·build | 수행하지 않음 |

프로젝트 파일을 추가하지 않고 JShell에서 컴파일된 `JacksonConfig`와 실제 Jackson 3.1.7로 Mapper를 직접 구성해 검증했다.

### 14.3 어노테이션 및 오류 기록

- `@Configuration` (`org.springframework.context.annotation.Configuration`) 1회: 기존 클래스를 설정 구성으로 등록. `proxyBeanMethods=false`로 불필요한 프록시를 만들지 않는다.
- `@Bean` (`org.springframework.context.annotation.Bean`) 1회: Spring Boot가 실제 MVC Mapper를 만들 때 적용할 `JsonMapperBuilderCustomizer` 등록.
- 첫 JShell 검증 명령은 존재하지 않는 `org.springframework:spring-jcl:7.0.10` 캐시 경로를 가정해 실패했다. Spring 7 캐시 모듈 목록을 확인하고 해당 JAR 가정을 제거한 뒤 동일 검증을 재실행하여 PASS했다. 프로젝트 파일 변경이나 빌드 영향은 없었다.

다음 작업은 4-2-5 `JsonInputValidator` 구현이다. 4-2-3과 4-2-4의 실제 HTTP 통합 검증은 4-2-9에 남아 있다.

## 15. 2026-12-16 — 4-2-5 JsonInputValidator 구현

### 15.1 구현

- 기존 빈 `JsonInputValidator`를 정적 유틸리티 클래스로 구현했다. 신규 클래스·의존성·어노테이션은 추가하지 않았다.
- 요청 객체, 허용 필드, 필수 필드, nullable 필드를 호출부 계약에 따라 검사하고 누락과 명시적 null을 구분한다.
- 정수는 원본 `isIntegralNumber()` 확인 후 `BigInteger` 상태에서 범위를 검사한다. 소수는 원본 `BigDecimal`을 유지하고 후행 0을 제외한 소수부·정수부 자릿수와 호출부가 전달한 범위를 검사한다.
- 외부 ID는 문자열 토큰과 ASCII 십진 숫자만 허용하며 1~`Long.MAX_VALUE`를 검사한다. 확정 금지 규칙이 없는 선행 0은 허용한다.
- 문자열은 코드 포인트 수로 길이를 검사하고 호출부가 빈 값·공백 허용 여부를 지정한다. 자동 trim과 대소문자 변환은 하지 않는다.
- Boolean은 실제 Boolean 토큰만 허용한다. 날짜는 `yyyy-MM-dd`, 시각은 오프셋 없는 ISO LocalDateTime과 입력 소수부 최대 6자리를 엄격히 검사한다.
- 누락·알 수 없는 필드·null 계약 위반은 `INVALID_REQUEST`, 원본 자료형 위반은 `INVALID_DATA_TYPE`, 값·범위·자릿수·형식 위반은 `INVALID_VALUE`와 HTTP 400으로 처리한다.
- 날짜 업무 범위와 시작·종료 순서, 참조 존재·소유권, PATCH 변경 후 업무 조건은 구현하지 않았다.

### 15.2 빌드 및 직접 검증

| 항목 | 결과 |
| --- | --- |
| 최종 `compileJava compileTestJava` | BUILD SUCCESSFUL, exit 0, 29초 |
| 최종 `assemble` | BUILD SUCCESSFUL, exit 0, 9초 |
| 미등록 필드, 누락, null 계약 | PASS; HTTP 400과 등록 reason 확인 |
| 정수 양 끝 및 `12.0`, `1e2`, 문자열, Boolean 교차 입력 | PASS |
| `12.3400` 보존 / `12.345` 거부 | PASS |
| `100.00` 정수부 자릿수 / 초과 자릿수 | PASS |
| 음수 허용 소수 범위 양 끝과 범위 초과 | PASS |
| ID `Long.MAX_VALUE`, 초과, 0, 부호, 공백, JSON 숫자 | PASS |
| ID 선행 0 | 허용 PASS |
| 혼합 BMP·보충 문자 코드 포인트 길이 | PASS |
| 윤년과 존재하지 않는 날짜 | PASS |
| 시각 소수부 1·6자리, 7자리, 오프셋, 불가능한 시각 | PASS |
| Spring MVC 실제 HTTP 경로 | 4-2-9 BLOCKED; 요청 매핑·테스트 DataSource 준비 후 재검증 |
| Oracle 접속·test·build·애플리케이션 | 수행하지 않음 |

JShell은 기존 `JacksonConfig`로 실제 Jackson 3.1.7 Mapper를 구성하고 컴파일된 `JsonInputValidator`를 호출했다. 의도된 거부 사례는 모두 HTTP 400 및 `INVALID_REQUEST`, `INVALID_DATA_TYPE`, `INVALID_VALUE` 중 예상 reason과 일치했다.

### 15.3 오류와 후속 작업

- 첫 컴파일은 Jackson 3.1.7의 `JsonNode.propertyNames()` 반환형을 `Iterator`로 가정해 실패했다. 실제 반환형 `Collection<String>`에 맞춰 향상된 for 문으로 수정했고 재컴파일에 성공했다.
- 이후 Jackson 3에서 deprecated된 `isTextual()`을 `isString()`으로 교체했다. 최종 컴파일에는 deprecated 경고가 없다.
- 새 어노테이션은 사용하지 않았다.

다음 작업은 4-2-6 `WebMvcConfig` 구현이다. 4-2-3~4-2-5의 실제 Spring MVC HTTP 통합 검증은 4-2-9에 남아 있다.

## 16. 2026-12-16 — 4-2-6 WebMvcConfig 검토

### 16.1 확인된 구성

- `vite.config.js`는 개발 서버 `localhost:5174`의 `/api` 요청을 `http://localhost:8088`로 프록시한다. 개발 흐름을 위해 Spring MVC CORS 설정이나 인증·CSRF 인터셉터를 추가하지 않았다.
- 현재 `App.jsx`는 단일 화면만 렌더링하며 React Router와 UI 경로가 아직 구현되지 않았다. 개발계획서 14장의 `/signup`, `/products`, `/hearing-aids/:id/settings`, `/ml/*`, `/admin/*` 등은 계획 경로이고 현재 라우트가 아니다.
- 로컬 `dist`에는 Vite 빌드 결과가 있지만 Gradle에는 이를 생성 리소스의 `static`으로 복사하는 작업이 없다. 현재 WAR에는 빈 `WEB-INF/classes/static/`만 있고 `index.html`과 assets는 포함되지 않았다.
- `application.properties`에는 context path 설정이 없고 React Router basename/API base도 아직 없다. 외부 WAR Context Path 계약은 배포 연결 단계에서 함께 확정해야 한다.
- 현재 Controller 16개에는 요청 매핑이 없으며 루트 화면과 충돌하는 매핑도 없다.

### 16.2 적용 판단과 검증

- 실제 React 라우트와 WAR의 `index.html`이 모두 준비되지 않았으므로 `addViewControllers` 포워딩을 지금 등록하지 않았다. 존재하지 않는 리소스로 계획 경로를 포워딩하는 설정은 추가하지 않는다.
- `WebMvcConfig.java`는 기존 빈 상태를 유지했다. `@EnableWebMvc`, CORS, 인터셉터, 메시지 컨버터, 별도 `JsonMapper`, `/**` 포워딩을 추가하지 않았다.
- `/api`, `/api/**`, `/error`, 정적 리소스와 미등록 경로는 SPA 포워딩 대상에 포함하지 않았다.
- Java 변경이 없어 `compileJava compileTestJava`와 `assemble`을 재실행하지 않았다. 4-2-5 성공 기록을 이번 단계의 실행 결과로 재사용하지 않는다.
- 정적 구성 검토는 PASS이다. 실제 HTTP UI 새로고침, API 오류 응답, 정적 파일 제공, 미등록 경로와 외부 WAR Context Path는 NOT TESTED이다.
- 신규 어노테이션과 의존성은 없다.

React Router의 실제 허용 UI 경로와 Gradle 정적 리소스 패키징이 구현된 뒤 `WebMvcConfig` 포워딩 목록을 확정한다. 다음 작업은 4-2-7 DTO·PATCH 구현이며, 실제 HTTP 통합 검증은 4-2-9에 남아 있다.

## 17. 2026-12-16 — 4-2-7 Product DTO 및 PATCH 공통 처리

### 17.1 추가 파일과 계약

- 사용자 승인에 따라 기존 `kim.boot.hearinghealthcare.dto` 패키지에 `ProductCreateRequest`, `ProductPatchRequest`, `ProductResponse` 3개를 추가했다. 기존 DTO Java 파일은 0개였으며 새 하위 패키지는 만들지 않았다.
- Create는 `manufacturer`, `product_name`, `model_name`, `hearing_aid_type`을 필수 non-null 문자열로 검사한다. `description`은 생략·null·문자열을 허용하고 `status` 생략은 null로 보존하여 후속 Service가 `ACTIVE` 기본값을 적용할 수 있게 한다.
- 제조사·상품명·모델명은 코드 포인트 100자, 보청기 유형 30자, 상태 20자를 검사한다. 보청기 유형 7개와 상태 2개만 허용한다. CLOB `description`에는 근거 없는 길이 제한을 두지 않았다.
- Create/Patch 모두 허용 필드만 받고 `product_id`, `created_at`, `updated_at`과 미등록 필드를 거부한다.
- Patch는 각 필드 값과 독립적인 `hasXxx()`를 제공한다. `description` 생략은 `hasDescription()==false`, 명시 null은 `true/null`, 값 지정은 `true/value`로 구분한다. non-null 필드의 명시 null은 거부하며 status 생략 시 기본값을 채우지 않는다.
- Response는 외부 ID를 `String`, 생성·수정 시각을 Entity 및 DB 명세와 같은 `LocalDateTime`으로 선언하고 Entity를 직접 노출하지 않는다.
- 실제 Entity 반영, 기본값 적용, 최종 업무 조건, 중복·참조·권한 검증과 Entity→Response 매핑은 4-3 Product Service/Controller에서 연결한다.

### 17.2 실제 검증

| 항목 | 결과 |
| --- | --- |
| `compileJava compileTestJava` | BUILD SUCCESSFUL, exit 0, 1분 13초 |
| `assemble` | BUILD SUCCESSFUL, exit 0, 9초 |
| Create 필수값·description null·status 생략 | PASS |
| 필수 누락·null, 잘못된 타입 | HTTP 400 및 등록 reason PASS |
| 미등록·서버 전용 필드 | `INVALID_REQUEST` PASS |
| 보청기 유형·status 허용값 | 정상/거부 PASS |
| Patch description 생략·null·값 | 세 상태 구분 PASS |
| Patch non-null null·타입 오류·status 생략 | PASS |
| Response 정확한 9개 snake_case 필드 | PASS |
| Response 문자열 ID와 nullable description | PASS |
| `LocalDateTime` 직렬화 | `2026-12-09T10:00:00`, `2026-12-09T10:00:00.123456` PASS |
| 실제 HTTP·Oracle 저장·수정 후 업무 재검증 | HTTP는 4-2-9 BLOCKED; 저장·업무 재검증은 4-3 대상 |

JShell은 실제 Jackson Databind 3.1.7, Spring Boot Jackson 4.1.2, 기존 `JacksonConfig`와 컴파일된 DTO를 사용했다. Jackson 3.1.7은 Java Time 처리를 databind 내부 `ext/javatime`으로 제공하며 별도 jsr310 JAR은 runtime/WAR에 없다.

### 17.3 오류와 후속 작업

- 첫 Java Time 모듈 확인 명령은 별도 `tools.jackson.datatype:jackson-datatype-jsr310` 캐시 경로가 있다고 가정해 실패했다. 실제 WAR과 databind JAR을 확인해 Jackson 3.1.7의 Java Time 구현이 databind에 포함된 것을 확인했고, 별도 모듈 없이 재검증하여 직렬화 PASS를 확인했다.
- 프로젝트 파일이나 의존성을 오류 해결 목적으로 변경하지 않았다. 신규 어노테이션은 없다.

다음 작업은 4-2-8 `PasswordEncoder`이며, 4-2-3~4-2-7의 실제 Spring MVC HTTP 통합 검증은 4-2-9에 남아 있다.

## 18. 2026-12-16 — 4-2-8 PasswordEncoder Bean 구현

### 18.1 구현과 실제 버전

- runtimeClasspath에서 실제 선택된 Spring Security Crypto는 `org.springframework.security:spring-security-crypto:7.1.2`이다.
- 기존 빈 `SecurityConfig`에 `@Configuration(proxyBeanMethods = false)`와 `PasswordEncoder` Bean 하나를 추가했다.
- Bean은 확정 방식인 `PasswordEncoderFactories.createDelegatingPasswordEncoder()`만 사용한다. 별도 Encoder, 마이그레이션 로직, 평문 저장 로직은 추가하지 않았다.
- `SecurityFilterChain`, 인증 공급자, 로그인·로그아웃, 세션, CSRF와 권한 규칙은 구현하거나 변경하지 않았다.
- 최소 15자, UTF-8 최대 72바이트와 확인값 일치는 회원가입·비밀번호 변경 호출부에서 해시 전에 적용할 후속 정책으로 남겼다.

### 18.2 빌드 및 Bean·해시 검증

| 항목 | 결과 |
| --- | --- |
| `compileJava compileTestJava` | BUILD SUCCESSFUL, exit 0, 8초 |
| `assemble` | BUILD SUCCESSFUL, exit 0, 9초 |
| `SecurityConfig` 단독 Spring 컨텍스트 등록 | PASS |
| `PasswordEncoder` Bean 수 | 1개 PASS |
| 원문과 해시 불일치 | PASS |
| `{bcrypt}` 형식 | PASS |
| bcrypt cost 10 | PASS |
| 같은 원문의 두 해시 불일치 | PASS |
| 올바른 값 `matches` | true PASS |
| 다른 값 `matches` | false PASS |
| 회원가입·비밀번호 변경 저장 | NOT TESTED |
| 실제 로그인·세션·CSRF | NOT TESTED |

검증용 원문과 생성된 해시 전체는 출력하거나 문서에 기록하지 않았다.

### 18.3 어노테이션과 오류 기록

- `@Configuration` (`org.springframework.context.annotation.Configuration`) 1회: 기존 `SecurityConfig`를 Spring 구성 클래스로 등록. `proxyBeanMethods=false`로 불필요한 프록시를 만들지 않는다.
- `@Bean` (`org.springframework.context.annotation.Bean`) 1회: 후속 회원 Service와 인증 구성이 주입받을 단일 `PasswordEncoder` 등록.
- 첫 JShell 명령은 PowerShell 클래스패스 조합식의 연산 우선순위로 JAR 경로가 공백으로 합쳐져 실패했다. 세미콜론 join 결과를 별도 변수로 만든 뒤 재실행했다.
- 두 번째 명령은 실제 WAR의 `commons-logging:1.3.6`을 검증 클래스패스에서 누락해 `LogFactory`를 찾지 못했다. WAR 목록을 확인하고 해당 runtime JAR을 추가한 뒤 동일 검증 전체가 PASS했다.
- 두 오류 모두 검증용 클래스패스 문제이며 프로젝트 파일·의존성·빌드 결과에는 영향이 없다.

4-2-9 공통 기능 HTTP 통합 검증은 요청 매핑과 테스트 DataSource 부재로 BLOCKED였다. GitHub 반영 범위와 시점은 아직 확정하지 않는다.

## 19. 2026-12-16 — 4-2-9 공통 기능 HTTP 통합 검증

### 19.1 실행 전제와 빌드

- 현재 Controller 16개는 모두 빈 클래스이며 `@Controller`, `@RestController`와 요청 매핑이 0개이다. 실제 HTTP 정상·오류 입력을 받을 업무 경로가 없다.
- `SecurityConfig`에는 `PasswordEncoder` Bean만 있고 명시적인 `SecurityFilterChain`은 아직 없다.
- 일반 실행 설정은 개발용 `HEARINGHEALTHCARE` 사용자를 가리킨다. 테스트의 `@DynamicPropertySource`는 일반 bootRun/WAR에 적용되지 않는다.
- `HEARING_TEST_DB_PASSWORD`와 `HEARING_DB_PASSWORD`는 모두 미설정이었다. HTTP 프로세스를 승인된 테스트 스키마로 안전하게 고정할 수 없어 서버를 시작하지 않았다.
- 포트 8088을 사용 중인 기존 프로세스는 없었고, 이번 작업에서 시작하거나 종료한 서버 프로세스도 없다.
- `compileJava compileTestJava`는 exit 0, BUILD SUCCESSFUL in 1m 10s, `assemble`은 exit 0, BUILD SUCCESSFUL in 7s였다. 모두 현재 소스 기준 실행 결과이다.
- 실행 가능한 Boot WAR에는 4-2-3~4-2-8 클래스가 포함됐다. `index.html` 0개, asset 파일 0개이며 SPA 정적 리소스는 패키징되지 않았다.

### 19.2 HTTP 및 독립 검증 판정

| 항목 | 결과 | 근거 및 재검증 시점 |
| --- | --- | --- |
| 기존 HTTP 정상 경로 | BLOCKED | 요청 매핑 0개; 4-3 Product Controller 구현 후 |
| 미등록 경로의 MVC 404 | BLOCKED | 안전한 서버 기동 불가, Security 선처리 여부도 미확인; 테스트 DataSource가 고정된 HTTP 기동 시 |
| 잘못된 JSON·자료형·누락 400 | BLOCKED | JSON 수신 매핑 없음; 4-3 및 HTTP 테스트 경로 구현 후 |
| 공통 `code`, `message` 응답 | BLOCKED | 실제 예외 발생 엔드포인트 없음; 4-3 이후 |
| 405 및 `Allow` 헤더 | BLOCKED | 대상 요청 매핑 없음 |
| 415 및 미디어 타입 헤더 | BLOCKED | `consumes`가 적용된 요청 매핑 없음 |
| 예외·SQL·인증정보 미노출 HTTP | BLOCKED | 실제 오류 응답 미수신 |
| reason 누락·미등록·상태 불일치 | N/A | 현재 경로에서 자연 발생시킬 수 없음; 임시 엔드포인트 추가 금지 |
| 반환값 검증 실패 | N/A | 반환값 검증이 적용된 실제 매핑 없음 |
| JSON Mapper·JsonInputValidator | 직접 검증 PASS 유지 / HTTP BLOCKED | 4-2-4~4-2-5 직접 결과와 HTTP 결과를 구분 |
| Product DTO·PATCH | 직접 검증 PASS 유지 / HTTP·저장 BLOCKED | 4-2-7 직접 결과; 4-3 연결 후 |
| PasswordEncoder | 컨텍스트 직접 검증 PASS 유지 / 회원 저장·로그인 BLOCKED | 4-2-8 결과; 회원 업무 및 로그인 단계 후 |
| WAR 정적 리소스 제공 | N/A | WAR에 `index.html`과 asset이 없음 |
| SPA UI 새로고침 | N/A | React Router와 패키징된 UI 경로가 없음 |
| 외부 Tomcat Context Path | NOT TESTED | 배포 단계 대상 |

실제 HTTP 요청·응답은 0건이다. 따라서 상태, Content-Type, 본문, `Allow` 및 미디어 타입 헤더를 실제 확인한 것으로 기록하지 않는다. 공통 기능 전체가 HTTP 검증을 통과한 상태가 아니다.

### 19.3 DB·프로세스·후속 판단

- Oracle 연결, DDL, DML, 스키마 재생성, IDENTITY 초기화와 테스트 실행을 수행하지 않았다. DB 변경은 0건이다.
- 쓰기 작업이 포함된 기존 Repository 통합 테스트는 이번 범위에서 실행하지 않았다. `initialSchemaTest`, 일반 `test`, 전체 `build`도 실행하지 않았다.
- 시작·종료한 서버 프로세스와 설정한 임시 환경변수는 없다.
- 실제 개발 오류는 발생하지 않았다. 확인된 BLOCKED/N/A는 현재 구현 단계와 안전 전제 부족에 따른 판정이다.
- 4-2 공통 코드의 컴파일·직접 검증은 완료됐지만 핵심 HTTP 항목이 남았으므로 GitHub 반영 범위와 시점은 아직 확정하지 않는다.

다음 기능을 선행하지 않는다. HTTP 재검증은 4-3 Product CRUD로 실제 요청 매핑이 생기고 승인된 테스트 DataSource로 서버를 안전하게 기동할 수 있을 때 수행한다.

## 20. 2026-12-16 — 4-2-10 공통 처리 기록 정리

### 20.1 4-2 공통 처리 통합 결과

| 단계 | 최종 결과 |
| --- | --- |
| 4-2-3 | 공통 오류 응답과 예외 처리 v2 보완 완료. 보완 후 `compileJava compileTestJava`, `assemble` 각각 PASS, 9초. |
| 4-2-4 | Jackson 3.1.7 설정 구현. 빌드와 Mapper 직접 검증 PASS. |
| 4-2-5 | `JsonInputValidator` 구현. 빌드와 숫자·ID·문자열·Boolean·날짜·시각 직접 검증 PASS. |
| 4-2-6 | Vite `/api` 프록시, React 라우트와 WAR 정적 리소스를 검토. 현재는 실제 라우트와 WAR `index.html`이 없어 `WebMvcConfig` 설정 추가가 불필요하다고 판단. 문서만 변경했으며 빌드는 재실행하지 않음. |
| 4-2-7 | 기존 `dto` 패키지에 승인된 Product DTO 3개 추가. 빌드, PATCH 생략·null·값 구분, 응답 9개 필드와 Java 시간 직렬화 직접 검증 PASS. |
| 4-2-8 | Spring Security Crypto 7.1.2의 `PasswordEncoder` Bean 1개, BCrypt cost 10, salt와 `matches` 직접 검증 PASS. 회원가입·비밀번호 변경·로그인은 후속 연동 대상. |
| 4-2-9 | `compileJava compileTestJava` exit 0, 1분 10초 PASS. `assemble` exit 0, 7초 PASS. 실행 가능한 WAR 확인. HTTP 요청·응답 0건이며 주요 HTTP 항목 BLOCKED. 서버 기동·Oracle 접속·DB 변경 없음. |

4-2 구현과 독립 검증은 완료했지만 실제 HTTP 통합 검증은 완료되지 않았다. 차단 원인은 업무 Controller 요청 매핑 0개와 `HEARING_TEST_DB_PASSWORD` 미설정으로 승인된 테스트 전용 DataSource를 확정할 수 없었던 점이다. 일반 WAR 기동에는 테스트의 `@DynamicPropertySource`가 적용되지 않는다. 따라서 실제 요청 상태, Content-Type, 오류 본문, `Allow`와 미디어 타입 헤더를 확인한 것으로 기록하지 않는다.

### 20.2 재검증 시점

- 4-3 Product 요청 매핑과 승인된 테스트용 DataSource가 준비되면 정상 응답, 대표 오류 JSON, 405·415 헤더와 원본 예외·SQL·인증정보 미노출을 실제 HTTP로 확인한다.
- reason 누락·미등록·상태 불일치와 반환값 검증 실패는 현재 호출 경로가 없어 실제 동작을 검증하지 못했다. 자연 발생 가능한 실제 경로가 구현된 뒤 확인한다.
- 회원 저장, 비밀번호 최소 15자·UTF-8 최대 72바이트·확인값 일치와 해시 저장은 회원 CRUD 단계에서 확인한다.
- 로그인·세션·CSRF와 세션 무효화는 5단계에서 확인한다.
- 정적 파일 제공과 SPA 새로고침은 React Router와 WAR 패키징 구현 후 확인한다.
- 외부 Tomcat Context Path는 배포 단계에서 확인한다.

### 20.3 4-2 신규 어노테이션 사용 내역

| 어노테이션 | 위치·횟수 | 이유 |
| --- | --- | --- |
| `@RestControllerAdvice` | `GlobalExceptionHandler` 1회 | 전역 REST 예외 처리 클래스 등록 |
| `@ExceptionHandler` | `GlobalExceptionHandler` 6회 | 예외 유형별 공통 응답 및 프레임워크 상태·헤더 처리 |
| `@Configuration(proxyBeanMethods = false)` | `JacksonConfig` 1회 | Spring Boot Jackson 자동 구성 커스터마이저 등록, 불필요한 프록시 방지 |
| `@Bean` | `JacksonConfig` 1회 | `JsonMapperBuilderCustomizer` 등록 |
| `@Configuration(proxyBeanMethods = false)` | `SecurityConfig` 1회 | 비밀번호 Encoder 구성 클래스 등록, 불필요한 프록시 방지 |
| `@Bean` | `SecurityConfig` 1회 | 단일 `PasswordEncoder` 등록 |

어노테이션 PDF 작성은 개발 완료 후 별도 학습 자료 단계로 남긴다. 기존 상세 오류 기록과 확인된 해결 결과는 유지하며, 외부 오류 관리창 반영 여부는 별도 증거 없이는 완료로 표기하지 않는다.

다음 구현 대상은 4-3 Product CRUD이며 사용자 승인 후 시작한다. GitHub 반영 범위와 시점은 이번 기록 정리에서 확정하지 않는다.

## 21. 2026-12-16 — 4-3 Product CRUD 구현 및 검증

### 21.1 구현 결과

- `ProductController`에 `GET /api/products`, `GET /api/products/{productId}`, `POST /api/products`, `PATCH /api/products/{productId}`, `DELETE /api/products/{productId}` 매핑을 추가했다. 응답은 `ProductResponse`만 사용하며 등록은 201, 삭제는 204를 반환한다.
- 경로 ID는 `JsonInputValidator.externalId`로 검증한다. 등록·수정 본문은 원본 `JsonNode`를 기존 Product DTO의 `fromJson`으로 변환하여 미등록 필드, 자료형, 필수값과 PATCH 생략/null 계약을 유지한다.
- 공개 목록·상세는 `ACTIVE` 상품만 반환하며 비활성 또는 없는 상세는 `404 RESOURCE_NOT_FOUND`로 처리한다.
- `ProductService`의 조회 2개에는 `@Transactional(readOnly = true)`, 등록·수정·삭제에는 `@Transactional`을 적용했다. 수정·삭제는 `findLockedByProductId`를 사용한다.
- 쓰기는 서버가 검증해 요청 속성 `verifiedMemberId`로 전달한 `Long`만 받는다. Service에서 회원 존재와 `ADMIN` 역할을 재확인하며, 값이 없거나 회원이 없으면 `401 UNAUTHENTICATED`, 관리자가 아니면 `403 FORBIDDEN`이다. JSON, query 또는 임의 헤더의 값을 인증에 사용하지 않는다.
- 등록 시 상태 생략은 `ACTIVE`, 생성·수정 시각은 `Asia/Seoul` 기준 microsecond 정밀도로 설정한다. 제조사와 모델명은 저장 전에 trim한다.
- PATCH는 생략 필드를 유지하고 `description`의 명시적 null은 제거한다. PK와 생성 시각은 변경하지 않고 수정 시각만 갱신한다.
- 삭제 전 `HearingAidRepository.existsByProductId`로 참조를 확인하며 참조 중이면 `409 RESOURCE_IN_USE`를 반환한다. 모든 무결성 예외를 일괄 변환하는 처리는 추가하지 않았다.

사용자 승인에 따라 상품 정확 중복은 기존 `400 INVALID_VALUE`로 처리한다. trim한 제조사·모델명으로 `findByManufacturerAndModelName` 후보를 조회하고 제조사·모델명·상품명·보청기 유형이 모두 같은 경우에만 거부한다. description과 status는 비교하지 않으며 PATCH는 자기 상품 ID를 제외한다. 복합 UNIQUE가 없으므로 이 후보 검사를 DB 수준의 동시 중복 방지로 보지 않는다.

### 21.2 실제 검증 결과

| 항목 | 결과 | 실제 근거 |
| --- | --- | --- |
| `compileJava compileTestJava` | PASS | exit 0, BUILD SUCCESSFUL in 1m 11s |
| `assemble` | PASS | exit 0, BUILD SUCCESSFUL in 9s |
| 실행 가능한 WAR | PASS | 현재 Controller·Service가 포함된 Boot WAR 생성 |
| 공개 목록·상세, 비활성·없는 상품 | COMPILE/STATIC PASS, HTTP·Oracle BLOCKED | 매핑과 Service 분기 확인; 안전한 DataSource 미확정 |
| 외부 ID 경계 | 직접 검증 PASS 유지, HTTP BLOCKED | 4-2-5 검증기 결과 재사용; 서버 미기동 |
| 등록 기본값·PATCH 생략/null/값 | COMPILE/STATIC PASS, 저장 BLOCKED | DTO 계약과 Service 적용 분기 확인; Oracle 미접속 |
| 미인증·일반 회원·관리자 권한 | COMPILE/STATIC PASS, 실제 연동 BLOCKED | Service 권한 분기 구현; 검증된 회원 ID 공급 구성은 5단계 대상 |
| 중복 후보·정확 중복 | 직접 검증 PASS | 등록 중복 400/`INVALID_VALUE`, trim 조회, 이름·유형 차이 허용, PATCH 자기 ID 제외·다른 상품 충돌 거부 확인 |
| 참조 중 삭제 409·참조 없는 삭제 204 | COMPILE/STATIC PASS, Oracle·HTTP BLOCKED | Repository 검사와 Controller 상태 확인; DB 미접속 |
| 400 공통 오류, 405 `Allow`, 415 미디어 타입 헤더, 원문 미노출 | MockMvc PASS / 실서버 BLOCKED | 실제 매핑·예외 처리·Jackson으로 standalone 검증 PASS; 테스트 DataSource 미확정으로 서버 미기동 |

`HEARING_TEST_DB_PASSWORD`가 미설정이어서 Oracle 연결, DDL/DML, 서버 기동, 일반 `test`, 전체 `build`, `initialSchemaTest`는 수행하지 않았다. DB 변경·복구는 0건이며 시작하거나 종료한 서버 프로세스도 없다. 실제 HTTP 요청·응답은 0건이다.

### 21.3 신규 어노테이션과 남은 작업

- `ProductController`: `@RestController`, 클래스 `@RequestMapping`, `@GetMapping` 2회, `@PostMapping`, `@PatchMapping`, `@DeleteMapping`으로 확정 Product 경로와 상태를 등록했다. `@RequestBody`는 원본 JSON 입력, `@PathVariable`은 외부 문자열 ID, `@RequestAttribute`는 서버 검증 회원 ID 수신에 사용한다.
- `ProductService`: `@Service`로 업무 계층을 등록하고 `@Transactional`로 조회 read-only와 쓰기 트랜잭션·비관적 잠금 범위를 보장한다.
- 실제 관리자 HTTP 쓰기는 5단계에서 신뢰 가능한 회원 ID 공급 경로를 연결한 뒤 검증한다. 공개 GET을 기본 Security가 가로막는지 여부도 안전한 테스트 서버 기동 시 확인한다.
- 테스트 전용 DataSource가 준비되면 공개 조회, 저장·수정·삭제, 대표 400, 405·415 헤더, 오류 원문 미노출을 실제 HTTP와 Oracle에서 재검증한다.
- 실제 Oracle 트랜잭션에서 후보 조회와 저장 사이의 동시 중복은 복합 UNIQUE가 없어 완전히 방지되지 않는다. 이 한계와 실제 저장 결과는 승인된 테스트 DataSource가 준비되면 재검증한다.

4-3의 CRUD와 승인된 정확 중복 검사는 구현·컴파일·직접 검증을 완료했다. 실제 인증·HTTP·Oracle 통합 검증은 안전 전제 미비로 남아 있어 GitHub Commit 준비 완료로 판정하지 않는다. 4-4 회원 CRUD는 시작하지 않는다.

### 21.4 정확 중복 검사 보완 검증

- 등록은 관리자 확인과 DTO 입력 검증 이후 제조사·모델명을 trim하고, 저장 전에 후보를 조회한다.
- PATCH는 잠근 엔티티와 요청의 생략 필드로 최종 값을 지역 변수에 구성한다. 후보 검사에 통과한 뒤에만 엔티티 필드를 변경하므로 중복 거부 시 기존 엔티티가 바뀌지 않는다.
- 실제 클래스패스의 컴파일된 Service와 Repository 프록시를 사용한 JShell 직접 검증에서 다음 항목이 PASS했다: 정확 중복 등록 400/`INVALID_VALUE`, 저장 미호출, 바깥 공백 제거 후 후보 조회, 상품명만 다른 후보 허용, 유형만 다른 후보 허용, PATCH 자기 자신만 일치 시 허용, 다른 상품과 같아지는 PATCH 400/`INVALID_VALUE`, 저장 미호출, 기존 필드 미변경.
- 보완 후 `compileJava compileTestJava`는 exit 0, BUILD SUCCESSFUL in 1m 11s, `assemble`은 exit 0, BUILD SUCCESSFUL in 9s였다.
- 직접 검증 준비 중 첫 명령은 실행 도구 정책으로 시작 전에 차단됐고, 두 번째 JShell은 sources JAR 선택과 `Member`/`Proxy` import 충돌로 스니펫이 컴파일되지 않았다. 임시 파일 작업을 제거하고 실제 3.1.7 binary JAR 및 명시적 클래스명을 사용해 재실행한 결과 위 항목이 모두 PASS했다. 프로젝트 소스나 의존성 변경은 없었다.

### 21.5 Product CRUD 잔여 MVC·통합 검증

Oracle 없이 가능한 MVC 검증은 프로젝트 파일을 추가하지 않고 실제 컴파일 클래스와 Spring Test 7.0.10의 standalone MockMvc로 수행했다. 실제 `ProductController`, `GlobalExceptionHandler`, `JacksonConfig`의 Jackson 3 커스터마이저와 HTTP 메시지 컨버터를 사용했다. `ProductService`는 목록·상세의 고정 응답과 404만 대역했으며 Repository, DataSource 및 Spring Security 필터는 적용하지 않았다. 따라서 아래 결과는 MVC 매핑·JSON 변환·공통 예외 처리 검증이며 실제 Security 인증 결과가 아니다.

| 요청 | 기대 | 실제 | 판정 |
| --- | --- | --- | --- |
| `GET /api/products` | 200, JSON 배열 | 200, `application/json`, 9개 snake_case 필드, 문자열 `product_id` | PASS |
| `GET /api/products/7` | 200, 상세 JSON | 200, 문자열 ID를 포함한 상세 JSON | PASS |
| `GET /api/products/8` | 404 공통 오류 | 404, `RESOURCE_NOT_FOUND`, 고정 메시지 | PASS |
| `GET /api/products/0` | 400 공통 오류 | 400, `INVALID_VALUE` | PASS |
| 잘못된 JSON `POST /api/products` | 400 공통 오류 | 400, `INVALID_REQUEST` | PASS |
| `PUT /api/products` | 405 및 Allow | 405, `Allow: POST, GET`, 빈 본문 | PASS |
| `text/plain` `POST /api/products` | 415 및 미디어 타입 헤더 | 415, `Accept: application/json`, 빈 본문 | PASS |

400·404 응답 본문에서 `Exception`, `java.`, `SQL`, `stack` 문자열이 노출되지 않음을 확인했다. 405·415는 기존 공통 처리 계약대로 Spring 상태·헤더를 유지하고 본문을 비웠다.

`HEARING_TEST_DB_PASSWORD`는 미설정이었다. 따라서 테스트 전용 사용자·CURRENT_SCHEMA·FREEPDB1 확인, 실제 ProductService Bean과 Repository 연결, 등록 기본값·조회·PATCH·잠금·참조 삭제·flush·rollback·fixture 잔존 확인은 **BLOCKED**이다. 잠금 쿼리 실행과 두 트랜잭션 경합도 **NOT TESTED**이다. 개발 DB 대체, `initialSchemaTest`, 스키마 재생성, IDENTITY 초기화 및 데이터 삭제는 수행하지 않았다.

일반 WAR에는 테스트의 `@DynamicPropertySource`가 적용되지 않고 승인된 테스트 DataSource를 확정할 비밀번호도 없으므로 서버를 시작하지 않았다. 실서버 HTTP는 **BLOCKED**이며 요청·응답 0건, DB 변경·복구 0건, 시작·종료 서버 프로세스 0개이다. 관리자 쓰기는 신뢰 가능한 인증 경로가 아직 없어 별도로 **BLOCKED**이다.

이번 잔여 검증에서는 Java 코드를 변경하지 않아 컴파일과 assemble을 재실행하지 않았다. 직전 정확 중복 보완 당시의 `compileJava compileTestJava` 1분 11초 PASS와 `assemble` 9초 PASS는 이전 실행 결과로 유지하며 이번 실행 결과로 표시하지 않는다.

첫 MockMvc 시도는 WAR의 `WEB-INF/lib-provided`에 있는 Servlet API를 검증 클래스패스에서 누락해 `NoClassDefFoundError: jakarta/servlet/ServletException`으로 시작하지 못했다. WAR의 runtime 및 provided 라이브러리와 Spring Test를 함께 구성해 재실행한 결과 위 MVC 항목이 모두 PASS했다. 프로젝트 코드·의존성은 수정하지 않았다.

## 22. 2026-12-17 — ProductService Oracle 통합 테스트 구현

- `ProductServiceOracleIntegrationTests`를 추가하여 실제 Spring `ProductService` Bean과 Product/Member/HearingAid Repository를 사용하는 조회·등록·수정·삭제 시나리오를 구성했다.
- 테스트는 `HEARINGHEALTHCARE_TEST`·`FREEPDB1` 연결 확인, rollback 전용 트랜잭션, 종료 후 고유 fixture 잔존 확인을 포함한다.
- ACTIVE 조회, INACTIVE 제외, 미존재 조회, 기본 ACTIVE·시각·trim 저장, 정확 중복, 권한, PATCH 생략·명시적 null·자기 제외, 수정·삭제 잠금 경로, 미참조 삭제와 참조 중 `RESOURCE_IN_USE`를 검증 대상으로 포함했다.
- `gradlew.bat --no-daemon compileJava compileTestJava`: exit 0, BUILD SUCCESSFUL in 33s.
- 실제 Oracle 테스트는 `HEARING_TEST_DB_PASSWORD` 미설정과 기존 `SecurityConfig`의 BCrypt 기반 Encoder가 최신 금지 기준과 충돌하는 상태 때문에 BLOCKED이다. 승인 없이 설정 수정이나 테스트용 보안 우회는 하지 않았다.
- Oracle 접속·DML·rollback·fixture 잔존 검증은 NOT TESTED이며 4-4 Member CRUD에는 진입하지 않았다.

## 23. 2026-12-17 — ProductService Oracle 통합 테스트 최종 확인

- 사용자가 `HEARING_TEST_DB_PASSWORD`를 PowerShell `SecureString`으로 입력해 해당 프로세스에만 전달하고 종료 후 제거한 상태에서 `gradlew.bat --no-daemon test --tests "kim.boot.hearinghealthcare.ProductServiceOracleIntegrationTests"`를 실행했다.
- 실제 결과는 `BUILD SUCCESSFUL in 15s`, `4 actionable tasks: 1 executed, 3 up-to-date`이며 Spring 종료 시 EntityManagerFactory와 HikariPool이 정상 종료됐다. `initialSchemaTest`는 실행하지 않았다.
- 로컬 XML도 테스트 4개, 실패 0, 오류 0, 스킵 0, 클래스 시간 7.227초를 기록한다.
- 테스트 코드와 성공 결과를 함께 확인한 결과 `HEARINGHEALTHCARE_TEST`, `CURRENT_SCHEMA`, `FREEPDB1`, 실제 ProductService Bean과 Product/Member/HearingAid Repository, CRUD·권한·정확 중복·PATCH·Product 잠금 경로·참조 삭제 거부·flush·rollback·고유 fixture 잔존 없음이 PASS다.
- 기존 22장의 환경변수 미설정 BLOCKED/NOT TESTED는 당시 상태의 이력이며 이번 실행으로 Product Oracle 검증 범위에서는 해제됐다.
- Product 전용 독립 트랜잭션 경쟁 테스트는 추가하지 않았다. 기존 Repository 대표 잠금 경쟁 검증과 이번 Product 수정·삭제 잠금 경로 실행을 합쳐 현재 승인 범위에 충분하다.
- 기존 SecurityConfig의 BCrypt 기반 Encoder는 이번 테스트 실패 원인이 아니며 Product 테스트는 성공했다. 직접·간접 BCrypt 금지에 따른 설정 교체 문제는 로그인·인증 관련 별도 승인 작업으로 유지한다.
- 실제 인증 세션을 포함한 실서버 HTTP는 로그인 단계 선행으로 BLOCKED이며, 4-4 Member CRUD에는 진입하지 않았다.

### 23.1 2026-12-17 당시 비밀번호 해시 승인 상태

- 4-2-8에서 구현·검증한 `DelegatingPasswordEncoder` 및 BCrypt cost 10 기록은 당시 실제 작업 이력으로 보존한다.
- 이후 최신 사용자 승인에 따라 BCrypt는 직접 사용뿐 아니라 `DelegatingPasswordEncoder`의 기본 BCrypt를 포함한 간접 사용도 금지한다.
- 비밀번호 최소 길이 15자 정책은 유지하지만, 대체 비밀번호 해시 방식과 최대 비밀번호 입력 길이는 아직 확정하지 않았다. 따라서 기존 BCrypt 기준 UTF-8 최대 72바이트를 현재 확정 입력 제한으로 적용하지 않는다.
- 평문 비밀번호 저장은 금지하며, 이메일 인증 및 이메일 기반 비로그인 계정 복구는 현재 개발 범위에서 제외한다.
- 기존 `SecurityConfig.java`의 Encoder 교체는 Product CRUD 범위에 포함하지 않으며 로그인·인증 관련 별도 승인 작업에서 처리한다.

위 내용은 2026-12-17 당시 승인 및 개발 상태이다. 이후 2026-12-18 사용자 승인에 따라 Argon2id 방식과 최소 15·최대 128 Unicode 코드 포인트 정책을 확정하였으며, 실제 SecurityConfig 적용 및 Bean 검증 결과는 제25장을 따른다.

## 24. 2026-12-18 — Argon2id 의존성 및 실제 성능 검증

- Spring Boot 4.1.2 BOM 로컬 POM에는 Bouncy Castle 관리 항목이 확인되지 않아 승인 후보 `org.bouncycastle:bcprov-jdk18on:1.87`을 명시적으로 추가했다. `dependencyInsight`에서 runtimeClasspath의 실제 선택 버전 1.87과 중복 없음, Java 21 variant 선택을 확인했다.
- 운영 `SecurityConfig`는 변경하지 않았다. Spring Context와 Oracle을 기동하지 않는 `Argon2PasswordEncoderPerformanceTests`를 추가하여 후보 A(19,456 KiB/t2/p1), B(48,128 KiB/t1/p1), C(65,536 KiB/t3/p4)를 순차 검증했다.
- 각 후보의 준비 실행은 encode·정상 matches·오류 matches 각각 20회, 본 측정은 각각 100회였다. 동시성 1·2·4는 각 100개 요청으로 측정했으며 요청 하나는 encode와 정상·오류 matches를 모두 수행했다.
- Java 21, Spring Security Crypto 7.1.2, BC 1.87 조합에서 테스트 1개가 238.674초에 PASS했다. 세 후보 모두 Argon2id PHC, v=19, Salt 16바이트, Hash 32바이트, 설정값, 97자 문자열, Unicode·공백·대소문자 구분, 128 코드 포인트와 동시 실행을 통과했다.
- 순차 평균 encode는 A 26.160ms, B 40.102ms, C 160.976ms였다. 동시 4개 혼합 요청 처리량은 A 24.841/s, B 12.084/s, C 4.556/s였고 C의 p99는 1,035.866ms였다. 후보 A가 이번 PC와 실행 조건에서 가장 빠르고 초기 1초 검토 목표 안에 있었지만 최종 운영 설정은 4-4-2-5 사용자 승인 전까지 미확정이다.
- Oracle·Ollama는 기존 실행 상태를 유지했고 별도 시작·종료하지 않았다. Oracle 접속·DB 변경은 없었다. 기존 Oracle 테스트는 환경변수와 DB 접속을 요구하므로 재실행하지 않았으며, `build -x test`는 32초에 PASS했다.
- 다음 단계는 4-4-2-5 비밀번호 정책과 Argon2id 최종 설정 확정이다. `SecurityConfig` 교체와 Member CRUD에는 진입하지 않는다.

## 25. 2026-12-18 — SecurityConfig Argon2id 적용 및 Bean 검증

- 사용자 최종 승인과 개발용 `MEMBERS` 0건 사전 확인을 근거로 `SecurityConfig.passwordEncoder()`의 `PasswordEncoderFactories.createDelegatingPasswordEncoder()`를 제거하고 `new Argon2PasswordEncoder(16, 32, 1, 19456, 2)`를 적용했다. Bean 이름과 `PasswordEncoder` 반환 타입, 기존 `@Configuration`·`@Bean` 구조는 유지했다.
- 실제 운영 `SecurityConfig`만 로딩하는 `SecurityConfigArgon2IntegrationTests`를 추가했다. Spring Boot 전체 Context와 Oracle은 기동하지 않았으며 PasswordEncoder Bean 1개, 이름 `passwordEncoder`, 실제 구현체 Argon2PasswordEncoder를 확인했다.
- 전용 테스트 3개가 1.116초에 모두 PASS했다. 자동 Salt로 동일 원문의 서로 다른 PHC 문자열 생성, 두 해시의 정상 검증, 오류 비밀번호 거부, `$argon2id$v=19`, m=19456/t=2/p=1, Salt 16바이트, Hash 32바이트, 문자열 255자 이내, 한글·특수문자·이모지·공백·대소문자·128 코드 포인트를 실제 Bean으로 검증했다.
- `dependencyInsight`에서 Spring Security Crypto 7.1.2와 BC 1.87 선택을 재확인했다. 프로젝트 운영·테스트 소스에서 BCrypt Encoder, DelegatingPasswordEncoder 팩토리 및 `{bcrypt}` 실행 경로는 발견되지 않았다.
- `gradlew.bat --no-daemon build -x test`는 31초에 PASS했다. 기존 Oracle 테스트는 DB 접속을 요구하고 기존 Argon2 성능 테스트는 반복 대상이 아니어서 실행하지 않았다. Oracle 접속과 DB 변경은 없었다.
- 입력 최소·최대 길이, 전체 공백 거부와 확인값 일치는 Member DTO/Service 후속 단계에서 구현·검증한다. 로그인·세션·CSRF·실제 HTTP 인증과 Oracle 해시 저장은 아직 NOT TESTED다.

### 25.1 최종 승인 정책 및 후속 작업

- 비밀번호 입력 길이는 최소 15, 최대 128 Unicode 코드 포인트로 확정하였다.
- 전체 공백 비밀번호는 거부하며 앞뒤 공백, 대소문자 및 원본 Unicode 문자열을 보존한다. 자동 trim, 절삭, 대소문자 변환 및 Unicode 정규화를 적용하지 않는다.
- 비밀번호 입력 정책의 실제 업무 검증은 Member DTO 및 Service 구현 단계에서 수행한다.
- Argon2id 정책 확정, 의존성 추가, 성능 검증, SecurityConfig 적용 및 실제 Bean 검증을 완료하였다.
- 관련 개발 문서, 학습 기록, 코드 분석 및 기술 의사결정 기록을 정리하고 최종 검토한다.
- COMMIT-011은 관련 문서 및 변경 파일 검토 후 IntelliJ IDEA에서 사용자가 직접 Commit 및 Push를 완료하였다.
- COMMIT-011의 원격 반영 검증 이후 4-4-3 Member CRUD 상세 명세를 확정하였으며, 4-4-4 Member DTO 구현 및 테스트 결과는 제26장을 따른다.

## 26. 2026-12-21 — Member DTO 입력값 검증 구현 및 테스트

- 사용자가 작성한 Member DTO 5개의 final 클래스·final 필드·생성자·Getter 구조를 유지하고, 요청 DTO 4개에 `fromJson(JsonNode)`과 허용 필드 검증을 추가했다.
- `MemberCreateRequest`는 5개 필수 문자열, `MemberPatchRequest`는 필수 `member_name`, `MemberEmailPatchRequest`는 필수 `email`, `MemberPasswordPatchRequest`는 3개 필수 비밀번호 문자열의 객체·필드·null·자료형을 검증한다.
- DTO는 입력 문자열을 trim·소문자화·정규화·절삭하지 않는다. 비밀번호 길이·전체 공백·확인값 일치와 회원 업무 검증은 MemberService 후속 단계로 남겼다.
- `MemberDtoValidationTests` 8개는 failures=0, errors=0, skipped=0으로 PASS했다. 요청 구조 거부, 비밀번호 원문 보존, MemberResponse의 snake_case 7개 필드와 민감 필드 제외를 확인했다.
- `compileJava compileTestJava`와 `build -x test`가 PASS했다. Oracle 접속과 DB 변경은 없었고 Oracle 통합 테스트는 실행하지 않았다.
- 실제 Member Service·Controller·Oracle 저장·인증·세션은 아직 구현 또는 검증하지 않았다. 4-4-5는 별도 사용자 검토 후 진행한다.

## 27. 2026-12-22 — MemberService 상세 업무 로직 구현 및 mock 검증

- 회원가입, 본인 조회, 이름·이메일·비밀번호 변경 로직을 `MemberService`에 구현했다. login/email 정규화, 승인 문자 검사, 중복 사전 검사, USER 역할, Asia/Seoul 마이크로초 시간, lock 조회 및 no-op 저장 방지를 적용했다.
- 비밀번호는 15~128 Unicode 코드 포인트, 정상 surrogate 쌍, 승인된 Unicode White_Space 25개 전체 공백 거부, 원문 보존, 확인값 일치 및 Argon2id encode/matches를 검증한다.
- 최초 `MemberServiceTests` 14개와 기존 `MemberDtoValidationTests` 8개, 총 22개가 failures=0, errors=0, skipped=0으로 PASS했다. 이후 변경 객체·updatedAt·no-op·비밀번호 변경 실패·ID/ADMIN·이모지 코드 포인트 경계 검증을 보완했다.
- 최종 보완 실행은 Service 15개와 DTO 8개, 총 23개가 failures=0, errors=0, skipped=0으로 11초에 PASS했다. 최종 XML은 Service 2.826초, DTO 0.311초이며 `build -x test`는 28초에 PASS했다.
- 테스트는 mock Repository 기반이며 Oracle 접속·DML·rollback·실제 UNIQUE 경쟁·HTTP·세션 검증은 수행하지 않았다. 사전 중복 검사 후 동시 UNIQUE 충돌의 정확한 409 변환은 미완료 한계로 유지한다.
- 컴파일 과정에서 Java Unicode escape 전처리로 제어문자 literal이 깨지는 ERR-047이 발생했고 숫자 코드값 비교로 해결했다. 민감정보 검사 명령에서는 PowerShell 보간 문자열 콜론 해석 오류 ERR-048이 발생해 `${f}`로 변수 경계를 명시하여 해결했다. 두 오류는 사용자가 `TROUBLESHOOTING.md`에 반영 완료했다.

## 28. 2026-12-22 — MemberController 상세 구현 및 격리 MockMvc 검증

- `POST /api/members`, `GET /api/members/me`, `PATCH /api/members/me`, `PATCH /api/members/me/email`을 구현했다. 회원가입은 201을 반환하고 나머지 성공 응답은 200을 반환한다.
- 본인 API는 요청 속성 `verifiedMemberId`를 Service에 전달하며 JSON의 회원 ID나 역할을 인증정보로 사용하지 않는다. 세션 무효화 선행 조건이 남은 비밀번호 변경 HTTP 매핑은 의도적으로 추가하지 않았다.
- standalone MockMvc와 mock `MemberService`를 사용한 `MemberControllerTests` 10개가 PASS했다. DTO 8개와 Service 15개를 함께 실행한 최종 결과는 총 33개, failures=0, errors=0, skipped=0이며 `build -x test`도 PASS했다.
- 검증 범위는 Controller 요청 매핑, 상태 코드, DTO 변환, Service 위임, 공통 오류 응답, snake_case 7개 응답 필드 및 민감 필드 제외이다. 실제 SecurityFilterChain·HttpSession·CSRF·Oracle·트랜잭션은 실행하지 않았다.
- PATCH는 현재 ProductController와 동일하게 DTO 변환 후 Service를 호출한다. 따라서 잘못된 본문과 인증 속성 누락이 동시에 있으면 400, 유효한 본문에서 인증 속성이 없으면 mock Service 기준 401임을 확인했다.
- 컴파일 테스트 설정에서 Jackson 2용 converter를 사용해 ERR-049가 발생했고 Spring 7의 `JacksonJsonHttpMessageConverter`로 교체해 해결했다. 응답 fixture의 null timestamp 때문에 assertion이 실패한 ERR-050은 고정 시각 fixture로 보완해 최종 재검증했다. 두 오류는 사용자가 `TROUBLESHOOTING.md`에 직접 반영하였다.
- COMMIT-013은 SHA `14d40b6cc47707e8c292635170310b1ee9370dda`, 메시지 `feat: MemberService 상세 업무 로직 구현`으로 2026-12-22 01:34:28 KST Commit, 01:38 KST Push되었다. 1개 신규·12개 수정·0개 삭제, 13개 파일, +1268/-7이며 당시 로컬·원격 HEAD 일치와 clean 상태를 확인했다.
- COMMIT-014는 `feat: MemberController 구현 및 HTTP 요청·응답 검증`으로 2026-12-22 11:03:09 KST Commit, 11:04 KST Push되었다. 신규 1개·수정 10개·삭제 0개, +619/-7이며 누적 Commit은 14개다.

## 29. 2026-12-22 — MemberService 실제 Oracle 통합 검증

- 기존 Product Oracle 테스트의 고정 `HEARINGHEALTHCARE_TEST`·FREEPDB1·환경변수 비밀번호·`ddl-auto=validate`·SQL init 차단 방식을 재사용한 `MemberServiceOracleIntegrationTests`를 추가했다.
- 사용자가 `HEARING_TEST_DB_PASSWORD` 전달 여부를 확인한 단일 PowerShell 블록에서 전용 테스트를 실행했고 `BUILD SUCCESSFUL in 17s`, `TEST_EXIT_CODE=0`을 확인했다. XML은 tests=7, failures=0, errors=0, skipped=0, time=9.397초다.
- 실제 Spring `MemberService` Bean과 Oracle Repository로 회원가입·IDENTITY·정규화·USER 역할·Argon2id PHC 저장/matches/255자 제한, 본인 조회, 이름·이메일 변경/no-op, 비밀번호 변경과 실패 원자성, 잘못된 ID·ADMIN 역할을 검증했다.
- Service 중복 사전 검사와 Oracle `UNIQUE_MEMBERS_3` 직접 위반을 구분했다. 동시 중복 생성은 독립 트랜잭션 두 개 중 1개 성공·1개 실패와 최종 1행을 확인했다. 정확한 HTTP 409 변환은 실제 인증 HTTP 단계의 미검증 한계로 남긴다.
- commit 후 독립 재조회, 강제 예외 rollback 후 미존재, `PESSIMISTIC_WRITE` 대기·해제·순차 반영을 실제 Oracle에서 확인했다. 각 테스트 전 기존 회원 ID 집합을 저장하고 종료 시 실행 prefix 회원만 삭제한 뒤 기존 ID 집합 일치와 prefix 잔존 0건을 assertion했다.
- 최초 사용자 실행은 테스트 JVM에 환경변수가 전달되지 않아 7/7 FAIL했으며 DataSource 생성 전에 보호 검사로 중단되어 DB 접속·DML은 없었다. 코드 수정 없이 같은 PowerShell 프로세스에서 환경변수를 검증·전달해 성공했다.
- Member DTO 8개·Service 15개·Controller 10개, 총 33/33 회귀 테스트는 33초에 PASS했고 `build -x test`는 7초에 PASS했다. 운영 코드·DB 구조·기존 테스트는 변경하지 않았다.
- 다음 작업은 사용자 오류 문서 갱신과 COMMIT-015 반영 검토다. 실제 로그인·HttpSession·CSRF·비밀번호 변경 HTTP는 5단계, 회원 탈퇴는 4-16에서 진행한다.

### 29.1 오류 기록 통합 반영 및 COMMIT-015 준비

- 2026-12-22 사용자 승인에 따라 `TROUBLESHOOTING.md`를 사용자 전용 수정 방식에서 ChatGPT 검토·사용자 승인 범위의 Codex 직접 갱신 방식으로 변경했다. Git Add·Commit·Push는 계속 사용자만 수행한다.
- 기존 ERR-043 상세 기록에 4-4-6 Markdown 검색과 4-4-7 Java 검색의 Windows 글로브 오류 재발·정상 재검색 이력을 추가했으며 해결 완료 상태와 번호를 유지했다.
- ERR-051 환경변수 미전달, ERR-052 첨부 텍스트 접근 실패, ERR-053 작업공간 연결 실패를 신규 등록했다. 전체 53건, 해결 51건, 부분 해결 2건, 미해결 0건, 해결률 96.23%, 다음 번호 ERR-054로 실제 파일 집계를 갱신했다.
- ERR-052·053은 ChatGPT가 전달한 기존 작업 이력임을 명시하고 원본 로그를 Codex가 독립 확인한 것으로 기록하지 않았다. 원래 첨부 방식과 원래 작업공간 복구는 NOT TESTED로 유지했다.
- 기능 단위로 구현·검증·관련 문서 갱신을 연속 수행하고 불필요한 중간 승인과 완료 검증 반복을 줄이는 운영 방식을 AGENTS.md에 반영했다. 보안·무결성·검증·사용자 Git 작업 기준은 유지했다.
- COMMIT-015 후보는 Member Oracle 테스트 1개, 기존 관련 문서, AGENTS.md와 오류 기록 운영 변경을 포함한다. HearingAid CRUD에는 진입하지 않았다.

### 29.2 COMMIT-015 GitHub 반영 완료 및 4-5 준비

- COMMIT-015 `test: Member CRUD Oracle 통합 검증 완료`를 2026-12-22 13:07:47 KST에 Commit했다. SHA는 `00cc3ca28af01671c7a9dece068ddeccd4a1c318`이다.
- 신규 1개·수정 11개·삭제 0개, 총 12개 파일, +868/-31이며 누적 Commit은 15개다.
- 로컬 `main` HEAD와 `origin/main`이 위 SHA로 일치하고 Working Tree clean 상태임을 읽기 전용 Git 명령으로 확인했다. 사용자가 Push 완료를 명시했으며 원격 참조 일치로 반영 상태를 재확인했다.
- 다음 단계는 4-5 HearingAid CRUD다. 4-5-1에서는 기존 Entity·Repository·DB/API 명세와 미확정 업무 정책을 확인하고 구현 코드는 변경하지 않는다.
