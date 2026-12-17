# 코드 분석

## 1. 목적 및 작성 기준

실제 소스 기준으로 분석하며 코드 분석과 실행 검증을 구분한다.

- AGENTS.md의 최신 승인 기준을 따른다. 관련 작업이 발생하고 승인된 경우에만 갱신한다.
- 확인된 사실과 추정, 실제 결과와 계획, 승인과 제안을 구분한다. 기존 기록은 임의 삭제하지 않고 관련 문서는 참조로 연결한다.
- 비밀번호, API 키, 개인정보 및 민감 로그를 기록하지 않는다. 확인하지 않은 성과나 결과를 만들지 않는다.

## 2. 기록 현황

초기 양식만 구성됨. 과거 이력 및 실제 작업 기록은 아직 입력하지 않았다.

## 3. 표준 기록 양식

아래 양식을 복사하여 실제 근거가 확인된 항목을 작성한다. 이 양식 자체는 실제 기록이 아니다.

### [기록 제목]

- **분석일 및 소스 기준:**
- **파일·클래스:**
- **계층 및 역할:**
- **필드·의존성:**
- **메서드별 입력·처리·반환:**
- **실행 흐름:**
- **검증·예외·트랜잭션:**
- **실제 코드 및 설명:**
- **이해도·직접 설명 여부:**
- **학습 상태:**
- **관련 테스트 참조:**

### ProductService Oracle 통합 흐름

- **분석일 및 소스 기준:** 2026-12-17 현재 working tree
- **파일·클래스:** `ProductService`, `ProductServiceOracleIntegrationTests`
- **계층 및 역할:** 실제 Service Bean의 업무 검증 후 JpaRepository Query Method와 Oracle 연결
- **필드·의존성:** Product/Member/HearingAid Repository, DataSource, EntityManager, TransactionManager
- **메서드별 입력·처리·반환:** 목록·상세, 관리자 등록, PATCH, 삭제와 `ProductResponse` 반환을 검증 대상으로 구성
- **실행 흐름:** rollback 트랜잭션 → 연결 확인 → fixture 저장/flush → Service 호출 → Repository 재조회 → rollback → 별도 트랜잭션 잔존 확인
- **검증·예외·트랜잭션:** 401/403/404/409, 정확 중복 400, 비관적 잠금 조회 경로 및 rollback 포함
- **실제 코드 및 설명:** 운영 코드 변경 없이 전용 통합 테스트 파일로 분리
- **이해도·직접 설명 여부:** 사용자 확인 필요
- **학습 상태:** 코드 분석 필요
- **관련 테스트 참조:** PRODUCT-ORACLE-COMPILE-001; 당시 Oracle 실행은 BLOCKED였고 이후 PRODUCT-ORACLE-001에서 4/4 PASS로 해제

### ProductService Oracle 실행 확인

- **분석일 및 소스 기준:** 2026-12-17 실제 실행 후
- **파일·클래스:** `ProductServiceOracleIntegrationTests`
- **계층 및 역할:** Spring Boot 전체 컨텍스트의 실제 ProductService Bean과 실제 Repository Bean을 테스트 Oracle에 연결
- **필드·의존성:** ProductService, ProductRepository, MemberRepository, HearingAidRepository, DataSource, EntityManager, TransactionManager
- **메서드별 입력·처리·반환:** 조회, 관리자 등록, PATCH, 삭제와 상태별 ResponseStatusException assertion
- **실행 흐름:** 안전 연결 assertion → fixture flush → Service 호출 → Repository 저장 상태 assertion → rollback → 별도 트랜잭션 잔존 없음 assertion
- **검증·예외·트랜잭션:** 4개 테스트 전체 PASS; Product 수정·삭제에서 `findLockedByProductId` 경로 실행
- **실제 코드 및 설명:** Java 수정 없이 기존 테스트 assertion과 XML 결과 대조
- **이해도·직접 설명 여부:** 사용자 확인 필요
- **학습 상태:** 코드 분석 필요
- **관련 테스트 참조:** PRODUCT-ORACLE-001
