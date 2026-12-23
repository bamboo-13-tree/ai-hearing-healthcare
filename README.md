# AI 기반 보청기 헬스케어 통합 관리 시스템

보청기 사용자, 기기, 사용 이력, 청력검사 및 고객지원 정보를 통합 관리하는 웹 애플리케이션입니다. Spring Boot와 Oracle 기반 CRUD·인증 및 권한, 로컬 LLM 기반 AI Agent 9개 Action과 머신러닝 7개 분석 모델을 통합했습니다.

## 시스템 구성 및 최종 실행 안내

```text
React (브라우저) → Spring Security/MVC → Spring Data JPA → Oracle
                        └→ FastAPI/Uvicorn → Ollama gemma3:4b 또는 scikit-learn 모델 7개
```

- 개발 실행은 Vite 5174와 Spring Boot 8088, 배포 실행은 React 정적 파일을 포함한 WAR(Tomcat 8088)를 사용합니다. FastAPI 8000, Ollama 11434, Oracle 1521은 동일합니다.
- 최종 산출물은 `build/libs/hearinghealthcare-0.0.1-SNAPSHOT.war`이며 `gradlew.bat --no-daemon bootWar`로 React 빌드 및 generated static 포함을 수행합니다. 외부 Tomcat ROOT 컨텍스트(`/`) 사용으로 React Router·`/api` 경로를 유지합니다.
- [실행 및 배포 가이드](docs/DEPLOYMENT_GUIDE.md): 필수 설치/Oracle 연결, 가상환경, 7개 모델 재생성, 개발·배포, 시연, 제출 및 백업. [검증 결과](docs/TEST_RESULTS.md), [성능](docs/PERFORMANCE.md), [한계 및 개선](docs/IMPROVEMENTS.md)을 참고하세요.


## 1. 개발 환경

| 구분 | 기술 및 버전 |
| --- | --- |
| 운영체제 | Windows 10 Pro 22H2 |
| Java | JDK 21 |
| Backend | Spring Boot 4.1.2, Spring Data JPA |
| Database | Oracle Database 26ai |
| Frontend | React 19.3.1, Vite 8.4.0, Node 24.22.2, npm 11.19.1 |
| Python API | Python 3.12.10, FastAPI 0.165.0, Uvicorn 0.55.0 |
| Local LLM | Ollama 0.40.25(현재 설치 확인), gemma3:4b |
| Machine Learning | NumPy 2.5.5, scikit-learn 1.9.1, SciPy 1.18.1, Joblib 1.6.0 |
| Build / Version Control | Gradle Wrapper 9.9.3, Git, GitHub |
| WAS | 외부 Apache Tomcat 11.0.25(설치 확인), Boot 내장 11.0.27 |

기존 확정 버전 및 현재 설치 상태를 기록했습니다. Ollama의 과거 확정 기록은 0.40.21이며 현재 설치 버전은 0.40.25로 확인되었습니다. 이번 작업에서 기술 버전을 변경하지 않았습니다.

## 2. 주요 기능

| 구분 | 기능 |
| --- | --- |
| 회원 관리 | 회원가입, 로그인, 권한 관리, 계정 관리 |
| 보청기 관리 | 제품, 등록 기기, 설정, 사용 기록, 상태 기록 관리 |
| 청력 관리 | 청력검사 및 검사 결과 관리 |
| 고객지원 | 사용자 피드백, 공지사항, FAQ, 문의 및 답변, 회사 정보 |
| AI Agent | 로컬 LLM을 이용한 사용자 데이터 조회 및 안내 |
| 지도학습 | 소음 환경 분류, 청력 변화 예측, 보청기 설정 추천, 보청기 이상 감지 |
| 비지도학습 | 청력 변화 패턴 탐색, 사용자 생활환경 분석, 비정상 사용 패턴 감지 |

일반 만족도 기반 추천, 강화학습, 보청기 자동 제어, 의료적 진단 및 외부 청력검사 결과 자동 수집은 개발 범위에서 제외합니다.

## 3. 프로젝트 구조

```text
hearinghealthcare/
├── src/main/java/kim/boot/hearinghealthcare/  # Java MVC 백엔드
├── src/main/resources/                      # 애플리케이션 설정
├── src/main/react/                          # React 프론트엔드
├── python/                                  # FastAPI, AI Agent, ML
├── database/                                # Oracle 스키마 및 초기 데이터 SQL
├── data/                                    # 데이터 관련 경로
├── docs/                                    # 설계 문서
├── README.md
├── AGENTS.md
└── PROGRESS.md
```

단일 Git 저장소 안에서 백엔드, 프론트엔드 및 Python 기능을 관리합니다. Java는 Controller → Service → Repository의 단방향 MVC 구조를 사용하며, Python에서 Oracle에 직접 접속하지 않습니다.

## 4. 데이터베이스

- 테이블 16개, 컬럼 152개, IDENTITY 16개, View 0개
- 명시적 제약조건 104개: PK 16개, FK 23개, UNIQUE 7개, CHECK 58개
- [ERD](docs/ERD.md) / [DDL](database/schema.sql) / [초기 데이터 SQL](database/data.sql)
- 현재 확정된 초기 데이터가 없어 `data.sql`에는 실행 SQL이 없습니다.

## 5. 실행 환경

| 구성 | 포트 |
| --- | ---: |
| Spring Boot | 8088 |
| React / Vite | 5174 |
| FastAPI | 8000 |
| Ollama | 11434 |

Oracle 접속 설정은 `src/main/resources/application.properties`와 해당 환경변수를 기준으로 합니다. 실제 비밀번호 및 비밀값은 Git에 등록하지 않습니다.

Oracle 스키마가 구축된 환경에서 PowerShell로 Spring Boot를 실행할 수 있습니다.

```powershell
.\gradlew.bat bootRun
```

React 개발 서버는 프로젝트 루트에서 별도 PowerShell로 실행합니다.

```powershell
npm run dev
```

브라우저에서 `http://localhost:5174`를 열면 React 화면이 렌더링됩니다. REST 요청은 기존 Vite 프록시를 사용합니다. 5단계에서 실제 Spring Security 인증 체인, 세션 및 CSRF 연결을 구현했습니다. AI Agent는 프로젝트 루트에서 `.\.venv\Scripts\python.exe -m uvicorn python.main:app --host 127.0.0.1 --port 8000 --workers 1 --no-access-log`로 기동하며 기존 Ollama 서버와 gemma3:4b 모델을 사용합니다. 지도학습 모델은 서비스 및 Ollama가 실행되지 않는 상태에서 프로젝트 루트의 `.\.venv\Scripts\python.exe -m python.machine_learning.supervised.train`으로 순차 학습합니다. 기존 모델 버전을 덮어쓰지 않으며, 비지도학습 모델은 동일한 미기동 조건에서 `.\.venv\Scripts\python.exe -m python.machine_learning.unsupervised.train`으로 3개만 순차 학습합니다. 학습된 7개 모델은 같은 FastAPI 서버의 단일 모델 캐시에서 로딩됩니다. 모델 바이너리 및 로컬 메타데이터는 Git 제외 대상입니다.

## 6. 개발 순서 및 현재 상태

초기 개발환경과 Oracle 데이터베이스 구축·Spring Boot 연동을 완료했습니다. Entity 16개와 영속 필드 152개 매핑, Repository 16개와 Query Method 52개(일반 38개, 비관적 잠금 14개)의 구현 및 실제 Oracle 검증도 완료했습니다.

JPA 매핑·Repository Bean 통합 테스트 5개와 실제 Repository 통합 테스트 4개는 서로 다른 시점에 개별 실행하여 모두 통과했습니다. Entity 16개 CRUD, Query Method 52개 실행, 잠금 메서드 14개 호출 및 대표 잠금 경쟁 사례의 Commit/Rollback 동작을 검증했습니다. 테스트용 Oracle 스키마 삭제와 개발용 DB 최종 보호 확인도 완료했습니다.

COMMIT-015까지 GitHub 반영을 완료했습니다. 4-2 공통 처리, Product CRUD, Member CRUD와 각각의 실제 Oracle 검증을 완료했습니다. Argon2id 정책·의존성·성능·SecurityConfig·회원 비밀번호 저장 검증도 완료했으며 실제 로그인·세션·CSRF는 5단계 대상입니다.

COMMIT-017까지 GitHub 반영을 완료했습니다. 4-6~4-10 보청기 설정·사용/상태 기록·청력검사/결과·사용자 피드백의 구현 및 비DB 29/29, Oracle 7/7(별도 실행 합산), 대상 8개 테이블의 fixture 복구를 완료했습니다.

4-11~4-15 공지사항·FAQ·회사 소개·문의 및 답변·분석 결과와 추천 관리의 확정 API 구현 및 필수 통합 검증을 완료했습니다. 신규 비DB 19/19, 실제 테스트 전용 Oracle 7/7, 대상 10개 테이블 fixture 복구 및 최종 빌드가 통과했으며 COMMIT-018 반영을 확인했습니다. 4-16 회원 탈퇴 API와 12개 테이블의 트랜잭션 순차 삭제 구현 및 필수 검증을 완료했습니다. Member 비DB 39/39, 실제 Oracle 5/5, 전체 16개 테이블 전후 행 수 일치·fixture 복구 및 비접속 빌드 PASS, COMMIT-019 반영을 확인했습니다. ML 실행, 인증·세션 무효화는 후속 단계에서 구현합니다. 상세 범위는 [테스트 결과](docs/TEST_RESULTS.md)에 기록했습니다.

4-17~4-20의 최신 승인 범위로 React CRUD 화면·API 연결과 검증을 완료했습니다. React 계약/fixture HTTP 11/11 및 React·Gradle 빌드가 통과했으며 COMMIT-020 반영을 확인했습니다. 기존 Oracle CRUD 결과와 데이터 복구 근거는 유지합니다.

5단계 로그인, HttpSession, 권한, CSRF, 비밀번호 변경/탈퇴 후 세션 무효화, 관리자 상품 전체 조회를 구현하고 필수 검증을 완료했습니다. 비DB 53/53, React 계약 11/11, 테스트 전용 Oracle HTTP 3/3 및 16개 테이블 fixture 복구 PASS입니다. 실제 브라우저 fixture 인증 연동과 별도의 실제 Vite/Oracle HTTP 검증을 구분합니다. 실제 HTTPS 배포는 미검증이며 테스트 스키마는 이후 AI·ML 통합 검증을 위해 유지합니다. COMMIT-021 반영 완료 상태입니다.

6단계 AI Agent의 9개 Action, USER/CSRF 보호, React 질문 화면 및 FastAPI/Ollama 연결을 구현했습니다. 실제 모델 Action 9개 선택·자동 대상 선택 정책, 비DB Java 20/20·Python 8/8, 실제 브라우저 fixture, 테스트 전용 Oracle HTTP 1/1 및 16개 테이블 fixture 복구 PASS로 6단계를 완료했습니다. 실제 브라우저 fixture와 실제 Vite/Oracle HTTP 검증을 구분합니다. COMMIT-022 반영 완료 상태입니다. 7단계 지도학습 모델 4개 실제 학습·평가·예측, Spring/FastAPI 및 React 분석 연동을 구현했고 테스트 전용 Oracle 통합 검증 1/1, 분석 4건·추천 1건 저장/중복 방지/rollback 및 16개 테이블 fixture 복구 PASS로 7단계를 완료했습니다. COMMIT-023 반영을 확인했습니다. 8단계 비지도학습 3개 모델도 실제 학습·평가·예측 및 분석 화면을 구현했습니다. 실제 FastAPI 7/7, 비DB Java 31/31, Python 15/15, React 브라우저 fixture 및 빌드 PASS입니다. 실제 테스트 전용 Oracle HTTP 통합 1/1, 비지도학습 3종 및 기존 지도학습 소음 모델 교차 분석·중복 방지·rollback·AI 연동과 16개 테이블 fixture 복구 PASS로 8단계를 완료했습니다. COMMIT-024 반영 확인 완료. 9~10단계 실제 React·Spring Boot·Oracle·FastAPI·Ollama·7개 ML 통합 검증 1/1 PASS, UNIQUE 충돌·16개 테이블 행 수/데이터 해시 복구·실제 성능 측정을 완료했습니다. COMMIT-025 반영을 확인했습니다. 11단계에서는 React 정적 리소스를 포함한 최종 WAR를 실제 외부 Tomcat 11.0.25에 배포하고, 실제 브라우저·정적 리소스·인증·CRUD·AI·ML·Oracle 통합 테스트 1/1 및 16개 테이블 데이터 해시 복구를 완료했습니다. 제출 준비 완료 및 COMMIT-026 반영 대기 상태입니다. 실제 제출·영상 제작·사용자 학습, HTTPS 공개 환경, 동일 JVM hot redeploy는 후속 작업입니다.

상세 개발 현황과 미완료 검증은 [PROGRESS.md](PROGRESS.md), 개발 및 AI 작업 규칙은 [AGENTS.md](AGENTS.md)를 참고합니다.

AI Agent 및 머신러닝 결과는 교육·참고용이며 의료적 진단이나 전문적인 청력검사를 대체하지 않습니다.

## 7. 테스트용 Oracle 실행 기준

Oracle 통합 테스트는 개발용 사용자가 아닌 `HEARINGHEALTHCARE_TEST`만 사용하며 비밀번호는 `HEARING_TEST_DB_PASSWORD` 환경변수로 전달합니다. 환경변수가 없으면 테스트는 개발 DB로 대체하지 않고 중단됩니다.

- `initialSchemaTest`: 신규 테스트 스키마 구축 직후 데이터 0건과 초기 IDENTITY를 1회 검증합니다.
- `test`: 초기 상태 태그를 제외한 반복 가능한 일반 테스트를 실행합니다.
- `build`: 일반 테스트를 포함하지만 초기 스키마 테스트는 자동 실행하지 않습니다.

현재 테스트 스키마는 실제 CRUD·잠금 테스트로 IDENTITY가 증가했으므로 `initialSchemaTest`를 다시 실행하면 안 됩니다. 실제 검증에서는 초기 테스트 1/1, 일반 테스트 10/10, 반복 일반 테스트 10/10, 전체 build 테스트 10/10이 모두 성공했고 테스트 데이터는 0건으로 정리됐습니다. 테스트 스키마는 4단계 최종 검증까지 유지합니다.

## 8. 공통 오류 응답

공통 오류 JSON은 `code`와 `message` 두 필드로 구성하며 원본 예외, SQL, 스택 트레이스, 접속정보 및 민감정보를 포함하지 않습니다. 405·415 등 업무 오류로 매핑되지 않는 프레임워크 응답은 HTTP 상태와 헤더를 유지하고 본문을 비워 둡니다.

4-2-3 v2 보완 후 컴파일과 `assemble`은 각각 BUILD SUCCESSFUL로 확인했습니다. 4-2-9에서는 요청 매핑과 테스트 전용 DataSource가 준비되지 않아 실제 HTTP 응답 검증이 BLOCKED로 남았습니다.

```json
{
  "code": "RESOURCE_NOT_FOUND",
  "message": "요청한 데이터를 찾을 수 없습니다."
}
```

개발계획서의 오류 코드 22개와 HTTP 상태 매핑은 정적 검토 및 컴파일을 완료했습니다. 실제 HTTP 요청별 오류 응답, 405·415 유지와 정상 응답 영향은 후속 공통 기능 통합 검증 대상입니다.

## 9. JSON 처리 기준

Spring Boot 4.1.2가 관리하는 Jackson Databind 3.1.7을 사용합니다. 외부 DTO는 snake_case, 알 수 없는 POJO 필드는 거부하며 숫자·문자열·Boolean 사이의 자동 변환과 실수의 정수 절삭을 허용하지 않습니다. JsonNode에서는 BigDecimal 정밀도와 후행 0, 명시적 null을 보존합니다.

Mapper 직접 검증에서 `12.3400`과 `12.345` 보존, 정수 대상의 `12.0`·`1e2` 거부, 금지된 scalar 변환, null/누락 구분과 Map 키 유지가 통과했습니다. Product DTO의 Java 시간 직렬화와 PATCH 구분도 직접 검증했으며 Spring MVC HTTP 경로는 후속 재검증 대상입니다.

## 10. 원본 JSON 입력 검증

`JsonInputValidator`는 요청 객체의 허용 필드, 필수 여부와 nullable 계약을 호출부에서 전달받아 누락과 명시적 null을 구분합니다. 정수는 원본 JSON 정수만, 소수는 원본 JSON 숫자만 허용하며 변환 전에 범위와 자릿수를 검사합니다. 문자열 길이는 UTF-16 코드 유닛 수가 아닌 Unicode 코드 포인트 수를 사용합니다.

외부 ID는 ASCII 십진 숫자 문자열과 1~`Long.MAX_VALUE` 범위를 검사합니다. 날짜는 `yyyy-MM-dd`, 시각은 오프셋 없는 ISO LocalDateTime과 입력 소수부 최대 6자리만 허용합니다. 자동 trim, 대소문자 변경, 반올림, 절삭, 기본값 입력 및 시간대 변환은 하지 않습니다.

실제 Jackson 3.1.7 Mapper 직접 검증에서 미등록 필드, 누락/null, 자료형 교차 입력, 소수 자릿수와 음수 범위, ID 경계, 혼합 문자 길이, 윤년 및 시각 소수부·오프셋 사례가 모두 예상 결과와 HTTP 400 오류 코드로 확인됐습니다. Spring MVC HTTP 요청은 4-2-9에서 BLOCKED였으며, 이후 4-3 Product CRUD에서 DTO·PATCH 업무 조건을 연결하고 standalone MockMvc 및 ProductService Oracle 통합 검증을 수행했습니다. 실제 인증 세션을 포함한 실서버 HTTP 검증은 후속 단계에서 수행합니다.

## 11. MVC 및 SPA 경로 기준

개발 중에는 Vite `localhost:5174`가 `/api` 요청을 Spring Boot `localhost:8088`로 프록시합니다. 이 흐름을 위해 Spring MVC에 별도 CORS 허용이나 인증·CSRF 인터셉터를 추가하지 않습니다.

React Router를 이용한 CRUD 화면 라우팅을 구현했습니다. 개발 서버의 화면 새로고침과 오류 표시를 확인했습니다. Gradle은 Vite `dist`를 WAR 정적 리소스로 복사하지 않으며 배포 단계의 SPA 포워딩 및 패키징은 후속 검증 대상입니다. `WebMvcConfig`는 기존 빈 상태를 유지합니다.

React Router의 실제 허용 UI 경로와 WAR 패키징이 구현되면 해당 UI 경로만 명시적으로 포워딩합니다. `/api`, `/api/**`, `/error`, 실제 정적 리소스, 미등록 경로 및 전체 `/**`는 SPA 포워딩 대상에서 제외합니다. 외부 WAR Context Path와 Router basename/API base도 배포 연결 단계에서 함께 검증합니다.

## 12. Product DTO 및 PATCH 입력

Product 등록 입력은 제조사, 상품명, 모델명과 보청기 유형을 필수로 받습니다. 설명은 생략하거나 null로 지정할 수 있고, 상태를 생략하면 DTO가 생략 상태를 유지하여 후속 Service에서 `ACTIVE` 기본값을 적용할 수 있습니다. 서버 생성 ID와 시각 및 미등록 필드는 요청에서 거부합니다.

PATCH DTO는 각 필드의 존재 여부를 값과 별도로 보존합니다. 따라서 빈 객체의 description 생략, `{"description":null}`의 값 제거, 문자열 지정의 값 변경을 구분합니다. non-null 필드의 명시적 null은 거부하고 status 생략 시 기본값을 자동 입력하지 않습니다.

Product 응답은 9개 확정 필드만 제공하며 ID는 문자열, 생성·수정 시각은 `LocalDateTime`을 사용합니다. 직접 Mapper 검증 결과 snake_case 필드, nullable description 및 `2026-12-09T10:00:00`과 `2026-12-09T10:00:00.123456` 형식의 시각 직렬화가 통과했습니다. 4-2-9에서는 실제 HTTP 검증이 BLOCKED였으나, 이후 4-3에서 ProductService Oracle 통합 검증 및 standalone MockMvc 검증을 완료했습니다. 실제 인증 세션을 포함한 실서버 HTTP 검증은 후속 로그인·권한 단계에서 수행합니다.

## 13. 비밀번호 해시 정책

4-2-8에서 Spring Security Crypto 7.1.2의 DelegatingPasswordEncoder와 기본 BCrypt cost 10을 구현·검증했으나, 이후 사용자 승인에 따라 BCrypt 직접·간접 사용을 금지하고 Argon2id로 교체했습니다. 기존 구현 및 검증 이력은 PROGRESS.md에 보존합니다.

### 13.1 적용 기술 및 설정

- Spring Security PasswordEncoder
- Argon2PasswordEncoder
- Bouncy Castle 1.87
- Argon2id 기반 비밀번호 해시
- 자동 Salt 생성 및 PHC 문자열 저장

| 항목 | 적용값 |
|---|---|
| 알고리즘 | Argon2id |
| Salt | 16 bytes |
| Hash | 32 bytes |
| Memory | 19,456 KiB (19 MiB) |
| Iterations | 2 |
| Parallelism | 1 |
| Argon2 버전 | 19 |

OWASP 권장 설정과 실제 개발환경에서 측정한 해시 생성·검증 시간 및 동시 실행 성능을 고려하여 최종 설정을 선정했습니다.

### 13.2 비밀번호 입력 및 보안 정책

- 최소 15 Unicode 코드 포인트
- 최대 128 Unicode 코드 포인트
- 영문, 한글, 숫자, 특수문자, 이모지 및 공백 허용
- 전체 공백 비밀번호 거부
- 앞뒤 공백 및 대소문자 보존
- 자동 trim, 절삭, 대소문자 변환 및 Unicode 정규화 미적용
- 특정 문자 종류의 조합 강제 없음
- 비밀번호 확인값은 원본과 정확히 일치
- 평문 비밀번호 저장 금지
- 비밀번호 및 해시의 API 응답·로그 출력 금지
- BCrypt 직접·간접 사용 금지
- 이메일 인증 및 이메일 기반 비로그인 계정 복구 제외

### 13.3 구현 및 검증 상태

- Argon2id 의존성 추가 완료
- 설정 후보 3개 기능 및 성능 비교 완료
- 기존 SecurityConfig의 PasswordEncoder 교체 완료
- 독립 Argon2id 기능·성능 테스트 1/1 PASS
- 실제 SecurityConfig PasswordEncoder Bean 테스트 3/3 PASS
- DB 비접속 빌드 PASS
- 기존 개발용 MEMBERS 데이터 0건 확인
- 기존 DB 구조 유지

비밀번호 입력 정책의 업무 검증, 실제 회원가입, Oracle 해시 저장, 로그인, 세션, CSRF 및 비밀번호 변경 후 세션 무효화는 후속 단계에서 구현·검증합니다.

### 13.4 관련 문서

- [기술적 의사결정](docs/TECHNICAL_DECISIONS.md)
- [보안 및 데이터 무결성](docs/SECURITY_AND_INTEGRITY.md)
- [성능 측정 및 개선](docs/PERFORMANCE.md)
- [테스트 및 검증](docs/TEST_RESULTS.md)

## 14. 공통 기능 HTTP 검증 상태

4-3에서 Product의 공개 조회와 관리자 등록·수정·삭제 요청 매핑을 추가했습니다. 일반 실행 설정은 개발 DB 사용자를 가리키고 테스트의 동적 DataSource 설정은 일반 WAR 기동에 적용되지 않습니다. 테스트 DB 비밀번호가 준비되지 않아 서버를 시작하지 않았습니다.

Product 정상 응답, 대표 400 오류, 405·415 헤더와 예외 정보 미노출은 Security 필터와 DB를 제외한 standalone MockMvc에서 검증했습니다. 미등록 경로와 실제 Security·DataSource를 거친 실서버 HTTP는 아직 검증되지 않았습니다. 기존 Mapper, 입력 검증기, Product DTO·PATCH와 PasswordEncoder의 직접 검증 PASS도 실서버 결과와 구분합니다.

현재 Boot WAR에는 최신 Java 클래스가 포함됐지만 `index.html`과 asset 파일은 없습니다. 정적 리소스 제공과 SPA 새로고침은 현재 적용 대상이 아닙니다. 실제 요청 매핑과 안전한 테스트 DataSource가 준비된 후 HTTP 항목을 다시 검증해야 하며, 공통 기능 전체가 HTTP 검증을 통과한 것으로 기록하지 않습니다.

4-2 단계별 결과와 4-3 Product CRUD의 빌드·BLOCKED 상세 내용은 [PROGRESS.md](PROGRESS.md)를 참고합니다. 승인된 테스트용 DataSource와 신뢰 가능한 관리자 회원 ID 공급 경로가 준비되면 정상 응답, 대표 오류 JSON, 405·415 헤더와 오류 원문 미노출을 다시 확인합니다.

## 15. Product CRUD 상태

`/api/products`에 ACTIVE 상품 목록·상세와 관리자 등록·수정·삭제 Controller/Service를 구현했습니다. 외부 ID 문자열 검증, DTO 응답, 상태 기본값, PATCH 생략·null 구분, 수정·삭제 비관적 잠금, 보청기 참조 상품 삭제의 `RESOURCE_IN_USE` 처리를 적용했습니다. `compileJava compileTestJava`와 `assemble`은 현재 소스에서 통과했습니다.

쓰기 요청은 서버가 검증한 회원 ID만 Service에 전달하고 회원 존재와 ADMIN 역할을 다시 확인합니다. 로그인 연동 전에는 이 값을 공급하는 신뢰 경로가 없으므로 관리자 HTTP 쓰기는 허용되지 않으며, 임시 관리자나 보안 완화는 적용하지 않았습니다.

상품 정확 중복은 승인된 기존 `400 INVALID_VALUE`로 거부합니다. trim한 제조사·모델명으로 후보를 조회하고 제조사·모델명·상품명·보청기 유형이 모두 같을 때만 중복으로 판정하며, PATCH에서는 자기 ID를 제외합니다. 직접 검증에서 중복 등록·PATCH 거부, 저장 미호출, 거부된 PATCH의 엔티티 미변경과 이름·유형이 다른 후보의 허용을 확인했습니다. 복합 UNIQUE가 없으므로 DB 수준의 동시 중복 방지를 보장하지는 않습니다.

초기 Product 검증에서는 테스트 DB 비밀번호가 미설정되어 Oracle 통합 검증이 BLOCKED였으나, 이후 승인된 방식으로 테스트 전용 환경변수를 전달하여 ProductService Oracle 전용 통합 테스트를 완료했습니다. 실제 인증 세션을 통한 관리자 HTTP 쓰기는 로그인 단계 선행으로 아직 BLOCKED이며 임시 관리자나 보안 완화는 적용하지 않습니다. 4-4 Member CRUD는 별도 작업으로 진행합니다.

Oracle 없이 수행한 standalone MockMvc 검증에서는 Product 목록·상세 200, 문자열 ID와 9개 snake_case 필드, 없는 상품 404, 잘못된 ID와 JSON 400, 405 `Allow: POST, GET`, 415 `Accept: application/json`을 확인했습니다. 400·404 본문에는 예외·스택·SQL 정보가 없었고 405·415 본문은 비어 있었습니다. 이 검증은 실제 Controller·전역 예외 처리·Jackson 설정을 사용했지만 Service 조회 응답을 대역하고 Security 필터를 적용하지 않았으므로 실서버 인증·DB 결과와 구분합니다.

ProductService Oracle 전용 통합 테스트 4개를 테스트 전용 `HEARINGHEALTHCARE_TEST`/`FREEPDB1`에서 실행해 모두 통과했습니다. 실제 ProductService Bean과 Repository를 통해 조회·등록·수정·삭제, 권한, 정확 중복, Product 잠금 경로, 참조 삭제 거부, flush, rollback 및 고유 fixture 잔존 없음을 확인했습니다. 과거 비밀번호 미설정 BLOCKED는 당시 이력으로 유지하되 이번 안전한 환경변수 전달 실행으로 해제됐습니다. 실제 인증 세션을 포함한 실서버 HTTP는 로그인 단계 선행으로 아직 BLOCKED입니다.
