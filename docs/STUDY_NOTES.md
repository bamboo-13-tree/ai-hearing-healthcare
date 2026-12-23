# 학습 내용

## 11단계 배포 학습 대상

- Oracle JDBC ThreadLocal/웹앱 ClassLoader와 외부 컨테이너 종료 또는 hot redeploy의 차이, WARN/SEVERE 로그와 실제 정상 종료·복구 증거의 구분. ERR-084 참조, 사용자 학습 필요.

- Gradle task 입력·출력/dependsOn, generated resources와 WAR의 WEB-INF/classes/static 및 providedRuntime, ServletInitializer와 ROOT Context Path, SPA forward와 API/security matcher, 외부 Tomcat isolated CATALINA_BASE 및 JDBC 로딩, SHA 배포 파일 검증, 합성 데이터 모델 재현/로컬 비밀값 관리. 실제 적용 위치는 CODE_ANALYSIS.md. 학습/복습 및 분석 필요 상태이며 사용자 학습 완료로 처리하지 않는다.

## 9~10단계 학습 대상

- 실제 브라우저 E2E와 HTTP 통합 테스트의 차이, Oracle 독립 트랜잭션 및 UNIQUE 충돌/rollback, 정렬된 행·NULL·길이 기반 SHA-256 무결성, JDBC 읽기 일관성, 응답 타임아웃·Thread.interrupt 및 종료 확인, RAM working set/peak와 GPU VRAM 샘플 차이. 학습 필요/코드 분석 필요. 신규 어노테이션 없음.

## 8단계 학습 대상

- KMeans의 중심·거리·StandardScaler, Silhouette Score의 의미와 검증/테스트 분리, IsolationForest의 분리 경로 및 contamination=auto, Joblib 저장·재로딩/해시, 날짜 및 시간 구간 합집합과 미확인 환경 분모, TransactionTemplate rollback. 실제 구현 위치는 CODE_ANALYSIS.md 8단계 참조. 학습 상태: 학습 필요/코드 분석 필요.

## 7단계 학습 대상

- 사용자 그룹 학습/검증/테스트 분리, One-Hot Encoding과 Pipeline, RandomForestClassifier/LinearRegression, Accuracy/Macro F1/Precision/Recall/Confusion Matrix/MAE/RMSE, 파생 Feature 선택·누출 방지, 모델 score와 의료적 사실의 구분, Joblib 메타데이터/무결성/캐시, SHA-256, 원본 스냅샷 및 별도 저장 트랜잭션. 실제 Oracle 테스트에서 확인한 중복 200/재추론 방지, 추천 저장 예외 주입과 DB rollback, 16개 테이블 count 복구 근거도 분석한다. 실제 코드 위치는 CODE_ANALYSIS.md 참고. 사용자 학습 완료로 처리하지 않는다.

### 대상 선택 보강 학습 대상

- Java Pattern/Matcher를 이용한 질문의 명시 ID 형식 확인, JSON Schema const·additionalProperties 및 동적 필드 구성, 서버 후보 조회의 0/1/복수 분기, 소유권 재검증, 실제 Oracle 통합의 Mockito spy/fixture ID 정리와 count 비교의 검증 범위. 사용자 학습 완료로 처리하지 않는다.

## 6단계 학습 대상

- Ollama JSON Schema format, 구조화 출력과 서버 재검증, JDK HttpClient timeout, FastAPI/Pydantic 요청 모델 및 Python requests, Lock/AtomicBoolean 공통 실행권, timeout과 실제 종료 차이, LLM prompt injection·개인정보 최소화·UTF-8/토큰 예산. 실제 코드 위치는 CODE_ANALYSIS.md 참조. 개발 종료 후 학습/복습 필요.

## 5단계 학습 대상 (개발 완료 후)

- 학습/코드 분석 필요: Spring Security AuthenticationManager, DaoAuthenticationProvider와 Argon2id 연결, SecurityContextRepository, 인증 필터 체인 및 CSRF 헤더, HttpSession ID 회전·만료와 commit 후 세션 폐기, ID/IP 시간 창과 최대 키 제한. 실제 위치 및 학습 대상은 `CODE_ANALYSIS.md`, 신규 어노테이션은 `ANNOTATIONS.md`, 검증 결과는 `TEST_RESULTS.md` 참조. 사용자 학습 완료 여부는 확인하지 않았다.

## 1. 목적 및 작성 기준

학습 상태는 학습 필요, 복습 필요, 코드 분석 필요, 실습 필요, 학습 완료로 구분한다. AI 설명만으로 학습 완료 처리하지 않는다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

실제 개발 및 검증 과정에서 확인된 기록을 아래에 누적 관리한다.

## 3. 표준 기록 양식

아래 양식을 복사하여 실제 근거가 확인된 항목을 작성한다. 이 양식 자체는 실제 기록이 아니다.

### [기록 제목]

- **기술 및 개념:**
- **정의:**
- **사용 목적:**
- **프로젝트 적용 위치:**
- **동작 원리:**
- **코드 예시:**
- **혼동하기 쉬운 개념:**
- **면접 답변(3줄 이내):**
- **학습 상태:**


### 비밀번호 해시(Password Hashing)

- **기술 및 개념:** 비밀번호 해시
- **정의:** 비밀번호를 원본 복원을 목적으로 하지 않는 해시 결과로 변환하여 저장하는 방식
- **사용 목적:** DB 유출 시 평문 비밀번호 노출 방지 및 비밀번호 대입 공격 비용 증가
- **프로젝트 적용 위치:** SecurityConfig, 후속 MemberService, MEMBERS.PASSWORD_HASH
- **동작 원리:** 회원가입 시 비밀번호를 해시하여 저장하고 로그인 시 입력 비밀번호가 저장된 해시와 일치하는지 검증한다.
- **코드 예시:** `passwordEncoder.encode(password)`
- **혼동하기 쉬운 개념:** 암호화는 적절한 키를 이용하여 복호화할 수 있지만 비밀번호 해시는 원본 복원을 목적으로 하지 않는다.
- **면접 답변(3줄 이내):** 비밀번호 해시는 평문 비밀번호를 직접 저장하지 않기 위한 방식입니다. 로그인할 때 입력값을 저장된 해시와 검증하여 비밀번호 일치 여부를 판단합니다.
- **학습 상태:** 복습 필요

### Salt

- **기술 및 개념:** Salt
- **정의:** 비밀번호 해시 생성 시 비밀번호와 함께 사용하는 임의의 데이터
- **사용 목적:** 동일한 비밀번호의 해시가 동일하게 생성되는 것을 방지하고 사전 계산 공격의 재사용 비용을 증가시킨다.
- **프로젝트 적용 위치:** Argon2PasswordEncoder 내부
- **동작 원리:** 비밀번호 해시를 생성할 때 임의의 Salt를 생성하고 해시 연산에 사용한다. 검증에 필요한 Salt는 PHC 문자열에 포함된다.
- **코드 예시:** `passwordEncoder.encode(password)` 호출 시 내부에서 Salt 자동 생성
- **혼동하기 쉬운 개념:** Salt는 비밀키가 아니며 해시와 함께 저장할 수 있다. 별도의 비밀값을 사용하는 Pepper와 구분한다.
- **면접 답변(3줄 이내):** Salt는 비밀번호 해시를 생성할 때 사용하는 임의의 데이터입니다. 동일한 비밀번호라도 다른 해시가 생성되도록 하여 사전 계산 공격의 효율을 낮춥니다.
- **학습 상태:** 학습 필요

### charAt과 UTF-16 검증

- **기술 및 개념:** `charAt()`, UTF-16, surrogate pair
- **정의:** `charAt()`은 문자열의 UTF-16 코드 유닛 하나를 읽는다. 보조 평면 문자는 상위·하위 surrogate 두 개로 표현된다.
- **사용 목적:** MemberService의 문자 범위, 잘못된 surrogate, 코드 포인트 길이 및 Unicode 공백을 승인된 기본 문법으로 검사한다.
- **프로젝트 적용 위치:** `MemberService` 입력 검증 보조 메서드
- **동작 원리:** 반복문에서 상위 surrogate 다음의 하위 surrogate를 확인하고 정상 쌍은 인덱스를 한 번 더 이동해 한 코드 포인트로 센다.
- **코드 예시:** `char current = value.charAt(index);`
- **혼동하기 쉬운 개념:** UTF-16 코드 유닛 수와 Unicode 코드 포인트 수는 이모지에서 다르며, 전체 공백 검증은 문자열 정규화가 아니다.
- **면접 답변(3줄 이내):** charAt은 UTF-16 코드 유닛을 읽습니다. 서로게이트 쌍을 직접 확인해 잘못된 Unicode를 거부하고 정상 쌍은 하나의 코드 포인트로 계산했습니다.
- **학습 상태:** 학습 필요

### Unicode White_Space 25개

- **기술 및 개념:** Unicode White_Space 속성
- **정의:** U+0009~000D, 0020, 0085, 00A0, 1680, 2000~200A, 2028, 2029, 202F, 205F, 3000의 25개 공백이다.
- **사용 목적:** 일반 공백뿐 아니라 NBSP·전각 공백 등만으로 구성된 비밀번호도 거부한다.
- **프로젝트 적용 위치:** `MemberService.isApprovedWhitespace()`
- **동작 원리:** 각 UTF-16 코드 유닛을 승인 코드값 범위와 비교하며 문자열 전체가 공백일 때만 거부한다.
- **코드 예시:** `value >= 0x0009 && value <= 0x000D`
- **혼동하기 쉬운 개념:** 정상 비밀번호 안의 공백은 허용하며 삭제하거나 정규화하지 않는다.
- **면접 답변(3줄 이내):** 승인된 Unicode 공백 25개를 직접 비교해 전체 공백 비밀번호를 거부했습니다. 정상 비밀번호의 공백은 원문 그대로 Argon2id에 전달합니다.
- **학습 상태:** 학습 필요

### DTO의 fromJson과 필수 필드 검증

- **기술 및 개념:** `final` DTO, 생성자, Getter, static `fromJson()`, `ALLOWED_FIELDS`, `JsonNode`
- **정의:** DTO는 계층 사이의 데이터를 전달하며 `fromJson()`은 외부 JSON 구조를 검사하여 DTO 객체를 생성하는 정적 팩토리 메서드이다.
- **사용 목적:** 허용되지 않은 필드, 누락, null, 잘못된 자료형을 업무 로직 진입 전에 구분한다.
- **프로젝트 적용 위치:** Member 요청 DTO 4개
- **동작 원리:** JSON 객체와 허용 필드를 확인하고 각 필드를 검증한 뒤 final 필드를 생성자에서 한 번 설정한다. Getter는 저장된 값을 반환한다.
- **코드 예시:** `JsonInputValidator.field(object, "email", true, false)`
- **혼동하기 쉬운 개념:** 필드 생략은 노드가 없고, 명시적 null은 필드는 존재하지만 값이 null이다. 두 경우 모두 필수 필드에서는 거부되지만 PATCH 정책에 따라 의미가 달라질 수 있다.
- **면접 답변(3줄 이내):** fromJson 메서드에서 JSON 객체와 허용 필드, 필수값 및 자료형을 검증합니다. DTO는 구조 검증을 담당하고 중복·해시·트랜잭션 같은 업무 검증은 Service가 담당합니다.
- **학습 상태:** 학습 필요

### 비밀번호 원본 보존과 DTO 책임

- **기술 및 개념:** 비밀번호 문자열 원본 보존
- **정의:** 입력된 비밀번호에 trim, 대소문자 변환, 정규화 또는 절삭을 적용하지 않고 그대로 전달하는 정책이다.
- **사용 목적:** 사용자 입력과 PasswordEncoder가 처리하는 값이 달라지는 문제를 막는다.
- **프로젝트 적용 위치:** `MemberCreateRequest`, `MemberPasswordPatchRequest`
- **동작 원리:** `JsonInputValidator.string()`의 반환값을 변경 없이 final 필드에 저장한다.
- **코드 예시:** `JsonInputValidator.string(value, Integer.MAX_VALUE, true, true)`
- **혼동하기 쉬운 개념:** DTO 원본 보존은 비밀번호 길이·전체 공백·확인값 일치 검증의 완료를 의미하지 않는다.
- **면접 답변(3줄 이내):** 비밀번호는 공백과 Unicode 표현까지 원본 그대로 보존합니다. DTO는 문자열 자료형을 확인하고, 길이와 일치 여부 같은 업무 정책은 Service에서 검증합니다.
- **학습 상태:** 학습 필요

### Rainbow Table

- **기술 및 개념:** Rainbow Table
- **정의:** 가능한 입력값과 해시의 관계를 사전에 계산하여 해시로부터 비밀번호 후보를 찾는 데 사용하는 자료구조 및 공격 기법
- **사용 목적:** 공격자가 반복적인 해시 계산 비용을 줄이는 원리를 이해하고 Salt의 필요성을 학습한다.
- **프로젝트 적용 위치:** Argon2id 및 자동 Salt 적용의 보안 선정 근거
- **동작 원리:** 미리 계산한 정보를 이용하여 대상 해시에 대응하는 입력 후보를 탐색한다. 서로 다른 Salt를 사용하면 사전 계산 결과를 여러 회원에게 그대로 재사용하기 어려워진다.
- **코드 예시:** 동일한 테스트 비밀번호를 두 번 encode한 후 서로 다른 해시가 생성되는지 확인한다.
- **혼동하기 쉬운 개념:** Rainbow Table은 모든 비밀번호 공격을 의미하지 않는다. Brute Force 및 Dictionary Attack과 구분한다.
- **면접 답변(3줄 이내):** Rainbow Table은 사전에 계산한 해시 관련 정보를 활용하는 공격 기법입니다. Salt를 사용하면 동일한 비밀번호라도 다른 해시가 생성되어 사전 계산 결과의 재사용을 어렵게 합니다.
- **학습 상태:** 학습 필요

### BCrypt

- **기술 및 개념:** BCrypt
- **정의:** Salt와 조절 가능한 연산 비용을 사용하는 비밀번호 해시 알고리즘
- **사용 목적:** 비밀번호 저장 시 대입 공격에 필요한 연산 비용 증가
- **프로젝트 적용 위치:** 기존 SecurityConfig의 DelegatingPasswordEncoder 기본 알고리즘이었으나 현재 제외
- **동작 원리:** Cost 설정에 따라 해시 생성 및 검증에 필요한 연산 비용을 증가시킨다.
- **코드 예시:** 기존 설정인 `PasswordEncoderFactories.createDelegatingPasswordEncoder()`는 기본 BCrypt 사용 경로를 포함하였다. 현재 프로젝트에서는 사용하지 않는다.
- **혼동하기 쉬운 개념:** BCrypt는 일반적인 빠른 SHA-256 해시와 달리 비밀번호 저장을 위해 계산 비용을 조절하는 알고리즘이다.
- **면접 답변(3줄 이내):** BCrypt는 Salt와 비용 설정을 이용하는 비밀번호 해시 알고리즘입니다. 본 프로젝트에서는 승인된 BCrypt 제외 정책에 따라 Argon2id로 교체하였습니다.
- **학습 상태:** 복습 필요

### PBKDF2

- **기술 및 개념:** Password-Based Key Derivation Function 2
- **정의:** 비밀번호, Salt 및 반복 횟수를 이용하여 키 또는 비밀번호 검증에 사용할 결과를 생성하는 키 유도 함수
- **사용 목적:** 반복 연산을 통해 비밀번호 대입 공격 비용 증가
- **프로젝트 적용 위치:** 비밀번호 해시 대체 알고리즘 비교 대상
- **동작 원리:** HMAC 등의 의사난수 함수를 반복적으로 적용하여 결과를 생성한다.
- **코드 예시:** 실제 운영 코드에 적용하지 않았으며 알고리즘 비교 대상으로만 검토하였다.
- **혼동하기 쉬운 개념:** PBKDF2는 주로 반복 연산 비용을 조절하고 Argon2id는 메모리 비용도 명시적으로 조절한다.
- **면접 답변(3줄 이내):** PBKDF2는 비밀번호와 Salt를 이용하여 반복적인 연산을 수행하는 키 유도 함수입니다. 본 프로젝트에서는 메모리 비용까지 조절할 수 있는 Argon2id를 선택하였습니다.
- **학습 상태:** 학습 필요

### Argon2id

- **기술 및 개념:** Argon2id
- **정의:** Argon2i와 Argon2d의 특성을 결합한 메모리 비용 조절형 비밀번호 해시 및 키 유도 알고리즘
- **사용 목적:** 비밀번호 대입 공격에 필요한 메모리와 연산 비용 증가
- **프로젝트 적용 위치:** SecurityConfig의 PasswordEncoder Bean
- **동작 원리:** 비밀번호, Salt, Memory, Iterations, Parallelism 등의 설정을 이용하여 해시를 생성한다.
- **코드 예시:** `new Argon2PasswordEncoder(16, 32, 1, 19456, 2)`
- **혼동하기 쉬운 개념:** Argon2id는 비밀번호를 복호화하기 위한 암호화 알고리즘이 아니다.
- **면접 답변(3줄 이내):** Argon2id는 메모리와 연산 비용을 함께 사용하는 비밀번호 해시 알고리즘입니다. 프로젝트에서는 보안 권장 기준과 실제 성능 측정 결과를 고려하여 적용하였습니다.
- **학습 상태:** 학습 필요

### Memory-hard

- **기술 및 개념:** Memory-hard
- **정의:** 연산을 수행하는 데 상당한 메모리 자원이 필요하도록 설계된 특성
- **사용 목적:** 공격자가 GPU 등으로 대량의 비밀번호 후보를 동시에 검증할 때 메모리 비용도 부담하도록 한다.
- **프로젝트 적용 위치:** Argon2id Memory 설정
- **동작 원리:** 해시 계산 과정에서 설정된 메모리 비용에 따른 메모리 작업을 수행한다.
- **코드 예시:** Argon2PasswordEncoder의 Memory 인자 `19456`
- **혼동하기 쉬운 개념:** Memory-hard는 GPU 공격을 완전히 방지한다는 의미가 아니다. 공격에 필요한 자원 비용을 높이는 특성이다.
- **면접 답변(3줄 이내):** Memory-hard는 계산에 메모리 자원도 필요하도록 하는 특성입니다. 대량 병렬 공격 시 연산 장치뿐만 아니라 메모리 비용도 증가시킵니다.
- **학습 상태:** 학습 필요

### Argon2id 설정값

- **기술 및 개념:** Salt Length, Hash Length, Parallelism, Memory, Iterations
- **정의:** Argon2id의 Salt·결과 길이와 계산 비용을 결정하는 설정값
- **사용 목적:** 비밀번호 해시의 보안성과 서버 자원 사용량 조절
- **프로젝트 적용 위치:** SecurityConfig
- **동작 원리:** 설정된 메모리 비용, 반복 횟수 및 병렬성에 따라 해시 계산을 수행한다.
- **코드 예시:** `new Argon2PasswordEncoder(16, 32, 1, 19456, 2)`
- **혼동하기 쉬운 개념:** Hash 길이와 전체 저장 문자열 길이는 다르며 Parallelism은 동시 로그인 사용자 수와 동일하지 않다.
- **면접 답변(3줄 이내):** Argon2id는 Memory, Iterations, Parallelism을 조절할 수 있습니다. 실제 프로젝트에서는 세 후보의 성능을 측정하고 현재 환경에 적합한 설정을 선택하였습니다.
- **학습 상태:** 코드 분석 필요

| 생성자 인자 | 적용값 | 의미 |
|---|---:|---|
| saltLength | 16 | Salt 길이(bytes) |
| hashLength | 32 | Hash 길이(bytes) |
| parallelism | 1 | 알고리즘 내부 병렬성 설정 |
| memory | 19456 | 메모리 비용(KiB) |
| iterations | 2 | 반복 횟수 |

### Bouncy Castle

- **기술 및 개념:** Bouncy Castle
- **정의:** Java 등에서 암호화, 해시, 전자서명 및 관련 암호 기술 구현을 제공하는 오픈소스 라이브러리
- **사용 목적:** 검증된 암호 기술 구현을 활용하고 직접 알고리즘을 구현하는 위험을 줄인다.
- **프로젝트 적용 위치:** build.gradle, Spring Security Argon2PasswordEncoder 내부
- **동작 원리:** Spring Security의 Argon2PasswordEncoder가 Bouncy Castle의 Argon2 구현을 이용하여 해시를 계산한다.
- **코드 예시:** `org.bouncycastle:bcprov-jdk18on:1.87`
- **혼동하기 쉬운 개념:** Bouncy Castle은 비밀번호 해시 알고리즘 자체의 이름이 아니며 Argon2id 등의 암호 기술 구현을 제공하는 라이브러리이다.
- **면접 답변(3줄 이내):** Bouncy Castle은 암호 기술 구현을 제공하는 오픈소스 라이브러리입니다. Spring Security에서 Argon2id를 사용하기 위해 필요한 의존성으로 추가하였습니다.
- **학습 상태:** 학습 필요

### OWASP

- **기술 및 개념:** Open Worldwide Application Security Project
- **정의:** 애플리케이션 보안 향상을 위한 자료와 프로젝트를 제공하는 비영리 오픈 커뮤니티
- **사용 목적:** 비밀번호 저장 및 웹 애플리케이션 보안 정책 선정의 근거 확보
- **프로젝트 적용 위치:** Argon2id 알고리즘 및 설정값 선정 과정
- **동작 원리:** 보안 취약점, 권장 대응 방법, 개발 가이드 등을 제공한다.
- **코드 예시:** 직접 실행하는 라이브러리가 아니므로 해당 없음
- **혼동하기 쉬운 개념:** OWASP 권장사항을 적용했다는 사실만으로 전체 애플리케이션의 보안성이 보장되는 것은 아니다.
- **면접 답변(3줄 이내):** OWASP는 애플리케이션 보안 관련 지침을 제공하는 오픈 커뮤니티입니다. 비밀번호 해시 알고리즘과 최소 권장 설정을 선정하는 근거로 활용하였습니다.
- **학습 상태:** 학습 필요

### PasswordEncoder

- **기술 및 개념:** Spring Security PasswordEncoder
- **정의:** 비밀번호 해시 생성 및 일치 검증 기능을 정의하는 인터페이스
- **사용 목적:** 비밀번호 저장 및 검증 로직에서 구체적인 해시 알고리즘의 구현을 분리한다.
- **프로젝트 적용 위치:** SecurityConfig, 후속 MemberService 및 인증 처리
- **동작 원리:** encode()로 해시를 생성하고 matches()로 입력 비밀번호와 저장된 해시를 비교한다.
- **코드 예시:** `passwordEncoder.matches(rawPassword, encodedPassword)`
- **혼동하기 쉬운 개념:** matches()는 저장된 해시를 복호화하는 메서드가 아니다.
- **면접 답변(3줄 이내):** PasswordEncoder는 Spring Security의 비밀번호 해시 및 검증 인터페이스입니다. 프로젝트에서는 Argon2PasswordEncoder를 구현체로 등록하여 사용합니다.
- **학습 상태:** 코드 분석 필요

### PHC 문자열 형식

- **기술 및 개념:** Password Hashing Competition 문자열 형식
- **정의:** 알고리즘, 버전, 설정값, Salt 및 Hash 등을 하나의 문자열로 표현하는 형식
- **사용 목적:** 저장된 해시를 검증하는 데 필요한 정보를 함께 관리한다.
- **프로젝트 적용 위치:** MEMBERS.PASSWORD_HASH
- **동작 원리:** 저장 문자열에서 알고리즘과 설정값, Salt 및 Hash를 확인하여 입력 비밀번호 검증에 사용한다.
- **코드 예시:** `$argon2id$v=19$m=19456,t=2,p=1$<salt>$<hash>`
- **혼동하기 쉬운 개념:** 전체 PHC 문자열은 순수 Hash 결과만을 의미하지 않는다.
- **면접 답변(3줄 이내):** PHC 문자열에는 해시뿐만 아니라 알고리즘과 설정값, Salt가 함께 포함됩니다. 따라서 본 프로젝트에서는 별도 Salt 컬럼을 추가하지 않았습니다.
- **학습 상태:** 학습 필요

### Unicode 코드 포인트

- **기술 및 개념:** Unicode Code Point
- **정의:** Unicode에서 문자에 부여하는 코드값
- **사용 목적:** 한글과 이모지 등을 포함한 비밀번호 길이 정책을 일관되게 검증한다.
- **프로젝트 적용 위치:** 후속 MemberService 비밀번호 입력 검증
- **동작 원리:** Java String.length()는 UTF-16 코드 유닛 수를 반환하며 codePointCount()는 Unicode 코드 포인트 수를 계산한다.
- **코드 예시:** `password.codePointCount(0, password.length())`
- **혼동하기 쉬운 개념:** 코드 포인트 수, UTF-16 코드 유닛 수, UTF-8 바이트 수, 사용자가 인식하는 문자 수는 서로 다를 수 있다.
- **면접 답변(3줄 이내):** Java String.length()는 UTF-16 코드 유닛 수를 반환합니다. 이모지 등을 고려한 비밀번호 길이 검증을 위해 Unicode 코드 포인트 수를 사용하도록 정책을 정하였습니다.
- **학습 상태:** 학습 필요

### Unicode 정규화

- **기술 및 개념:** Unicode Normalization
- **정의:** Unicode 문자열을 정해진 정규화 형식으로 변환하는 과정
- **사용 목적:** 서로 다른 내부 표현을 가진 문자열의 비교 및 처리 기준을 이해한다.
- **프로젝트 적용 위치:** 비밀번호 입력 정책 검토
- **동작 원리:** 정규화 형식에 따라 문자열의 구성 또는 분해 표현을 변환할 수 있다.
- **코드 예시:** 본 프로젝트 비밀번호에는 정규화 변환을 적용하지 않는다.
- **혼동하기 쉬운 개념:** 화면에서 동일하게 보이는 문자열이 반드시 동일한 Unicode 코드 포인트 배열을 가지는 것은 아니다.
- **면접 답변(3줄 이내):** Unicode 정규화는 문자열의 내부 표현을 일정한 형식으로 변환하는 과정입니다. 본 프로젝트에서는 승인된 정책에 따라 비밀번호 원본을 유지하며 정규화를 적용하지 않습니다.
- **학습 상태:** 학습 필요

### 성능 측정 지표

- **기술 및 개념:** 평균, 중앙값, p95, p99, 처리량, JVM Heap, GC
- **정의:** 실행 시간 분포와 자원 사용량을 평가하기 위한 지표
- **사용 목적:** 평균값만으로 판단하기 어려운 지연 및 동시 실행 성능을 분석한다.
- **프로젝트 적용 위치:** Argon2PasswordEncoderPerformanceTests
- **동작 원리:** 반복 실행 시간을 측정하고 백분위수, 처리량 및 JVM 관련 지표를 계산한다.
- **코드 예시:** `System.nanoTime()`을 이용한 경과 시간 측정
- **혼동하기 쉬운 개념:** 단독 연산 시간과 HTTP 응답 시간, committed heap과 실제 프로세스 메모리 사용량을 구분한다.
- **면접 답변(3줄 이내):** 평균뿐만 아니라 p95와 p99를 측정하여 느린 요청의 지연도 확인하였습니다. 처리량과 GC 관련 지표를 함께 비교하여 현재 개발환경에 적합한 설정을 선정하였습니다.
- **학습 상태:** 학습 필요
