# 보청기 헬스케어 ERD

```mermaid
erDiagram
    MEMBERS {
        Long MEMBER_ID PK
        String LOGIN_ID UK
        String PASSWORD_HASH
        String MEMBER_NAME
        String EMAIL UK
        String ROLE
        LocalDateTime CREATED_AT
        LocalDateTime UPDATED_AT
    }
    PRODUCTS {
        Long PRODUCT_ID PK
        String MANUFACTURER
        String PRODUCT_NAME
        String MODEL_NAME
        String HEARING_AID_TYPE
        String DESCRIPTION
        String STATUS
        LocalDateTime CREATED_AT
        LocalDateTime UPDATED_AT
    }
    HEARING_AIDS {
        Long HEARING_AID_ID PK
        Long MEMBER_ID FK
        Long PRODUCT_ID FK
        String MANUFACTURER
        String MODEL_NAME
        String NICKNAME
        String EAR_SIDE
        LocalDate PURCHASE_DATE
        String STATUS
        LocalDateTime CREATED_AT
        LocalDateTime UPDATED_AT
    }
    HEARING_AID_SETTINGS {
        Long SETTING_ID PK
        Long HEARING_AID_ID FK
        BigDecimal VOLUME_LEVEL
        BigDecimal NOISE_REDUCTION_LEVEL
        String PROGRAM_NAME
        String MEMO
        LocalDateTime SETTING_AT
        LocalDateTime CREATED_AT
    }
    HEARING_AID_USAGE_LOGS {
        Long USAGE_LOG_ID PK
        Long HEARING_AID_ID FK
        Long SETTING_ID FK
        LocalDateTime STARTED_AT
        LocalDateTime ENDED_AT
        String ENVIRONMENT_TYPE
        BigDecimal NOISE_LEVEL
        String DATA_SOURCE
        String MEMO
        LocalDateTime CREATED_AT
        LocalDateTime UPDATED_AT
    }
    HEARING_AID_STATUS_LOGS {
        Long STATUS_LOG_ID PK
        Long HEARING_AID_ID FK
        BigDecimal BATTERY_LEVEL
        String DEVICE_STATUS
        String ERROR_CODE
        String SYMPTOM
        String DATA_SOURCE
        LocalDateTime MEASURED_AT
        LocalDateTime CREATED_AT
        LocalDateTime UPDATED_AT
        String VERIFIED_FAULT_STATUS
        Long FAULT_VERIFIED_BY FK
        LocalDateTime FAULT_VERIFIED_AT
        String FAULT_VERIFICATION_NOTE
        String FAULT_LABEL_SOURCE
    }
    HEARING_TESTS {
        Long HEARING_TEST_ID PK
        Long MEMBER_ID FK
        String TEST_TYPE
        LocalDate TEST_DATE
        String TEST_PROVIDER
        String RESULT_SUMMARY
        String DATA_SOURCE
        String MEMO
        LocalDateTime CREATED_AT
        LocalDateTime UPDATED_AT
    }
    HEARING_TEST_RESULTS {
        Long HEARING_TEST_RESULT_ID PK
        Long HEARING_TEST_ID FK
        String EAR_SIDE
        Integer FREQUENCY_HZ
        BigDecimal HEARING_THRESHOLD
        String MEASUREMENT_METHOD
        String RESULT_STATUS
        LocalDateTime CREATED_AT
        BigDecimal OUTPUT_LIMIT_DB
    }
    USER_FEEDBACKS {
        Long FEEDBACK_ID PK
        Long HEARING_AID_ID FK
        Long SETTING_ID FK
        Long USAGE_LOG_ID FK
        Integer SATISFACTION_SCORE
        String CONTENT
        LocalDate FEEDBACK_DATE
        LocalDateTime CREATED_AT
        LocalDateTime UPDATED_AT
    }
    RECOMMENDATIONS {
        Long RECOMMENDATION_ID PK
        Long ANALYSIS_ID FK,UK
        Long HEARING_AID_ID FK
        Long SETTING_ID FK
        String RECOMMENDATION_KEY UK
        BigDecimal VOLUME_LEVEL
        BigDecimal NOISE_REDUCTION_LEVEL
        String PROGRAM_NAME
        String REASON
        LocalDateTime CREATED_AT
    }
    ML_ANALYSIS_RESULTS {
        Long ANALYSIS_ID PK
        Long MEMBER_ID FK
        Long HEARING_AID_ID FK
        String ANALYSIS_TYPE
        String LEARNING_TYPE
        String ANALYSIS_KEY UK
        String MODEL_VERSION
        LocalDateTime PERIOD_START
        LocalDateTime PERIOD_END
        String INPUT_DATA
        String RESULT_DATA
        String DATA_SOURCE
        LocalDateTime ANALYZED_AT
        LocalDateTime CREATED_AT
    }
    NOTICES {
        Long NOTICE_ID PK
        Long MEMBER_ID FK
        String TITLE
        String CONTENT
        String STATUS
        LocalDateTime CREATED_AT
        LocalDateTime UPDATED_AT
    }
    FAQS {
        Long FAQ_ID PK
        Long MEMBER_ID FK
        String CATEGORY
        String QUESTION
        String ANSWER
        Integer DISPLAY_ORDER
        String STATUS
        LocalDateTime CREATED_AT
        LocalDateTime UPDATED_AT
    }
    INQUIRIES {
        Long INQUIRY_ID PK
        Long MEMBER_ID FK
        String CATEGORY
        String TITLE
        String CONTENT
        String STATUS
        LocalDateTime CREATED_AT
        LocalDateTime UPDATED_AT
    }
    INQUIRY_ANSWERS {
        Long ANSWER_ID PK
        Long INQUIRY_ID FK,UK
        Long MEMBER_ID FK
        String CONTENT
        LocalDateTime CREATED_AT
        LocalDateTime UPDATED_AT
    }
    COMPANY_INFO {
        Long COMPANY_INFO_ID PK
        Long MEMBER_ID FK
        String TITLE
        String CONTENT
        Integer DISPLAY_ORDER
        String STATUS
        LocalDateTime CREATED_AT
        LocalDateTime UPDATED_AT
    }
    MEMBERS ||--o{ HEARING_AIDS : "MEMBER_ID"
    PRODUCTS o|--o{ HEARING_AIDS : "PRODUCT_ID"
    HEARING_AIDS ||--o{ HEARING_AID_SETTINGS : "HEARING_AID_ID"
    HEARING_AIDS ||--o{ HEARING_AID_USAGE_LOGS : "HEARING_AID_ID"
    HEARING_AID_SETTINGS o|--o{ HEARING_AID_USAGE_LOGS : "SETTING_ID"
    HEARING_AIDS ||--o{ HEARING_AID_STATUS_LOGS : "HEARING_AID_ID"
    MEMBERS o|--o{ HEARING_AID_STATUS_LOGS : "FAULT_VERIFIED_BY"
    MEMBERS ||--o{ HEARING_TESTS : "MEMBER_ID"
    HEARING_TESTS ||--o{ HEARING_TEST_RESULTS : "HEARING_TEST_ID"
    HEARING_AIDS ||--o{ USER_FEEDBACKS : "HEARING_AID_ID"
    HEARING_AID_SETTINGS o|--o{ USER_FEEDBACKS : "SETTING_ID"
    HEARING_AID_USAGE_LOGS o|--o{ USER_FEEDBACKS : "USAGE_LOG_ID"
    ML_ANALYSIS_RESULTS ||--o| RECOMMENDATIONS : "ANALYSIS_ID"
    HEARING_AIDS ||--o{ RECOMMENDATIONS : "HEARING_AID_ID"
    HEARING_AID_SETTINGS o|--o{ RECOMMENDATIONS : "SETTING_ID"
    MEMBERS ||--o{ ML_ANALYSIS_RESULTS : "MEMBER_ID"
    HEARING_AIDS o|--o{ ML_ANALYSIS_RESULTS : "HEARING_AID_ID"
    MEMBERS ||--o{ NOTICES : "MEMBER_ID"
    MEMBERS ||--o{ FAQS : "MEMBER_ID"
    MEMBERS ||--o{ INQUIRIES : "MEMBER_ID"
    INQUIRIES ||--o| INQUIRY_ANSWERS : "INQUIRY_ID"
    MEMBERS ||--o{ INQUIRY_ANSWERS : "MEMBER_ID"
    MEMBERS ||--o{ COMPANY_INFO : "MEMBER_ID"
    %% Composite UNIQUE: HEARING_TEST_RESULTS (HEARING_TEST_ID, EAR_SIDE, FREQUENCY_HZ, MEASUREMENT_METHOD)
```
