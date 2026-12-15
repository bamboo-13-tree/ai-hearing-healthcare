# PROGRESS.md — 개발 진행 기록

기준일: 2026-12-15

이 문서는 실제 구현 및 검증 결과만 완료로 기록한다. 계획된 작업, 미실행 검증, 차단된 테스트를 구분한다.

## 1. 전체 진행 현황

| 단계 | 작업 | 상태 |
| --- | --- | --- |
| 1 | 초기 개발환경 및 프로젝트 구조 구축 | 완료 |
| 2 | Oracle DB 구축 및 Spring Boot 연결 | 완료 (검증 BLOCKED 3건 별도 기록) |
| 문서 | README.md, AGENTS.md, PROGRESS.md 작성 및 Git 반영 | 완료, COMMIT-003 Push 확인 |
| 3 | Entity 및 Repository 구현 | 완료 (3-1~3-12, COMMIT-004 반영 전) |
| 후속 | Service, Controller, DTO 및 CRUD 검증 | 예정 |
| 후속 | 로그인 및 권한 관리 | 예정 |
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

2026-12-14 COMMIT-002 반영 직후 확인: `main`과 `origin/main`이 동일 SHA를 가리켰으며 커밋 2개, 추적 파일 97개, working tree clean, 미반영 커밋 0개였다. 이는 문서 추가 이전 상태이다.

COMMIT-003은 실제 Git 이력과 원격 추적 상태로 반영을 확인하였다. 현재 HEAD는 `e7840728d40f8e71835bad8f2b8db5b48738af1c`이며 작업 브랜치는 `main`이다.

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

최신 `src/main/java`와 `src/test/java`의 실제 코드 출현 횟수이다. 주석 문자열은 제외했다.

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

현재 `HEARINGHEALTHCARE_TEST` 사용자는 삭제되어 두 통합 테스트를 즉시 재실행할 수 없다. 재현 시 SYS/FREEPDB1 확인 → 테스트 계정 존재 여부 확인 → 개발 DB 보호 기준 확보 → CREATE SESSION/TABLE/SEQUENCE와 USERS 500M quota만 부여 → 확정 `schema.sql` 적용 → 337개 구조 비교 → 데이터 0건/IDENTITY 초기 상태 확인 → 3-8 실행 → 결과 보존 → 3-9 실행 → 데이터 정리 확인 → 접속 종료 → 테스트 사용자 삭제 → 개발 DB 보호 재검증 순서를 지킨다. 실제 비밀번호는 기록하지 않고 `HEARING_TEST_DB_PASSWORD`로만 전달한다. 3-8은 초기 IDENTITY 상태를 검사하므로 3-9보다 먼저 실행해야 한다.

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

`HearinghealthcareApplicationTests`는 `@SpringBootTest`만 사용하고 테스트 전용 속성을 제공하지 않아 main `application.properties`의 개발용 사용자 `HEARINGHEALTHCARE`와 `HEARING_DB_PASSWORD`를 사용한다. `ddl-auto=validate`, `spring.sql.init.mode=never`라 contextLoads 자체의 DDL/DML은 확인되지 않았지만 개발 DB 접속이 발생할 수 있다. 두 통합 테스트는 고정된 테스트 사용자와 환경변수 누락 차단 장치가 있으나 현재 테스트 스키마가 삭제돼 실패한다. 또한 3-8은 초기 상태를 전제로 하므로 전체 test의 클래스 실행 순서에 의존해서는 안 된다. 따라서 현재 `gradlew test`와 `gradlew build`는 안전한 재현 명령으로 사용하지 않는다. 향후 별도 테스트 프로필 또는 초기 context 테스트의 안전한 DataSource 분리가 필요하며 수정에는 사용자 승인이 필요하다.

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
- COMMIT-004는 아직 Add/Commit/Push하지 않았다. 추천 메시지는 `feat: Entity 및 Repository 구현`이다.

### 9.3 DB 비접속 컴파일 및 빌드 검증

`assemble --dry-run`에서 compileJava, processResources, classes, resolveMainClassName, bootWar, jar, war, assemble만 확인됐고 test Task는 포함되지 않았다. 이어 실제 실행한 결과는 다음과 같다.

| 명령 | 결과 | 종료 코드 | 소요 시간 | Task 상태 |
| --- | --- | ---: | ---: | --- |
| `.\gradlew.bat --no-daemon compileJava` | BUILD SUCCESSFUL | 0 | 6.821초 | compileJava UP-TO-DATE |
| `.\gradlew.bat --no-daemon compileTestJava` | BUILD SUCCESSFUL | 0 | 7.092초 | compileJava/processResources/classes/compileTestJava UP-TO-DATE |
| `.\gradlew.bat --no-daemon assemble` | BUILD SUCCESSFUL | 0 | 7.170초 | 6 actionable tasks, 6 UP-TO-DATE |

`assemble`은 기존 `build/libs` 산출물을 확인·유지했으며 테스트와 Oracle 접속은 실행하지 않았다. Gradle의 configuration cache 권고 외 컴파일·조립 오류나 경고는 없었다. 컴파일 성공은 향후 CRUD 업무 기능 검증을 의미하지 않는다.

## 10. 다음 작업

1. 3-13에서 사용자가 COMMIT-004 대상 36개 파일(Entity 16, Repository 16, 통합 테스트 2, PROGRESS.md 1, README.md 1)을 명시적으로 검토·스테이징한다.
2. 민감정보와 제외 파일을 재확인한 뒤 `feat: Entity 및 Repository 구현`으로 Commit/Push한다.
3. Commit 후 `git status`, 로컬·원격 SHA와 GitHub 반영을 확인한다.
4. COMMIT-004 반영이 끝난 뒤에만 4단계 CRUD 업무 기능 구현으로 진행한다.
