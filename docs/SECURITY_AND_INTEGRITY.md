# 보안 및 데이터 무결성

## 11단계 배포 보안

- UI 및 해시 정적 bundle GET/HEAD만 허용하고 기존 인증·CSRF/API 역할 제어 유지. MockMvc 실제 UI forwarding 5개 및 미등록 API/경로 401·미존재 asset 404, 결합 회귀 37/37 PASS. WAR에는 환경변수 기반 설정·정적 리소스 및 실행 코드가 포함되며 실제 비밀번호·학습 모델/테스트 fixture·로그 제외. 외부 Tomcat 테스트 isolated ROOT 및 loopback, 실제 외부 Tomcat ROOT.war 테스트 1/1 PASS: 보호 스키마/PDB/동결 구조, CSRF 누락 403·비인증 401·일반 회원 관리자 쓰기 403, 세션 ID 회전/HttpOnly, 로그아웃/탈퇴 무효화, fixture 로그인 미존재 및 16개 count/hash 동일. 브라우저 페이지/정적 자산 제공 유지. 실제 HTTPS 공개 운영 및 동일 JVM hot redeploy는 NOT TESTED.

## 9~10단계 최종 안전성 확인 준비

- 기존 Oracle 인증/소유권/CSRF/세션 ID 회전·만료·무효화/Argon2id 검증 근거 유지. 단일 AI·ML 실행권, 모델 캐시 1개, 교육용 모델/CSV 7종 SHA 재확인. 실제 localhost HTTP 연결 거부·응답 지연·Thread.interrupt 시험에서 알려진 완료 시 슬롯 반환 가능, 종료 미확인시 보수적인 잠금 유지 확인. 실제 HTTPS Secure 동작은 기존 코드 검토로 확인하고 HTTPS 배포 실행은 NOT TESTED.
- 신규 실제 Oracle final 검증은 DML 전 대상 사용자·현재 스키마·PDB 및 구조 검증, 고정 16개 테이블 PK 정렬의 읽기 전용 JDBC 스냅샷을 사용한다. 숫자·시각·문자열/CLOB 값에 UTF-8 길이 정보와 NULL 표식을 포함해 SHA-256 비교하고 실제 값·비밀번호 해시는 출력하지 않는다. 제약 충돌의 실제 ORA-00001 및 rollback, 생성 ID와 기존 전체 데이터 해시 복구 assertion 준비 완료; 실제 최종 Oracle 1/1 PASS로 검증 완료. 동결 스키마·각 UNIQUE 제약명의 ORA-00001, 중간 nonempty 16개 해시/행 수와 최종 16개 해시/행 수 동일 확인. AI 실행 중 429, 타 소유 404, 일반 회원 관리자 상품 등록 403, 기존 세션 401 (비밀번호 변경 및 탈퇴) 및 브라우저 사용자/관리자 분리 PASS. 초기 전체 데이터 0행·최종 0행, fixture ID 51개 미존재·로그인 3개 미존재. 실제 HTTPS 및 운영 Ollama 강제 취소/재시작은 NOT TESTED.

## 8단계 비지도학습 보안 및 무결성

- 기존 USER 인증·CSRF·서버 회원 ID 및 소유 Service 사용, 다른 회원 기록을 모델 입력으로 전달하지 않는다. FastAPI에는 파생 수치만 전달. 실제 모델·CSV 해시 및 Feature/버전 검증, AI·ML 공유 실행권/단일 캐시, 민감 원본 로그 없음. Java/Python 비DB 및 실제 브라우저 fixture PASS. 실제 Oracle USER/CURRENT_SCHEMA=HEARINGHEALTHCARE_TEST, CON_NAME=FREEPDB1, 미인증/권한/CSRF/타 회원 차단, 실제 신규 저장 rollback 및 16개 테이블 전후 count 일치와 생성 fixture 44개 미존재 PASS. AI 실행 중 ML 429, 3종 비지도학습 분석의 추천 미생성 및 동일 키 기존 결과 반환 PASS. 전체 해시 미검증. 스키마 유지.

## 7단계 지도학습

- USER 세션/CSRF, 본인 원본 ID·Service 조회, strict Feature 및 Python 결과 버전/필드/범위 검증. 교육용 모델 flag, 입력 데이터 출처 및 모델 버전 저장. 교육용 결과는 의료적 판단이나 자동 기기 제어가 아니다.
- Python에 회원 ID·개인정보·원본 레코드·비밀번호를 보내지 않는다. 합성 CSV만 학습. 모델 경로·SHA-256·라이브러리/스키마 버전과 Feature 순서 검사. DB 쓰기 없이 추론 수행 후 Member 및 대상 잠금/스냅샷 재검증. 분석/추천 원자 저장, 기존 분석 중복 반환. 실제 Oracle 4종 저장, 동일 키 200/재추론 미호출, 추천 saveAndFlush 강제 예외 이후 전체 rollback, 생성 ID/16개 테이블 count 복구 PASS. 이번 실행에서 Oracle UNIQUE 제약 위반 자체를 별도 강제하지 않았다.
- 실제 FastAPI AI 추론 중 ML 503 ML_BUSY, 종료 후 ML 200; Java 모의 공유 실행권 및 Python 단일 캐시 검증 PASS. AI 분석/추천 답변에 교육용 경고 추가. 최종 실제 AI 분석·추천 Service 호출 및 한국어 응답 200, AI 실행 중 동시 ML HTTP 429 PASS. 외부 인증/권한/CSRF·타 회원 404 검증 PASS.

### 대상 선택 보강

- 명시 ID는 질문의 ID와 모델 값을 대조하고 서버 소유권 조회를 통과해야 한다. 후보 목록은 Spring 내부에 머물며 0/1/복수 분기 후 실제 하위 Service도 소유권을 재검증한다. 타 회원 또는 존재하지 않는 명시 ID는 후보 조회로 대체하지 않는다. 선택 스키마에는 서버 확인한 질문 ID 외 ID 값을 생성할 수 없도록 제한했다.

## 6단계 AI Agent

- 검증된 세션의 USER 역할과 verifiedMemberId만 사용한다. LLM이 제안한 member_id나 role은 허용 파라미터에 없으며, Service 실제 ROLE/소유권을 재검증한다. 9개 읽기 Action만 dispatch하므로 SQL, AI DML, Python Oracle 접속 및 역호출이 없다.
- 외부 모델 응답의 request_id, 객체 구조, 단일 Action, 키/자료형/범위/기간과 답변 길이·한국어 최소 형식을 검증한다. 개인정보 및 자유서술 메모/자격정보/내부 입력 스냅샷은 LLM 업무 데이터에서 제외하고 명시된 필드만 제공한다.
- 공통 실행권은 동시 1개, 추가 429, 내부 상태 UNKNOWN 시 안전한 실제 종료를 확인하기 전 추가 실행을 차단한다. 상태를 확인하지 못한 장애는 Spring/FastAPI/Ollama 실제 종료 확인 후 재기동하여 복구한다. 자동 재시도 없음.
- 실제 Ollama 삭제 요청 차단/동시 429 확인, Spring Security mock 및 Action 검증 성공. 최종 실제 Oracle HTTP에서 USER/ADMIN/미인증/CSRF/잘못된 ID 차단, 명시·생략 ID 소유권, SQL 삭제 요청 차단 및 생성 fixture 17개 정리와 16개 테이블 전후 행 수 동일 PASS. 실제 강제 장애 취소 경로 및 전체 데이터 해시는 미검증.

## 5단계 인증·세션 보안

- `WebSecurityConfig`의 Spring AuthenticationManager/DaoAuthenticationProvider는 기존 Argon2id Bean과 CustomUserDetailsService를 연결한다. 서버 SecurityContextRepository에는 Long 회원 ID와 서버 역할만 저장하며 비밀번호/해시는 제외한다. VerifiedMemberFilter가 등록 세션 및 실제 Member 존재/ROLE을 확인해 verifiedMemberId를 설정한다.
- 서버의 HttpSession 기반 CSRF 토큰 및 Spring XOR 요청 처리기를 사용하고 헤더로만 전달한다. 로그인 시 세션 ID 회전/CSRF 갱신, 로그아웃 시 세션과 쿠키 제거, 비밀번호 변경 및 탈퇴는 실제 Service commit 이후 모든 등록 세션 폐기를 적용한다. 실패 시 세션을 유지한다.
- ID/IP 슬라이딩 15분 실패 제한과 각각 5,000키 상한(새 키가 상한을 초과하면 429)을 사용한다. 실제 IP는 서블릿 remoteAddr에서 확인하며 임의 전달 헤더를 신뢰하지 않는다. 로그인/비밀번호 변경/탈퇴를 직렬화한다.
- 쿠키 추적만 허용하며 30분 비활성 만료·HttpOnly·SameSite=Lax를 구성했다. 실제 테스트 전용 Oracle HTTP에서 ID 회전, HttpOnly·SameSite=Lax, 1800초 설정, 축소한 fixture 세션의 컨테이너 만료 및 로그아웃 PASS. 로컬 Tomcat의 ApplicationSessionCookieConfig.createSessionCookie가 보안 요청 또는 설정에 따라 Secure를 지정하는 분기를 확인했다. 실제 HTTPS 배포 확인은 NOT TESTED다.
- Oracle HTTP 3/3 PASS로 권한 및 타 회원 소유권, CSRF, 비밀번호 변경/탈퇴 후 다중 세션 폐기, 로그인 경쟁 및 기존 비밀번호 거부, 관리자 상품 전체 조회와 실제 CRUD·참조 보호를 확인했다. 전체 16개 테이블 전후 행 수 일치 및 생성 fixture 미존재 assertion PASS. 전체 기존 데이터 해시는 NOT TESTED다.

## React CRUD 연결

- 서버 응답의 authenticated 및 USER/ADMIN 역할에 따라 보호 화면과 관리 메뉴를 표시한다. 임의 회원 ID나 역할을 인증 요청에 전달하지 않고 비밀번호 및 토큰을 영구 브라우저 저장소에 저장하지 않는다. 인증 서버의 실제 세션/CSRF 및 권한 판단은 5단계 연동 검증 대상이다.
- 클라이언트는 외부 ID를 문자열로 보존하고 변경된 PATCH 필드만 전송한다. 조회용 공개 fixture는 테스트 폴더에만 존재하며 인증 세션·DB 연결·쓰기 기능이 없다. 이번 작업에서 Oracle 데이터와 구조를 변경하지 않았다.

## 4-16 회원 탈퇴

- MemberService.withdraw의 단일 `@Transactional`로 실제 Member 역할을 검사하고 Member → HearingAid → ML 분석 → HearingTest → Inquiry 및 답변 잠금을 적용한다. 동일 종류의 부모 ID는 오름차순 잠금한다. 관리자 상태 정정 및 문의 답변의 별도 작성자 잠금과도 해당 부모 행을 공유한다.
- 삭제 대상은 본인의 분석, 보청기, 검사, 문의 및 하위 참조로 한정하고 추천의 분석/기기/설정 관계를 대조한다. 각 테이블 deleteAll(선별 목록)과 flush로 선언된 삭제 순서를 적용한다. 외부 FK 충돌(ORA-02292)은 RESOURCE_IN_USE로 변환되어 전체 transaction 실패를 유도한다. 사용자 실제 Oracle 5/5 PASS로 독립 commit/rollback, 외부 FK 충돌, 동시성, 타 회원 및 공용 fixture 보존, 생성 ID 정리와 전체 16개 테이블 전후 행 수 일치를 확인했다. 전체 기존 행 값/해시 동일성은 NOT TESTED다.
- 기존 Argon2id 설정과 비밀번호 변경 정책을 유지한다. 탈퇴 HTTP에는 별도 비밀번호 입력 계약이 없다. 실제 인증·세션 무효화·CSRF는 5단계 대상이다.

## 4-11~4-15 적용 상태

- `verifiedMemberId`와 실제 Member ROLE로 ADMIN 쓰기, USER 본인 문의/분석/추천 범위를 검증한다. HIDDEN은 공개·USER 조회에서 제외하고 답변 작성자 ID는 ADMIN에게만 값으로 제공한다.
- 문의 부모 잠금·UNIQUE 및 상태 전이, 분석과 추천의 소유권/기기/설정 참조 일치 및 추천 선삭제를 구현했다. 비DB 권한·예외·저장 호출 금지 및 HTTP 오류 계약 PASS. 사용자 실제 Oracle 7/7 PASS로 단일 답변 UNIQUE, 동시 등록 및 변경 경쟁, 실제 자식 DML 후 부분 실패 rollback, 분석 삭제 경쟁, 대상 10개 테이블 행 수 및 fixture 복구를 확인했다. 전체 기존 행 값/해시 동일성은 NOT TESTED다.

## 4-6~4-10 적용 상태

- 클라이언트의 member_id·role을 받지 않고 `verifiedMemberId`와 실제 Member 역할·소유권을 재검증한다.
- 쓰기 작업은 Member→HearingAid/HearingTest→하위 행 순서의 비관적 잠금을 사용한다. UserFeedback 수정·삭제도 보청기를 먼저 잠근 뒤 피드백을 잠근다.
- 사용 시간 겹침, 설정/사용/피드백의 동일 보청기 참조, 청력검사 결과 UNIQUE와 상태 검증 추적값을 Service와 Oracle 제약으로 보호한다.
- 사용자 후속 Oracle 실행 3/3 PASS로 USER/CURRENT_SCHEMA=`HEARINGHEALTHCARE_TEST`, CON_NAME=`FREEPDB1`, rollback 및 독립 트랜잭션의 사용 기록 중복 차단, 지정 복합 UNIQUE 위반을 실제 검증했다. 개발용 Oracle 접속·DML은 이번 작업 범위에 포함되지 않았다.
- 기존 3개와 신규 보강 4개 모두 각 테스트 전후 대상 8개 테이블 행 수 일치 및 생성 fixture 미존재 assertion PASS. 추가로 참조 중 설정 변경 차단, 미확인 상태 USER 수정, 타 기기 설정·사용 참조 거부, 단독 결과 삭제 commit, 실제 자식 삭제 후 부모 Repository 실패를 주입한 rollback 복구, 보청기 삭제 commit 후 하위 등록 거부를 확인했다. Service 보강의 미인증·ROLE·타 회원·잘못된 참조 차단도 PASS다. 기존 전체 행 값 또는 해시 동일성 비교, 실제 인증된 HTTP·세션·CSRF는 NOT TESTED로 유지한다.

## HearingAid CRUD 적용 상태

- Controller는 `verifiedMemberId`만 전달하고 Service는 실제 Member·USER·본인 소유권을 재검증한다.
- 쓰기는 Member·HearingAid·Product 고정 잠금 순서와 최종 모드 검증을 사용한다.
- 하위 참조 6종 사전 검사로 삭제를 제한하며 Cascade·자동 삭제는 추가하지 않았다.
- mock 검증과 실제 Oracle lock 대기·Product 비활성화/삭제 경쟁·rollback·fixture ID 정리가 PASS했다. 전체 데이터 해시 동일성은 검증하지 않았다.

## 1. 목적 및 작성 기준

승인된 인증·권한·입력 검증·DB 계약을 기준으로 실제 구현 및 검증을 기록한다. 민감정보는 기록하지 않는다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

실제 개발 및 검증 과정에서 확인된 기록을 아래에 누적 관리한다.

## 3. 표준 기록 양식

아래 양식을 복사하여 실제 근거가 확인된 항목을 작성한다. 이 양식 자체는 실제 기록이 아니다.

### [기록 제목]

- **기록 ID 및 날짜:**
- **보안·무결성 대상:**
- **승인 기준:**
- **위험 및 검증 목적:**
- **구현 위치:**
- **검증 방식 및 증거:**
- **실제 결과·상태:**
- **미해결 위험:**
- **개선 제안 및 승인 여부:**
- **관련 테스트·결정 참조:**


### Argon2id 기반 비밀번호 저장 및 검증 정책

- **기록 ID 및 날짜:** SECURITY-ARGON2-001 / 2026-12-18
- **보안·무결성 대상:** 회원 비밀번호 저장 및 인증
- **승인 기준:** Argon2id 사용, BCrypt 직접·간접 사용 금지, 평문 비밀번호 저장 금지, 기존 DB 구조 유지
- **위험 및 검증 목적:** DB 유출 시 평문 비밀번호 노출 방지 및 오프라인 비밀번호 대입 공격 비용 증가
- **구현 위치:** `security/SecurityConfig.java`
- **검증 방식 및 증거:** 독립 Argon2id 기능·성능 테스트 및 실제 Spring PasswordEncoder Bean 테스트
- **실제 결과·상태:** Encoder 설정 및 해당 범위 검증 PASS
- **미해결 위험:** 실제 회원가입·로그인·비밀번호 변경·요청 제한·세션 연동 미검증
- **개선 제안 및 승인 여부:** Argon2id 설정 및 입력 정책 승인 완료. 추가 운영 보안 정책은 기존 승인 기준을 따르며 신규 변경은 별도 승인 필요
- **관련 테스트·결정 참조:** DECISION-ARGON2-001, ARGON2-PERF-001, ARGON2-CONFIG-001

#### 1. 비밀번호 저장 원칙

비밀번호는 복호화 가능한 암호문이나 평문으로 저장하지 않는다.

현재 Argon2id를 이용한 비밀번호 해시 생성 및 일치 검증을 담당하는 PasswordEncoder Bean의 구현과 검증을 완료하였다.

후속 회원가입 및 비밀번호 변경 기능에서는 Argon2id를 이용하여 비밀번호 해시를 생성하고 MEMBERS.PASSWORD_HASH에 저장하도록 구현한다.

후속 로그인 기능에서는 입력받은 비밀번호와 저장된 해시를 PasswordEncoder.matches()로 검증하도록 구현한다.

저장된 해시에서 원본 비밀번호를 복원하는 기능은 제공하지 않는다.

실제 Oracle 해시 저장, 회원가입, 로그인 및 비밀번호 변경 기능은 아직 구현·검증하지 않았다.
#### 2. Salt 적용

Salt는 비밀번호 해시를 생성할 때 사용하는 임의의 데이터이다.

동일한 비밀번호라도 서로 다른 Salt를 사용하면 다른 해시가 생성된다.

이를 통해 사전 계산된 해시 목록을 재사용하는 공격과 여러 회원에 대한 동일 비밀번호 해시 비교를 어렵게 한다.

- Salt 길이: 16 bytes
- 생성 방식: Argon2PasswordEncoder 내부 자동 생성
- 저장 방식: PHC 문자열 내부 포함
- 별도 Salt 컬럼: 사용하지 않음
- Salt 자체는 비밀키가 아니며 원본 비밀번호와 구분한다.

#### 3. Argon2id 저장 형식

저장 문자열 구조 예시:

```text
$argon2id$v=19$m=19456,t=2,p=1$<salt>$<hash>
```

| 구성 요소 | 의미 |
|---|---|
| argon2id | 해시 알고리즘 |
| v=19 | Argon2 버전 |
| m=19456 | 메모리 비용(KiB) |
| t=2 | 반복 횟수 |
| p=1 | 병렬성 설정 |
| salt | 자동 생성된 Salt의 인코딩 결과 |
| hash | 비밀번호 해시의 인코딩 결과 |

위 예시는 저장 형식 설명용이며 실제 회원 비밀번호 또는 실제 해시값이 아니다.

실제 테스트에서 생성된 전체 문자열 길이는 97자였으며 기존 VARCHAR2(255 CHAR) 규격에 저장 가능한 길이이다.

실제 Oracle INSERT 및 재조회 검증은 후속 회원가입 단계에서 수행한다.

#### 4. 비밀번호 입력 및 검증 정책

| 항목 | 정책 |
|---|---|
| 최소 길이 | 15 Unicode 코드 포인트 |
| 최대 길이 | 128 Unicode 코드 포인트 |
| 한글·이모지 | 허용 |
| 특수문자·숫자 | 허용 |
| 공백 | 허용 |
| 전체 공백 | 거부 |
| 앞뒤 공백 | 보존 |
| 대소문자 | 구분 |
| Unicode 정규화 | 적용하지 않음 |
| 자동 절삭 | 금지 |
| 문자 조합 강제 | 적용하지 않음 |
| 비밀번호 확인 | 정확히 일치해야 함 |

비밀번호 길이는 Java String.length()의 UTF-16 코드 유닛 수와 Unicode 코드 포인트 수가 다를 수 있음을 고려한다.

입력 정책은 MemberService에서 검증하며 PasswordEncoder는 해시 생성과 일치 검증을 담당한다.

#### 5. 인증 관련 정보 보호

- 비밀번호 평문을 DB에 저장하지 않는다.
- 비밀번호 및 해시값을 API 응답에 포함하지 않는다.
- 비밀번호 및 해시값을 애플리케이션 로그에 기록하지 않는다.
- 실제 회원 비밀번호를 테스트 데이터로 사용하지 않는다.
- 실제 회원 비밀번호 해시를 GitHub에 등록하지 않는다.
- 비밀번호 확인값은 DB에 저장하지 않는다.
- 이메일 인증 및 이메일 기반 비로그인 계정 복구는 구현 범위에서 제외한다.
- BCrypt를 대체 인증 경로로 사용하지 않는다.

#### 6. 계층별 책임

| 구성 요소 | 책임 |
|---|---|
| Controller | 요청 수신 및 Service 호출 |
| JsonInputValidator | JSON 자료형 및 필수 입력값 검증 |
| MemberService | 비밀번호 정책, 확인값, 권한 및 업무 검증 |
| PasswordEncoder | 비밀번호 해시 생성 및 일치 검증 |
| MemberRepository | 회원 데이터 저장 및 조회 |
| Oracle | 승인된 컬럼 및 제약조건에 따른 데이터 저장 |

Controller → Service → Repository 단방향 구조를 유지한다.

비밀번호 정책을 구현하기 위한 신규 계층 및 DTO 하위 패키지는 추가하지 않는다.

#### 7. 실제 보안 검증 결과

| 검증 항목 | 결과 |
|---|---|
| Argon2id 해시 생성 | PASS |
| 정상 비밀번호 일치 | PASS |
| 잘못된 비밀번호 거부 | PASS |
| 동일 비밀번호의 서로 다른 Salt 및 해시 | PASS |
| Salt 16 bytes | PASS |
| Hash 32 bytes | PASS |
| 승인된 Memory·Iterations·Parallelism | PASS |
| PHC 저장 형식 | PASS |
| 실제 Spring Bean 적용 | PASS |
| BCrypt 직접·간접 사용 경로 제거 확인 | PASS |
| 한글·특수문자·이모지·공백 해시 처리 | PASS |
| 128 코드 포인트 해시 처리 | PASS |
| 앞뒤 공백 및 대소문자 구분 | PASS |
| 최소·최대 길이 업무 정책 검증 | NOT TESTED |
| 전체 공백 거부 업무 정책 | NOT TESTED |
| 비밀번호 확인값 업무 검증 | NOT TESTED |
| 실제 Oracle 비밀번호 저장 | NOT TESTED |
| 실제 회원가입 | NOT TESTED |
| 실제 로그인·세션·CSRF | NOT TESTED |
| 실제 비밀번호 변경 | NOT TESTED |

128 코드 포인트 해시 처리 성공은 최대 길이 제한 정책의 구현 완료를 의미하지 않는다.

#### 8. 남은 보안 위험 및 후속 검증

- Argon2id를 사용하더라도 약한 비밀번호에 대한 대입 공격을 완전히 방지할 수는 없다.
- 온라인 로그인 공격에 대해서는 별도의 로그인 실패 제한 정책이 필요하다.
- 다수의 동시 인증 요청은 CPU 및 메모리 사용량을 증가시킬 수 있다.
- Unicode 정규화를 적용하지 않으므로 시각적으로 동일해 보이는 문자열도 내부 표현이 다르면 다른 비밀번호로 처리될 수 있다.
- 실제 Oracle 저장, 로그인, 세션 무효화, 권한 및 CSRF 검증은 후속 단계에서 수행한다.
- 비밀번호 해시 적용만으로 전체 인증 시스템의 보안 검증이 완료된 것으로 판단하지 않는다.

### Member DTO 비밀번호 원본 보존

- Member 회원가입 및 비밀번호 변경 DTO는 입력을 문자열로 자동 변환하지 않고 JSON 문자열만 허용한다.
- DTO에서 trim, 대소문자 변경, Unicode 정규화, 자동 절삭 및 PasswordEncoder 호출을 수행하지 않는다.
- 앞뒤·내부 공백, 한글, 특수문자, 이모지 및 분해 Unicode가 Getter까지 동일하게 유지됨을 전용 테스트로 확인했다.
- 이는 DTO 원본 보존 검증만 PASS한 것이며 최소 15·최대 128 코드 포인트, 전체 공백 거부, 확인값 일치 및 기존 비밀번호와의 차이는 MemberService에서 검증해야 한다.
- 비밀번호·해시는 `MemberResponse` JSON에 포함되지 않음을 확인했다. 실제 Oracle 저장과 로그 노출 여부는 NOT TESTED다.

### MemberService 비밀번호 및 입력 무결성

- 정상 surrogate 쌍을 한 코드 포인트로 계산하고 단독·잘못 연결된 surrogate를 거부한다.
- Unicode White_Space 25개 각각과 혼합 공백만으로 된 비밀번호를 최소 길이 이상에서 거부함을 확인했다.
- 정상 비밀번호의 앞뒤·Unicode 공백, 대소문자 및 분해 표현은 변경하지 않고 실제 Argon2id matches로 검증했다.
- 현재 비밀번호 불일치와 동일한 새 비밀번호를 각각 거부하고 응답에는 평문·해시를 포함하지 않는다.
- 사전 중복 검사는 구현했지만 실제 Oracle UNIQUE 경쟁과 정확한 HTTP 409 변환은 NOT TESTED다.

### MemberController 인증 경계

- 본인 API는 JSON의 `member_id`나 `role`을 신뢰하지 않고 요청 속성 `verifiedMemberId`만 Service에 전달한다.
- 격리 MockMvc에서 요청 속성 전달과 누락 시 401/권한 오류 403 변환을 확인했지만, 이는 mock Service 결과이며 실제 인증 필터 검증은 아니다.
- 응답은 승인된 7개 필드만 직렬화하고 비밀번호 평문과 해시를 포함하지 않음을 확인했다.
- 세션 무효화가 필요한 비밀번호 변경 매핑은 노출하지 않았다. 실제 HttpSession·CSRF·SecurityFilterChain 검증은 후속 로그인 단계에 남아 있다.

### Member 실제 Oracle 보안·무결성 검증

- 테스트 전용 Oracle에 저장된 비밀번호가 승인된 `$argon2id$v=19$m=19456,t=2,p=1$` PHC 형식이고 255자 이내이며 평문과 다름을 확인했다.
- 실제 `PasswordEncoder.matches()`로 최초·변경 비밀번호의 성공/실패를 검증했다. 현재 비밀번호 오류와 확인값 불일치 시 기존 해시·updatedAt이 보존됐다.
- Service 사전 중복 오류와 Oracle `UNIQUE_MEMBERS_3` 위반을 별도로 확인했으며, 동시 중복 생성에서도 최종 한 행만 저장됐다.
- 비관적 쓰기 잠금은 두 독립 트랜잭션에서 두 번째 요청이 대기한 뒤 첫 번째 commit 후 진행됨을 확인했다.
- 테스트 fixture는 실행 prefix로 한정하여 삭제했고 기존 회원 ID 집합이 유지됐다. IDENTITY 증가값은 복구 대상에서 제외했다.
- 실제 인증·세션·CSRF와 비밀번호 변경 후 세션 무효화는 아직 검증하지 않았다.
