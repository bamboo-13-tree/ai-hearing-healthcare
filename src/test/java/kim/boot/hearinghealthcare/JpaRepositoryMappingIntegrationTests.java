package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.GenerationType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.LockModeType;
import jakarta.persistence.Table;
import jakarta.persistence.metamodel.EntityType;
import kim.boot.hearinghealthcare.entity.CompanyInfo;
import kim.boot.hearinghealthcare.entity.Faq;
import kim.boot.hearinghealthcare.entity.HearingAid;
import kim.boot.hearinghealthcare.entity.HearingAidSetting;
import kim.boot.hearinghealthcare.entity.HearingAidStatusLog;
import kim.boot.hearinghealthcare.entity.HearingAidUsageLog;
import kim.boot.hearinghealthcare.entity.HearingTest;
import kim.boot.hearinghealthcare.entity.HearingTestResult;
import kim.boot.hearinghealthcare.entity.Inquiry;
import kim.boot.hearinghealthcare.entity.InquiryAnswer;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.entity.MlAnalysisResult;
import kim.boot.hearinghealthcare.entity.Notice;
import kim.boot.hearinghealthcare.entity.Product;
import kim.boot.hearinghealthcare.entity.Recommendation;
import kim.boot.hearinghealthcare.entity.UserFeedback;
import kim.boot.hearinghealthcare.repository.CompanyInfoRepository;
import kim.boot.hearinghealthcare.repository.FaqRepository;
import kim.boot.hearinghealthcare.repository.HearingAidRepository;
import kim.boot.hearinghealthcare.repository.HearingAidSettingRepository;
import kim.boot.hearinghealthcare.repository.HearingAidStatusLogRepository;
import kim.boot.hearinghealthcare.repository.HearingAidUsageLogRepository;
import kim.boot.hearinghealthcare.repository.HearingTestRepository;
import kim.boot.hearinghealthcare.repository.HearingTestResultRepository;
import kim.boot.hearinghealthcare.repository.InquiryAnswerRepository;
import kim.boot.hearinghealthcare.repository.InquiryRepository;
import kim.boot.hearinghealthcare.repository.MemberRepository;
import kim.boot.hearinghealthcare.repository.MlAnalysisResultRepository;
import kim.boot.hearinghealthcare.repository.NoticeRepository;
import kim.boot.hearinghealthcare.repository.ProductRepository;
import kim.boot.hearinghealthcare.repository.RecommendationRepository;
import kim.boot.hearinghealthcare.repository.UserFeedbackRepository;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.jpa.hibernate.ddl-auto=validate",
                "spring.jpa.open-in-view=false",
                "spring.sql.init.mode=never",
                "spring.data.jpa.repositories.bootstrap-mode=default"
        })
class JpaRepositoryMappingIntegrationTests {

    private static final String TEST_DB_URL =
            "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    private static final String TEST_DB_USERNAME = "HEARINGHEALTHCARE_TEST";

    private static final List<Class<?>> ENTITY_CLASSES = List.of(
            Member.class,
            Product.class,
            HearingAid.class,
            HearingAidSetting.class,
            HearingAidUsageLog.class,
            HearingAidStatusLog.class,
            HearingTest.class,
            HearingTestResult.class,
            UserFeedback.class,
            MlAnalysisResult.class,
            Recommendation.class,
            Notice.class,
            Faq.class,
            Inquiry.class,
            InquiryAnswer.class,
            CompanyInfo.class);

    private static final Map<Class<?>, String> EXPECTED_TABLES = Map.ofEntries(
            Map.entry(Member.class, "MEMBERS"),
            Map.entry(Product.class, "PRODUCTS"),
            Map.entry(HearingAid.class, "HEARING_AIDS"),
            Map.entry(HearingAidSetting.class, "HEARING_AID_SETTINGS"),
            Map.entry(HearingAidUsageLog.class, "HEARING_AID_USAGE_LOGS"),
            Map.entry(HearingAidStatusLog.class, "HEARING_AID_STATUS_LOGS"),
            Map.entry(HearingTest.class, "HEARING_TESTS"),
            Map.entry(HearingTestResult.class, "HEARING_TEST_RESULTS"),
            Map.entry(UserFeedback.class, "USER_FEEDBACKS"),
            Map.entry(MlAnalysisResult.class, "ML_ANALYSIS_RESULTS"),
            Map.entry(Recommendation.class, "RECOMMENDATIONS"),
            Map.entry(Notice.class, "NOTICES"),
            Map.entry(Faq.class, "FAQS"),
            Map.entry(Inquiry.class, "INQUIRIES"),
            Map.entry(InquiryAnswer.class, "INQUIRY_ANSWERS"),
            Map.entry(CompanyInfo.class, "COMPANY_INFO"));

    private static final Map<Class<?>, Class<?>> REPOSITORY_ENTITY_TYPES = Map.ofEntries(
            Map.entry(MemberRepository.class, Member.class),
            Map.entry(ProductRepository.class, Product.class),
            Map.entry(HearingAidRepository.class, HearingAid.class),
            Map.entry(HearingAidSettingRepository.class, HearingAidSetting.class),
            Map.entry(HearingAidUsageLogRepository.class, HearingAidUsageLog.class),
            Map.entry(HearingAidStatusLogRepository.class, HearingAidStatusLog.class),
            Map.entry(HearingTestRepository.class, HearingTest.class),
            Map.entry(HearingTestResultRepository.class, HearingTestResult.class),
            Map.entry(UserFeedbackRepository.class, UserFeedback.class),
            Map.entry(MlAnalysisResultRepository.class, MlAnalysisResult.class),
            Map.entry(RecommendationRepository.class, Recommendation.class),
            Map.entry(NoticeRepository.class, Notice.class),
            Map.entry(FaqRepository.class, Faq.class),
            Map.entry(InquiryRepository.class, Inquiry.class),
            Map.entry(InquiryAnswerRepository.class, InquiryAnswer.class),
            Map.entry(CompanyInfoRepository.class, CompanyInfo.class));

    @DynamicPropertySource
    static void configureTestDataSource(DynamicPropertyRegistry registry) {
        String password = System.getenv("HEARING_TEST_DB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "HEARING_TEST_DB_PASSWORD must be set for the test-only Oracle schema");
        }

        registry.add("spring.datasource.url", () -> TEST_DB_URL);
        registry.add("spring.datasource.username", () -> TEST_DB_USERNAME);
        registry.add("spring.datasource.password", () -> password);
        registry.add("spring.datasource.driver-class-name", () -> "oracle.jdbc.OracleDriver");
    }

    @Autowired
    private DataSource dataSource;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void connectsOnlyToApprovedTestSchema() throws SQLException {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement("""
                        SELECT USER,
                               SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA'),
                               SYS_CONTEXT('USERENV', 'CON_NAME')
                        FROM DUAL
                        """);
                ResultSet result = statement.executeQuery()) {
            assertTrue(result.next());
            assertEquals(TEST_DB_USERNAME, result.getString(1));
            assertEquals(TEST_DB_USERNAME, result.getString(2));
            assertEquals("FREEPDB1", result.getString(3));
            assertTrue(connection.getMetaData().getDatabaseProductName().contains("Oracle"));
            assertFalse(connection.getMetaData().getDatabaseProductVersion().isBlank());
        }
    }

    @Test
    void registersAllEntitiesAndPersistentFields() throws NoSuchFieldException {
        Set<Class<?>> managedTypes = entityManagerFactory.getMetamodel().getEntities().stream()
                .map(EntityType::getJavaType)
                .collect(Collectors.toSet());

        assertEquals(Set.copyOf(ENTITY_CLASSES), managedTypes);
        assertEquals(152, entityManagerFactory.getMetamodel().getEntities().stream()
                .mapToInt(entity -> entity.getAttributes().size())
                .sum());

        for (Class<?> entityClass : ENTITY_CLASSES) {
            Table table = entityClass.getAnnotation(Table.class);
            assertNotNull(table);
            assertEquals(EXPECTED_TABLES.get(entityClass), table.name());

            long idFieldCount = List.of(entityClass.getDeclaredFields()).stream()
                    .filter(field -> field.isAnnotationPresent(Id.class))
                    .count();
            assertEquals(1, idFieldCount);

            var idField = List.of(entityClass.getDeclaredFields()).stream()
                    .filter(field -> field.isAnnotationPresent(Id.class))
                    .findFirst()
                    .orElseThrow();
            assertEquals(Long.class, idField.getType());
            assertEquals(GenerationType.IDENTITY,
                    idField.getAnnotation(GeneratedValue.class).strategy());
        }
    }

    @Test
    void createsAllRepositoryBeansAndMatchesGenericTypes() {
        int declaredQueryMethodCount = 0;

        for (Map.Entry<Class<?>, Class<?>> entry : REPOSITORY_ENTITY_TYPES.entrySet()) {
            Class<?> repositoryType = entry.getKey();
            assertNotNull(applicationContext.getBean(repositoryType));

            Type genericInterface = repositoryType.getGenericInterfaces()[0];
            assertTrue(genericInterface instanceof ParameterizedType);
            ParameterizedType repositoryGeneric = (ParameterizedType) genericInterface;
            assertEquals(JpaRepository.class, repositoryGeneric.getRawType());
            assertEquals(entry.getValue(), repositoryGeneric.getActualTypeArguments()[0]);
            assertEquals(Long.class, repositoryGeneric.getActualTypeArguments()[1]);

            declaredQueryMethodCount += repositoryType.getDeclaredMethods().length;
        }

        assertEquals(16, REPOSITORY_ENTITY_TYPES.size());
        assertEquals(52, declaredQueryMethodCount);
    }

    @Test
    void declaresOnlyApprovedPessimisticWriteLocks() {
        int lockedMethodCount = 0;

        for (Class<?> repositoryType : REPOSITORY_ENTITY_TYPES.keySet()) {
            for (var method : repositoryType.getDeclaredMethods()) {
                Lock lock = method.getAnnotation(Lock.class);
                if (lock != null) {
                    lockedMethodCount++;
                    assertTrue(method.getName().startsWith("findLockedBy"));
                    assertEquals(LockModeType.PESSIMISTIC_WRITE, lock.value());
                } else {
                    assertFalse(method.getName().startsWith("findLockedBy"));
                }
            }
        }

        assertEquals(14, lockedMethodCount);
    }

    @Test
    void verifiesRepeatableTestSchemaAndIdentityConfiguration() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            assertEquals(16, querySingleInt(connection,
                    "SELECT COUNT(*) FROM USER_TABLES"));
            assertEquals(16, querySingleInt(connection,
                    "SELECT COUNT(*) FROM USER_TAB_IDENTITY_COLS"));
            assertEquals(16, querySingleInt(connection, """
                    SELECT COUNT(*)
                    FROM USER_TAB_IDENTITY_COLS I
                    JOIN USER_SEQUENCES S
                      ON S.SEQUENCE_NAME = I.SEQUENCE_NAME
                    """));
            assertEquals(0, querySingleInt(connection, """
                    SELECT COUNT(*)
                    FROM USER_TAB_IDENTITY_COLS I
                    JOIN USER_SEQUENCES S
                      ON S.SEQUENCE_NAME = I.SEQUENCE_NAME
                    WHERE S.CACHE_SIZE <> 20
                    """));
        }
    }

    @Test
    @Tag("initial-schema")
    void keepsTestSchemaEmptyAndIdentityMetadataUnconsumed() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            assertEquals(16, querySingleInt(connection,
                    "SELECT COUNT(*) FROM USER_TABLES"));
            assertEquals(16, querySingleInt(connection,
                    "SELECT COUNT(*) FROM USER_TAB_IDENTITY_COLS"));

            for (String tableName : EXPECTED_TABLES.values()) {
                try (Statement statement = connection.createStatement();
                        ResultSet result = statement.executeQuery(
                                "SELECT COUNT(*) FROM " + tableName)) {
                    assertTrue(result.next());
                    assertEquals(0, result.getInt(1), tableName);
                }
            }

            assertEquals(16, querySingleInt(connection, """
                    SELECT COUNT(*)
                    FROM USER_TAB_IDENTITY_COLS I
                    JOIN USER_SEQUENCES S
                      ON S.SEQUENCE_NAME = I.SEQUENCE_NAME
                    """));
            assertEquals(0, querySingleInt(connection, """
                    SELECT COUNT(*)
                    FROM USER_TAB_IDENTITY_COLS I
                    JOIN USER_SEQUENCES S
                      ON S.SEQUENCE_NAME = I.SEQUENCE_NAME
                    WHERE S.LAST_NUMBER <> 1
                       OR S.CACHE_SIZE <> 20
                    """));
        }
    }

    private int querySingleInt(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {
            assertTrue(result.next());
            return result.getInt(1);
        }
    }
}
