# 기술적 의사결정

## 11단계 WAR 배포 결정

- 실제 외부 Tomcat ROOT 컨텍스트 배포 및 전체 종료, WAR SHA/브라우저·5개 직접 경로·API·16개 복구 확인. 외부 공유 드라이버와 WAR 드라이버 공존, 종료 시 JDBC ThreadLocal 검사 경고 확인. 승인된 기존 버전 및 전체 JVM 종료 방식 유지, 같은 JVM 재배포와 드라이버 로딩 정책 변경은 후속 별도 검토 대상.

- 개발계획서 제19장 및 11단계 승인에 따라 Vite 결과는 Gradle generated resources의 static으로 포함하고 소스 static에 중복 저장하지 않는다. 외부 Tomcat ROOT 컨텍스트 사용으로 기존 BrowserRouter·`/api` 주소를 일치시킨다. 실제 페이지 allowlist만 SPA forward, API/미등록 경로와 정적 실제 파일은 제외하고 보안은 GET/HEAD UI·정적 asset만 허용. 기존 API 인터페이스 및 권한 정책 유지. 독립 CATALINA_BASE로 실제 WAR 검증을 준비하여 기존 Tomcat/DB 설정을 변경하지 않는다.

## 9~10단계 최종 검증 방식

- 실제 최종 통합에서 독립 Oracle UNIQUE 3종, 롤백·AI 읽기 전용·최종 정리에 대해 16개 테이블 동일성(총 48개 비교), 7종 모델의 단일 시스템 내 실행 및 추천 1개, 브라우저 사용자 흐름을 확인했다. 설계 및 운영 코드 변경 없음. 실제 자원 표본 최대치와 개별 전환 순간 미측정을 구분한다.

- 기존 실제 단계별 테스트를 재사용하고 누락된 연속 브라우저 E2E/7종 교차 모델/분석 및 추천 UNIQUE 충돌/전체 행 해시를 독립적인 테스트로 추가한다. 원본 해시는 Java JDBC read-only SELECT와 고정 테이블·PK 정렬, SERIALIZABLE 읽기 스냅샷 및 셀 별 경계·NULL 표식으로 구분해 계산한다. SQL은 테스트 전용 데이터 보존 검토이며 서비스 Repository 계약 변경 없음.
- 실제 브라우저 E2E는 사용자 비밀번호를 한 번만 받아 실제 embedded Spring/Oracle/FastAPI/Vite를 띄우고 테스트 fixture ID 및 단계 파일로 기존 브라우저 도구와 연결한다. fixture 브라우저 입력과 테스트 Java HTTP 원본 보강을 구분한다. 실제 HTTP 장애는 운영 Ollama를 고의 중단하지 않고 localhost FastAPI 테스트 전용 지연 endpoint를 이용. timeout이 확인된 경우와 취소 후 종료 불명인 경우를 각각 검증한다. 후자는 기존 보수적 잠금 정책으로 자동 해제하지 않는다.

## 8단계 비지도학습

- 최종 실제 Oracle 검증으로 모델 결과 저장 유형, 추천 미생성, 중복 키 재사용 및 TransactionTemplate rollback, AI·ML 경합 429를 확인했다. 전체 모델 캐시는 기존 실제 Python 캐시 교체 검증과 구분한다. 기존 계약 및 의사결정 변경 없음.

- 2026-12-23 사용자 승인: StandardScaler를 train에서만 fit, KMeans k=2~5 검증 Silhouette 선택, test 최종 평가. 결과 k=2/4. IsolationForest contamination=auto (기본값), n_jobs=1, seed=42, 비지도 분류가 의료적 이상을 확정하지 않음. 군집 번호는 모델 버전의 인덱스, 중심값 역변환으로 중립적 설명. 신규 모델 버전 기존 4개와 분리.
- 사용자 소유 전 기기의 겹침/접촉 구간 합집합을 날짜·시간대 기준으로 집계. 불일치/UNKNOWN 환경은 알고 있는 환경 비율 분모에서 제외하며 미관측일을 0으로 추정하지 않는다. 날짜는 KST, 미세초 합산 후 파생 비율 12자리 계산. Member 잠금 이후 스냅샷 키 재계산으로 기존 저장 경합 정책 유지. 분석 유형별 learning_type을 키와 저장에 반영하고 비지도학습에 추천을 생성하지 않는다. 기존 캐시/ExecutionGate 공유.

## 7단계 지도학습

- 외부 POST 201/동일 200과 내부 /internal/ml/{analysis_type} (request_id, expected_model_version, feature_schema_version, data_source, input_data) 사용. DB 변경 없음. Spring이 읽기 스냅샷/고정 순서 SHA-256 키 생성·모델 호출·유효 범위 확인, 별도 저장 트랜잭션의 Member→기기(관련 상품) 잠금 및 원본 재조회, 추천 1개 저장. UNIQUE 충돌 rollback 후 별도 읽기 트랜잭션에서 기존 결과 조회.
- 100 synthetic subject 그룹 단위 결정적 seed 42 분리, OneHotEncoder/ColumnTransformer/Pipeline 및 RandomForestClassifier n_estimators=100/n_jobs=1/random_state=42(별도의 최적 파라미터 명세 없음으로 초기 기본값), LinearRegression 기본값. 실제 의료 Label이 아닌 합성 규칙이며 실제 회원 CSV를 복제하지 않았다. 모델 metadata는 경로·버전·Feature 순서·라이브러리·CSV/바이너리 SHA 확인 후 로딩. 모델 버전 디렉터리 덮어쓰기 거부.
- 상품 코드는 교육용 DEMO_A/DEMO_B(제조사 DEMO, 모델 A/B)만 학습하여 지원한다. 실제 상품 임의 매핑/재학습 없음. 수동 소음 기록의 측정 근거 컬럼 부재로 422 처리, 직접 교육용 소음값만 분석. 오류 기록 관측 경계 및 실제 기간 기록 확인, 중복 건수는 상태 기록 수이며 전체 발생 수/연속 관측을 보장하지 않는다.
- 기존 Python AI 실행 상태와 Spring ExecutionGate를 공유하며 다른 모델 로딩 전 기존 캐시 해제. 학습은 FastAPI 비실행·Ollama 미로딩 상태에서 순차 수행. 외부 요청 429와 내부 ML_BUSY 503 구분. 실제 timeout 취소 전파는 미검증. 최종 Oracle 통합에서 201/동일 200, 재추론 미호출 및 추천 저장 예외 시 실제 DB rollback·AI/ML 경합 429를 확인했다. 실제 UNIQUE 충돌 독립 검증은 이전 계약을 유지하며 이번 실행에서는 미수행.

## 6단계 AI Agent

- Spring이 기존 Service를 호출하고 Python은 LLM의 구조화 선택·답변만 담당한다. Ollama generate의 JSON Schema format, stream=false, CPU num_gpu=0, temperature=0, num_ctx=4096, 256/512 예측, keep_alive=5m를 사용한다. [Ollama Generate API](https://docs.ollama.com/api/generate), [Ollama FAQ](https://docs.ollama.com/faq).
- JDK HttpClient HTTP/1.1을 재사용하여 단계 연결 3초/요청 130초, Python requests 3/120초, React 280초, 전체 270초 예산을 사용한다. 상태 조회로 종료 확인 전 슬롯 반환 금지, 불확실 장애 시 보수적으로 잠금을 유지한다.
- 모델 토큰 계산 라이브러리 추가를 피하고 프롬프트 UTF-8 크기의 보수적 상한과 출력 예산을 적용한다. 20건/8,192바이트 업무 제한도 별도로 검사한다. 실제 정확한 모델 토큰 경계·취소 전파는 미검증.
- 2026-12-23 사용자 승인으로 대상 자동 선택을 Spring에 한정했다. 기존 /api/ai/chat 외부 계약 유지. 내부 선택 요청의 target_id/target_kind는 질문에서 검증한 명시 ID만 전달하고, FastAPI 스키마는 허용 대상 종류와 문자열 const를 적용한다. ID 생략 시 속성 자체를 제외하여 임의 ID 생성을 방지한다. 날짜·기간 표현이 없으면 period 속성도 제외한다. 명시 ID의 존재·소유권 및 선택 대상은 기존 읽기 Service에서 검증한다. 최종 실제 Oracle HTTP에서 9개 Action 및 선택·차단 정책을 검증했으며 생성 fixture ID와 16개 테이블 count로 복구를 확인했다. 전체 데이터 해시 및 실제 취소 전파는 별도 한계로 유지한다.

## 5단계 세션 및 CSRF

- Spring Security 인증 관리자/Argon2id, 서버 HttpSessionSecurityContextRepository 및 Spring Security CSRF를 재사용한다. REST 로그인에서 명시적 인증 저장 및 세션 회전, CSRF 토큰 갱신을 적용한다. 로그인과 자격 변경/탈퇴를 직렬화하고 실제 Servlet session binding 해제 시 등록 정보를 정리한다. 실패 제한 키는 만료 기록만 정리하고 상한 도달 시 새 키를 거부한다.
- 로컬 HTTP는 Secure 쿠키를 강제하지 않고 컨테이너의 HTTPS 요청 처리를 사용한다. 실제 운영 HTTPS 검증은 후속 검증으로 남는다. [Spring Security 인증 저장](https://docs.spring.io/spring-security/reference/7.0/servlet/authentication/session-management.html), [CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html), [Spring Boot 세션 쿠키](https://docs.spring.io/spring-boot/reference/web/servlet.html).

## React CRUD 연결 결정

- 반복 CRUD의 공통 목록/상세/폼 흐름을 하나로 구성하고, 실제 DTO 허용 필드를 자원별로 명시했다. API 경로는 기존 Vite proxy와 Axios를 사용하며 인증은 서버 확인 결과에 의존한다. 테스트 fixture는 Node의 표준 HTTP 서버를 사용하여 임시 공개 읽기 응답만 제공하고 실제 인증·Oracle과 구분한다. 신규 외부 라이브러리는 도입하지 않았다.

## 4-16 회원 탈퇴 삭제 경계

- 단일 트랜잭션 안에서 소유권 기준으로 삭제 목록을 확보하고 테이블별 flush를 적용하여 Oracle FK 순서를 보장하도록 구성했다. 동일 테이블의 부모 잠금은 ID 오름차순을 사용하고 관리자 쓰기와 공유하는 보청기·문의 부모를 선잠금한다. 공용 데이터로 이어지는 비정상 참조를 강제로 제거하지 않으며 ORA-02292의 공통 RESOURCE_IN_USE 처리로 전체 삭제 실패를 전달한다. 실제 Oracle rollback 및 경합 대기/거부 검증은 5/5 PASS 결과로 확인했다.

## 4-11~4-15 공개 범위·문의 상태 및 분석 삭제

- 계획서의 관리자 화면 전체 상태 조회 계약에 따라 동일 공개 조회 API에서 서버 확인 ADMIN만 전체 상태를 조회하고 나머지는 PUBLISHED로 제한한다. Notice는 생성일 내림차순에 ID 내림차순 동률 처리, FAQ/회사 소개는 DISPLAY_ORDER·ID 오름차순을 적용한다.
- 문의/답변 쓰기는 Member→Inquiry→Answer(기존 답변 수정·삭제) 순서로 잠그고 상태 전이를 같은 트랜잭션에서 처리한다. 중복은 Inquiry 잠금 후 검사하고 지정 Oracle UNIQUE 위반만 공통 INQUIRY_ALREADY_ANSWERED로 변환한다.
- 분석 삭제는 Member→HearingAid(있는 경우)→Analysis 잠금 후 추천 선삭제·flush를 적용한다. JSON CLOB은 기존 Jackson JSON 객체로 읽으며 사후 원본 기록의 삭제로 분석 스냅샷을 제거하지 않는다. 청력검사에 대한 직접 FK는 없고 현재 원본 생존을 강제하지 않는다. 모델 실행과 중복키 생성은 추후 ML 단계다.

## 4-6~4-10 참조 및 잠금 정책 적용

- 기존 Query Method와 `@Lock(PESSIMISTIC_WRITE)`만 사용하고 JPQL·Native Query·`@Query` 및 신규 의존성을 추가하지 않았다.
- 잠금 순서는 Member→HearingAid/HearingTest→하위 행으로 고정했다. 피드백은 보청기 ID 확인용 read 후 보청기 잠금, 피드백 잠금 순서로 처리한다.
- HearingTestResult 중복은 Service 사전 검사와 Oracle 복합 UNIQUE를 구분하며, 동시 경쟁의 최종 무결성은 DB 제약이 담당한다.
- 상태 정정은 별도 이력 테이블을 추가하지 않고 확정 스키마의 검증 추적 필드를 null/UNVERIFIED로 원자 초기화한다.

## HearingAid 잠금·모드·정렬 결정

- 잠금 순서는 `Member → HearingAid → Product`다. Product 신규 선택·변경 시에만 잠금과 ACTIVE 확인을 수행한다.
- 상품 선택/직접 입력 배타 조건은 PATCH 최종 상태 전체에 적용하고 생략 필드를 서버가 임의 null 처리하지 않는다.
- 중복 보청기와 동일 착용 방향은 허용하며 명시적 Query Method로 정렬한다. JPQL·Native Query·`@Query`는 추가하지 않았다.
- 2026-12-22 최신 운영 승인에 따라 Codex가 승인 범위의 파일 생성·기본 코드·상세 구현·일반 오류 수정·테스트·문서를 기능 단위로 연속 수행한다. Git 작업과 최종 의사결정은 사용자 담당이며 미승인 설계·신규 기술·데이터 손실 위험은 별도 승인 대상이다.

## 1. 목적 및 작성 기준

확정된 결정과 제안을 구분하고 대안 및 선택 근거를 기록한다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

실제 개발 및 검증 과정에서 확인된 기록을 아래에 누적 관리한다.

## 3. 표준 기록 양식

아래 양식을 복사하여 실제 근거가 확인된 항목을 작성한다. 이 양식 자체는 실제 기록이 아니다.

### [기록 제목]

- **결정 ID 및 날짜:**
- **개발 단계:**
- **배경 및 문제:**
- **제약조건:**
- **검토 대안:**
- **대안별 장단점:**
- **선택 및 이유:**
- **승인 상태·근거:**
- **영향 범위:**
- **실제 검증:**
- **후속 과제:**


### 비밀번호 해시 알고리즘 Argon2id 선정 및 적용

- **결정 ID 및 날짜:** DECISION-ARGON2-001 / 2026-12-18
- **개발 단계:** 4-4-2 비밀번호 해시 정책 확정 및 구현
- **배경 및 문제:** 기존 SecurityConfig에서 생성한 DelegatingPasswordEncoder는 기본적으로 BCrypt를 사용한다. BCrypt 직접·간접 사용 금지 정책에 따라 대체 알고리즘 선정이 필요하였다.
- **제약조건:** Java 21, Spring Boot 4.1.2, Spring Security 7.1.2, Oracle 26ai, RAM 16GB 환경을 유지한다. 기존 DB 구조와 MVC 계층을 변경하지 않으며 로컬 LLM 및 머신러닝의 자원 사용도 고려한다.
- **검토 대안:** BCrypt, PBKDF2, Argon2id
- **승인 상태·근거:** 2026-12-18 사용자 최종 승인
- **영향 범위:** 비밀번호 해시 생성 및 검증, 회원가입, 로그인, 비밀번호 변경, 관련 보안·성능 검증
- **실제 검증:** ARGON2-PERF-001, ARGON2-CONFIG-001
- **후속 과제:** 회원 입력 정책 구현, Oracle 저장 검증, 실제 로그인·세션·HTTP 인증 및 통합 성능 검증

#### 1. 알고리즘 비교

| 비교 항목 | BCrypt | PBKDF2 | Argon2id |
|---|---|---|---|
| 주요 특징 | 비용 조절이 가능한 비밀번호 해시 | 반복 연산 기반 키 유도 함수 | 메모리와 연산 비용을 함께 사용하는 비밀번호 해시 |
| 주요 자원 | 연산 비용 중심 | 연산 비용 중심 | 메모리 및 연산 비용 |
| Salt 사용 | 지원 | 지원 | 지원 |
| 비용 조절 | Cost | Iterations | Memory, Iterations, Parallelism |
| 입력 제한 | 일반적으로 72바이트 제한 | 구현 및 정책에 따라 관리 | 애플리케이션 입력 정책으로 관리 |
| 병렬 대입 공격 대응 | 연산 비용 증가 | 반복 연산 비용 증가 | 메모리와 연산 비용 증가 |
| 프로젝트 적용 | 제외 | 대안 검토 | 최종 선정 |

#### 2. BCrypt 제외 이유

- 사용자 승인에 따라 BCrypt 직접·간접 사용을 금지한다.
- DelegatingPasswordEncoder의 기본 BCrypt 사용도 금지 범위에 포함한다.
- 일반적인 BCrypt 구현의 72바이트 입력 제한은 긴 Unicode 비밀번호 정책을 적용할 때 고려해야 하는 제약이다.
- BCrypt 자체가 모든 환경에서 안전하지 않다는 의미는 아니며, 본 프로젝트의 승인 정책과 요구사항에 따라 제외하였다.

#### 3. PBKDF2를 최종 선정하지 않은 이유

PBKDF2는 반복적인 연산을 통해 비밀번호 대입 공격 비용을 증가시키는 검증된 방식이다.

다만 본 프로젝트에서는 연산 비용뿐만 아니라 메모리 비용도 조절할 수 있는 Argon2id의 특성을 활용하고자 하였다.

PBKDF2가 안전하지 않아서 제외한 것이 아니라 프로젝트의 보안 목표와 자원 관리 방향을 고려하여 Argon2id를 선정하였다.

PBKDF2와 Argon2id의 직접적인 성능 비교 실험은 수행하지 않았다.

#### 4. Argon2id 선정 이유

- OWASP Password Storage Cheat Sheet의 권장 알고리즘이다.
- Memory-hard 특성을 통해 공격자가 대량의 비밀번호 후보를 검증할 때 메모리와 연산 비용을 부담하도록 한다.
- Spring Security의 Argon2PasswordEncoder를 이용할 수 있다.
- Salt를 자동 생성하며 해시 결과에 검증에 필요한 설정값과 Salt를 함께 저장할 수 있다.
- 기존 PASSWORD_HASH 컬럼을 변경하지 않고 적용할 수 있다.
- Memory, Iterations, Parallelism을 조절하여 현재 PC 환경에 맞는 설정을 선택할 수 있다.

#### 5. Bouncy Castle 선정

- 의존성: `org.bouncycastle:bcprov-jdk18on:1.87`
- 사용 목적: Spring Security Argon2PasswordEncoder의 Argon2 연산에 필요한 암호 기술 구현 제공
- 기존 Spring Security의 PasswordEncoder 인터페이스를 유지한다.
- 비밀번호 해시 알고리즘을 직접 구현하지 않는다.
- 실제 Gradle 의존성 선택 결과와 Java 21 호환성을 검증하였다.

#### 6. 설정 후보 비교

| 후보 | Memory | Iterations | Parallelism | 선정 결과 |
|---|---:|---:|---:|---|
| A | 19 MiB | 2 | 1 | 최종 선정 |
| B | 47 MiB | 1 | 1 | 미선정 |
| C | 64 MiB | 3 | 4 | 미선정 |

세 후보에 대해 실제 비밀번호 해시 생성, 일치 검증, 불일치 검증 및 동시 실행 성능을 측정하였다.

후보 A는 OWASP 권장 설정 중 하나인 19 MiB, Iterations 2, Parallelism 1을 충족하며 실제 측정에서 가장 낮은 응답 시간과 가장 높은 처리량을 보였다.

후보 B와 C가 안전하지 않다는 의미는 아니다. 설정별 공격 비용은 Memory, Iterations, Parallelism을 종합적으로 고려해야 한다.

#### 7. 최종 확정 설정

| 항목 | 확정값 |
|---|---|
| 알고리즘 | Argon2id |
| 구현 클래스 | Argon2PasswordEncoder |
| Bouncy Castle | 1.87 |
| Salt 길이 | 16 bytes |
| Hash 길이 | 32 bytes |
| Memory | 19,456 KiB (19 MiB) |
| Iterations | 2 |
| Parallelism | 1 |
| Argon2 버전 | 19 (0x13) |
| 저장 형식 | PHC 문자열 |
| 실제 생성 문자열 길이 | 97자 |
| DB 저장 컬럼 | MEMBERS.PASSWORD_HASH |
| 기존 컬럼 규격 | VARCHAR2(255 CHAR) 유지 |

실제 적용 생성자:

```java
new Argon2PasswordEncoder(16, 32, 1, 19456, 2)
```

#### 8. 비밀번호 입력 정책

- 최소 15 Unicode 코드 포인트
- 최대 128 Unicode 코드 포인트
- 영문, 한글, 숫자, 특수문자, 이모지, 공백 허용
- 전체가 공백인 비밀번호 거부
- 앞뒤 공백 유지
- 대소문자 구분
- 자동 trim, 절삭, 대소문자 변환 금지
- Unicode 정규화 미적용
- 특정 문자 종류의 조합 강제 없음
- 비밀번호 확인값은 원본과 정확히 일치해야 함
- 평문 비밀번호 저장 및 로그 출력 금지

위 입력 정책은 사용자 승인 완료 상태이며 실제 MemberService 입력 검증은 후속 단계에서 구현한다.

#### 9. 기존 회원 데이터 확인

실제 개발용 Oracle FREEPDB1의 HEARINGHEALTHCARE 스키마에서 MEMBERS 테이블의 전체 회원 수를 읽기 전용으로 확인하였다.

- 전체 회원: 0건
- 기존 회원 비밀번호 해시 이전 대상: 없음
- 기존 회원 비밀번호 변경: 없음
- DB 구조 변경: 없음
- DML 및 DDL 실행: 없음

해당 결과는 조회 시점의 상태이며 이후 데이터 존재 여부까지 보장하지 않는다.

#### 10. 최종 결정 및 적용 결과

- Argon2id 후보 A 최종 승인 완료
- Bouncy Castle 의존성 추가 완료
- SecurityConfig의 기존 DelegatingPasswordEncoder 교체 완료
- 실제 Argon2id PasswordEncoder Bean 검증 완료
- BCrypt 직접·간접 사용 경로 제거 확인
- 기존 DB 구조 유지
- 별도 Salt 컬럼 추가 없음

실제 회원가입, Oracle 저장, 로그인, 세션, CSRF 및 비밀번호 변경 기능 검증은 후속 단계에서 수행한다.

관련 문서:
- `SECURITY_AND_INTEGRITY.md`
- `PERFORMANCE.md`
- `TEST_RESULTS.md`
- `CODE_ANALYSIS.md`
- `IMPROVEMENTS.md`

### Member DTO와 Service 입력 검증 책임 분리

- **결정일:** 2026-12-21
- **개발 단계:** 4-4-4
- DTO는 JSON 객체, 허용 필드, 필수 필드, null, 문자열 자료형 및 PATCH 필드 존재 여부를 검증한다.
- Service는 login/email/memberName 정규화와 길이·형식, 비밀번호 정책·확인값, 중복, 해시, 실제 변경 여부를 검증한다.
- 비밀번호 DTO는 `JsonInputValidator.string(..., Integer.MAX_VALUE, true, true)`로 문자열 자료형만 확인하여 trim·정규화·절삭 없이 원문을 반환한다.
- 기존 `JsonInputValidator`와 Product DTO 방식을 재사용했으며 신규 검증 라이브러리·정규표현식·공통 추상화를 도입하지 않았다.
- Member PATCH는 허용 필드가 하나뿐이고 빈 요청을 400으로 처리하기로 승인되어 DTO에서 `member_name`을 필수로 요구한다.

### Member 업무 입력 정책과 학습 기술 적용

- **결정일:** 2026-12-22 / 4-4-5
- login ID는 ASCII 영문·숫자·밑줄, 이름은 영문·완성형 한글·호환 자모·U+0020, 이메일 local은 영문·숫자·`.`·`_`·`%`·`+`·`-`만 허용한다.
- 이메일은 전체 RFC 구현이 아니라 사용자 승인 일반 형식이며 domain 점·하이픈 위치를 반복문으로 검증한다.
- Unicode White_Space 25개와 surrogate 쌍을 `charAt()`·반복문·조건문·숫자 비교로 검사하고 신규 라이브러리·정규표현식을 도입하지 않았다.
- 학습 범위를 우선해 `saveAndFlush()`와 `DataIntegrityViolationException`을 사용하지 않았다. Oracle UNIQUE는 무결성을 보호하지만 동시 충돌의 정확한 409 변환은 보장하지 못하는 한계가 남는다.

### Member 비밀번호 변경 HTTP 매핑 보류

- **결정일:** 2026-12-22 / 4-4-6
- 회원가입·본인 조회·이름·이메일 변경만 Controller에 노출한다.
- 비밀번호 변경 후 기존 인증 세션 무효화가 확정 계약이므로 해당 연동 없이 `MemberService.changePassword()`를 HTTP로 먼저 노출하지 않는다.
- 본인 식별은 클라이언트 JSON이 아니라 서버 검증 요청 속성 `verifiedMemberId`를 사용한다.
- 실제 SecurityFilterChain·HttpSession·CSRF 구현 단계에서 비밀번호 매핑과 세션 무효화를 함께 구현·검증한다.

### Member Oracle 트랜잭션·동시성·복구 검증 방식

- **결정일:** 2026-12-22 / 4-4-7
- 일반 검증은 Service의 실제 `@Transactional` commit 후 별도 `REQUIRES_NEW` 트랜잭션에서 재조회한다. 강제 예외 시 생성 행이 없는 것으로 rollback을 확인한다.
- Service 사전 중복 검사는 사용자 오류 응답을 위한 경로이고 Oracle UNIQUE는 경쟁 상황의 최종 무결성 방어로 구분한다.
- 비관적 잠금은 독립 트랜잭션 두 개와 latch를 사용하여 두 번째 요청의 대기와 첫 commit 후 진행을 확인한다.
- 동시 중복 생성은 정확히 한 성공·한 실패·최종 한 행을 완료 기준으로 하며, 실패의 HTTP 409 변환은 실제 HTTP 단계로 남긴다.
- 복구는 전체 삭제가 아니라 실행 prefix fixture만 삭제하고 테스트 전후 기존 회원 ID 집합을 비교한다. IDENTITY 번호 공백은 허용하며 초기화하지 않는다.

### 기능 단위 통합 작업과 오류 문서 갱신 주체 변경

- **결정일:** 2026-12-22
- 개발 작업은 승인된 기능 단위 안에서 구현·검증·관련 Markdown 갱신까지 연속 수행한다. 안전 또는 추가 설계 승인이 필요한 경우에만 중단한다.
- 연관 기능은 필요한 경우 통합 진행하고 불필요한 중간 작업 분리와 이미 완료한 검증 반복을 줄인다.
- `docs/TROUBLESHOOTING.md`는 계속 오류 기록의 단일 관리 기준으로 사용한다.
- ChatGPT가 사실관계와 결과를 검토하고, 사용자 직접 또는 명시적으로 승인된 범위의 Codex 작업으로 오류 문서와 집계를 갱신한다.
- Codex가 직접 반영한 기록을 사용자 직접 작성 성과로 표시하지 않으며, 원본 로그를 확인하지 못한 내용은 전달 출처와 미확인 범위를 명시한다.
- 기존 번호·이력·재검증·보안·무결성 기준과 사용자 직접 Git Add·Commit·Push 원칙은 변경하지 않는다.
