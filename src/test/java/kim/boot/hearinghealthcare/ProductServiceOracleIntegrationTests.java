package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityManager;
import kim.boot.hearinghealthcare.dto.ProductCreateRequest;
import kim.boot.hearinghealthcare.dto.ProductPatchRequest;
import kim.boot.hearinghealthcare.dto.ProductResponse;
import kim.boot.hearinghealthcare.entity.HearingAid;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.entity.Product;
import kim.boot.hearinghealthcare.repository.HearingAidRepository;
import kim.boot.hearinghealthcare.repository.MemberRepository;
import kim.boot.hearinghealthcare.repository.ProductRepository;
import kim.boot.hearinghealthcare.service.ProductService;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.jpa.hibernate.ddl-auto=validate",
                "spring.jpa.open-in-view=false",
                "spring.sql.init.mode=never",
                "spring.data.jpa.repositories.bootstrap-mode=default"
        })
class ProductServiceOracleIntegrationTests {

    private static final String TEST_DB_URL =
            "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    private static final String TEST_DB_USERNAME = "HEARINGHEALTHCARE_TEST";
    private static final LocalDateTime FIXTURE_TIME =
            LocalDateTime.of(2026, 12, 17, 9, 0, 0, 123456000);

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

    @Autowired private DataSource dataSource;
    @Autowired private EntityManager entityManager;
    @Autowired private PlatformTransactionManager transactionManager;
    @Autowired private ProductService productService;
    @Autowired private ProductRepository productRepository;
    @Autowired private MemberRepository memberRepository;
    @Autowired private HearingAidRepository hearingAidRepository;

    @Test
    void readsOnlyActiveProductsFromActualOracle() {
        String token = token();
        Long[] productIds = new Long[2];

        inRollbackTransaction(() -> {
            verifyTestSchemaConnection();
            Product active = productRepository.save(newProduct(token, "ACTIVE", "active"));
            Product inactive = productRepository.save(newProduct(token, "INACTIVE", "inactive"));
            productRepository.flush();
            entityManager.clear();
            productIds[0] = active.getProductId();
            productIds[1] = inactive.getProductId();

            assertTrue(productService.listActive().stream()
                    .anyMatch(item -> item.getProductId().equals(productIds[0].toString())));
            assertFalse(productService.listActive().stream()
                    .anyMatch(item -> item.getProductId().equals(productIds[1].toString())));
            assertEquals(productIds[0].toString(),
                    productService.getActive(productIds[0]).getProductId());
            assertError(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND",
                    () -> productService.getActive(productIds[1]));
            assertError(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND",
                    () -> productService.getActive(Long.MAX_VALUE));
        });

        assertProductsRolledBack(token);
    }

    @Test
    void createsProductsAndEnforcesAdminAndExactDuplicateRules() {
        String token = token();

        inRollbackTransaction(() -> {
            verifyTestSchemaConnection();
            Member admin = memberRepository.save(newMember(token, "ADMIN", "admin"));
            Member user = memberRepository.save(newMember(token, "USER", "user"));
            memberRepository.flush();

            ProductResponse created = productService.create(admin.getMemberId(),
                    createRequest(token, null, "  통합제조사  ", "  MODEL-" + token + "  "));
            productRepository.flush();
            entityManager.clear();

            Product stored = productRepository.findById(Long.valueOf(created.getProductId()))
                    .orElseThrow();
            assertEquals("통합제조사", stored.getManufacturer());
            assertEquals("MODEL-" + token, stored.getModelName());
            assertEquals("ACTIVE", stored.getStatus());
            assertNotNull(stored.getCreatedAt());
            assertEquals(stored.getCreatedAt(), stored.getUpdatedAt());

            ProductCreateRequest duplicateWithDifferentExcludedFields = new ProductCreateRequest(
                    stored.getManufacturer(), stored.getProductName(), stored.getModelName(),
                    stored.getHearingAidType(), "다른 설명", "INACTIVE");
            assertError(HttpStatus.BAD_REQUEST, "INVALID_VALUE",
                    () -> productService.create(
                            admin.getMemberId(), duplicateWithDifferentExcludedFields));
            assertError(HttpStatus.FORBIDDEN, "FORBIDDEN",
                    () -> productService.create(user.getMemberId(), createRequest(
                            token + "u", null, "제조사", "MODEL-U-" + token)));
            assertError(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED",
                    () -> productService.create(null, createRequest(
                            token + "n", null, "제조사", "MODEL-N-" + token)));
            assertError(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED",
                    () -> productService.create(Long.MAX_VALUE, createRequest(
                            token + "x", null, "제조사", "MODEL-X-" + token)));
        });

        assertProductsRolledBack(token);
        assertMembersRolledBack(token);
    }

    @Test
    void patchesThroughPessimisticLockAndRejectsAnotherExactDuplicate() {
        String token = token();

        inRollbackTransaction(() -> {
            verifyTestSchemaConnection();
            Member admin = memberRepository.save(newMember(token, "ADMIN", "admin"));
            Product target = productRepository.save(newProduct(token, "ACTIVE", "target"));
            Product duplicate = productRepository.save(newProduct(token, "ACTIVE", "duplicate"));
            memberRepository.flush();
            productRepository.flush();
            entityManager.clear();

            ObjectNode nullDescription = JsonNodeFactory.instance.objectNode();
            nullDescription.putNull("description");
            ProductPatchRequest omittedFields = ProductPatchRequest.fromJson(nullDescription);
            ProductResponse patched = productService.patch(
                    admin.getMemberId(), target.getProductId(), omittedFields);
            productRepository.flush();
            entityManager.clear();

            Product stored = productRepository.findById(target.getProductId()).orElseThrow();
            assertEquals(target.getManufacturer(), stored.getManufacturer());
            assertEquals(target.getProductName(), stored.getProductName());
            assertNull(stored.getDescription());
            assertNotNull(patched.getUpdatedAt());

            ObjectNode sameValues = JsonNodeFactory.instance.objectNode();
            sameValues.put("manufacturer", stored.getManufacturer());
            sameValues.put("product_name", stored.getProductName());
            sameValues.put("model_name", stored.getModelName());
            sameValues.put("hearing_aid_type", stored.getHearingAidType());
            productService.patch(admin.getMemberId(), target.getProductId(),
                    ProductPatchRequest.fromJson(sameValues));

            ObjectNode duplicateValues = JsonNodeFactory.instance.objectNode();
            duplicateValues.put("manufacturer", duplicate.getManufacturer());
            duplicateValues.put("product_name", duplicate.getProductName());
            duplicateValues.put("model_name", duplicate.getModelName());
            duplicateValues.put("hearing_aid_type", duplicate.getHearingAidType());
            assertError(HttpStatus.BAD_REQUEST, "INVALID_VALUE",
                    () -> productService.patch(admin.getMemberId(), target.getProductId(),
                            ProductPatchRequest.fromJson(duplicateValues)));
        });

        assertProductsRolledBack(token);
        assertMembersRolledBack(token);
    }

    @Test
    void deletesUnreferencedProductAndRejectsReferencedProduct() {
        String token = token();

        inRollbackTransaction(() -> {
            verifyTestSchemaConnection();
            Member admin = memberRepository.save(newMember(token, "ADMIN", "admin"));
            Member owner = memberRepository.save(newMember(token, "USER", "owner"));
            Product unreferenced = productRepository.save(
                    newProduct(token, "ACTIVE", "unreferenced"));
            Product referenced = productRepository.save(
                    newProduct(token, "ACTIVE", "referenced"));
            memberRepository.flush();
            productRepository.flush();
            HearingAid hearingAid = hearingAidRepository.save(
                    newHearingAid(owner.getMemberId(), referenced.getProductId()));
            hearingAidRepository.flush();
            entityManager.clear();

            productService.delete(admin.getMemberId(), unreferenced.getProductId());
            productRepository.flush();
            assertFalse(productRepository.existsById(unreferenced.getProductId()));

            assertError(HttpStatus.CONFLICT, "RESOURCE_IN_USE",
                    () -> productService.delete(admin.getMemberId(), referenced.getProductId()));
            assertTrue(productRepository.existsById(referenced.getProductId()));
            assertTrue(hearingAidRepository.existsById(hearingAid.getHearingAidId()));
        });

        assertProductsRolledBack(token);
        assertMembersRolledBack(token);
    }

    private ProductCreateRequest createRequest(
            String token,
            String status,
            String manufacturer,
            String modelName) {
        return new ProductCreateRequest(
                manufacturer,
                "통합상품-" + token,
                modelName,
                "BTE",
                "ProductService Oracle 통합 테스트",
                status);
    }

    private Product newProduct(String token, String status, String suffix) {
        Product product = new Product();
        product.setManufacturer("통합제조사-" + suffix);
        product.setProductName("통합상품-" + token + "-" + suffix);
        product.setModelName("MODEL-" + token + "-" + suffix);
        product.setHearingAidType("BTE");
        product.setDescription("통합 테스트 설명");
        product.setStatus(status);
        product.setCreatedAt(FIXTURE_TIME);
        product.setUpdatedAt(FIXTURE_TIME);
        return product;
    }

    private Member newMember(String token, String role, String suffix) {
        Member member = new Member();
        member.setLoginId("product_" + suffix + "_" + token);
        member.setPasswordHash("TEST_ONLY_SECRET_VALUE_NOT_USED_FOR_AUTHENTICATION");
        member.setMemberName("Product 통합 테스트 회원");
        member.setEmail("product_" + suffix + "_" + token + "@example.test");
        member.setRole(role);
        member.setCreatedAt(FIXTURE_TIME);
        member.setUpdatedAt(FIXTURE_TIME);
        return member;
    }

    private HearingAid newHearingAid(Long memberId, Long productId) {
        HearingAid hearingAid = new HearingAid();
        hearingAid.setMemberId(memberId);
        hearingAid.setProductId(productId);
        hearingAid.setManufacturer(null);
        hearingAid.setModelName(null);
        hearingAid.setNickname("Product 참조 검증");
        hearingAid.setEarSide("LEFT");
        hearingAid.setPurchaseDate(LocalDate.of(2026, 12, 1));
        hearingAid.setStatus("ACTIVE");
        hearingAid.setCreatedAt(FIXTURE_TIME);
        hearingAid.setUpdatedAt(FIXTURE_TIME);
        return hearingAid;
    }

    private void assertError(HttpStatus status, String reason, Runnable action) {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, action::run);
        assertEquals(status.value(), exception.getStatusCode().value());
        assertEquals(reason, exception.getReason());
    }

    private void inRollbackTransaction(Runnable action) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.executeWithoutResult(status -> {
            action.run();
            status.setRollbackOnly();
        });
    }

    private void assertProductsRolledBack(String token) {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            assertTrue(productRepository.findAll().stream()
                    .noneMatch(product -> product.getModelName().contains(token)));
        });
    }

    private void assertMembersRolledBack(String token) {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            assertTrue(memberRepository.findAll().stream()
                    .noneMatch(member -> member.getLoginId().contains(token)));
        });
    }

    private void verifyTestSchemaConnection() {
        try (var connection = dataSource.getConnection();
                var statement = connection.prepareStatement("""
                        SELECT USER,
                               SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA'),
                               SYS_CONTEXT('USERENV', 'CON_NAME')
                        FROM DUAL
                        """);
                var result = statement.executeQuery()) {
            assertTrue(result.next());
            assertEquals(TEST_DB_USERNAME, result.getString(1));
            assertEquals(TEST_DB_USERNAME, result.getString(2));
            assertEquals("FREEPDB1", result.getString(3));
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to verify the test-only Oracle schema", exception);
        }
    }

    private String token() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
}
