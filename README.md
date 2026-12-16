# AI 기반 보청기 헬스케어 통합 관리 시스템

보청기 사용자, 기기, 사용 이력, 청력검사 및 고객지원 정보를 통합 관리하는 웹 애플리케이션입니다. Spring Boot와 Oracle을 기반으로 CRUD 기능을 구현하고, 이후 로컬 LLM 기반 AI Agent와 머신러닝 분석 기능을 연동합니다.

## 1. 개발 환경

| 구분 | 기술 및 버전 |
| --- | --- |
| 운영체제 | Windows 10 Pro 22H2 |
| Java | JDK 21 |
| Backend | Spring Boot 4.1.2, Spring Data JPA |
| Database | Oracle Database 26ai |
| Frontend | React, Vite |
| Python API | FastAPI 0.165.0, Uvicorn 0.55.0 |
| Local LLM | Ollama 0.40.21, gemma3:4b |
| Machine Learning | NumPy 2.5.5, scikit-learn 1.9.1, SciPy 1.18.1, Joblib 1.6.0 |
| Build / Version Control | Gradle Wrapper, Git, GitHub |

위 버전은 확정된 개발 환경 기준이며, 모든 기능의 구현 및 연동이 완료되었다는 의미는 아닙니다.

## 2. 주요 기능 (개발 예정 포함)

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

React, FastAPI, Ollama 및 머신러닝의 통합 실행 절차는 해당 기능을 구현하고 실제로 검증한 후 갱신합니다.

## 6. 개발 순서 및 현재 상태

초기 개발환경과 Oracle 데이터베이스 구축·Spring Boot 연동을 완료했습니다. Entity 16개와 영속 필드 152개 매핑, Repository 16개와 Query Method 52개(일반 38개, 비관적 잠금 14개)의 구현 및 실제 Oracle 검증도 완료했습니다.

JPA 매핑·Repository Bean 통합 테스트 5개와 실제 Repository 통합 테스트 4개는 서로 다른 시점에 개별 실행하여 모두 통과했습니다. Entity 16개 CRUD, Query Method 52개 실행, 잠금 메서드 14개 호출 및 대표 잠금 경쟁 사례의 Commit/Rollback 동작을 검증했습니다. 테스트용 Oracle 스키마 삭제와 개발용 DB 최종 보호 확인도 완료했습니다.

COMMIT-004 GitHub 반영을 완료했고 현재 4단계 CRUD의 공통 처리와 테스트 안전성을 개발하고 있습니다. 테스트용 Oracle 연결 보호, 초기 스키마 검증 분리 및 반복 실행 가능한 일반 테스트 구성을 완료했으며, 다음 구현 대상은 4-2-3 `ApiErrorResponse`와 공통 예외 처리입니다.

상세 개발 현황과 미완료 검증은 [PROGRESS.md](PROGRESS.md), 개발 및 AI 작업 규칙은 [AGENTS.md](AGENTS.md)를 참고합니다.

AI Agent 및 머신러닝 결과는 교육·참고용이며 의료적 진단이나 전문적인 청력검사를 대체하지 않습니다.

## 7. 테스트용 Oracle 실행 기준

Oracle 통합 테스트는 개발용 사용자가 아닌 `HEARINGHEALTHCARE_TEST`만 사용하며 비밀번호는 `HEARING_TEST_DB_PASSWORD` 환경변수로 전달합니다. 환경변수가 없으면 테스트는 개발 DB로 대체하지 않고 중단됩니다.

- `initialSchemaTest`: 신규 테스트 스키마 구축 직후 데이터 0건과 초기 IDENTITY를 1회 검증합니다.
- `test`: 초기 상태 태그를 제외한 반복 가능한 일반 테스트 10개를 실행합니다.
- `build`: 일반 테스트 10개를 포함하지만 초기 스키마 테스트는 자동 실행하지 않습니다.

현재 테스트 스키마는 실제 CRUD·잠금 테스트로 IDENTITY가 증가했으므로 `initialSchemaTest`를 다시 실행하면 안 됩니다. 실제 검증에서는 초기 테스트 1/1, 일반 테스트 10/10, 반복 일반 테스트 10/10, 전체 build 테스트 10/10이 모두 성공했고 테스트 데이터는 0건으로 정리됐습니다. 테스트 스키마는 4단계 최종 검증까지 유지합니다.
