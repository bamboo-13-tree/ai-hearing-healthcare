package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import javax.sql.DataSource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityManager;
import kim.boot.hearinghealthcare.dto.MemberCreateRequest;
import kim.boot.hearinghealthcare.dto.MemberEmailPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberPasswordPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberResponse;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.repository.MemberRepository;
import kim.boot.hearinghealthcare.service.MemberService;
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
class MemberServiceOracleIntegrationTests {

    private static final String TEST_DB_URL =
            "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    private static final String TEST_DB_USERNAME = "HEARINGHEALTHCARE_TEST";
    private static final String RUN_PREFIX = "m47_"
            + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    private static final String INITIAL_PASSWORD = "Initial Password 15!";
    private static final String CHANGED_PASSWORD = "Changed Password 15!";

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
    @Autowired private MemberService memberService;
    @Autowired private MemberRepository memberRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private Set<Long> memberIdsBeforeTest;

    @BeforeEach
    void captureExistingMembers() {
        verifyTestSchemaConnection();
        memberIdsBeforeTest = currentMemberIds();
    }

    @AfterEach
    void removeOnlyThisRunFixturesAndVerifyExistingMembers() {
        requiresNew().executeWithoutResult(status -> {
            verifyTestSchemaConnection();
            memberRepository.findAll().stream()
                    .filter(member -> member.getLoginId().startsWith(RUN_PREFIX))
                    .forEach(memberRepository::delete);
            memberRepository.flush();
        });
        assertEquals(memberIdsBeforeTest, currentMemberIds());
        assertTrue(memberRepository.findAll().stream()
                .noneMatch(member -> member.getLoginId().startsWith(RUN_PREFIX)));
    }

    @Test
    void createsCommittedMemberWithNormalizedValuesAndArgon2idHash() {
        String token = token();
        String rawLoginId = "  " + token.toUpperCase() + "  ";
        String rawEmail = "  " + token.toUpperCase() + "@EXAMPLE.TEST  ";

        MemberResponse created = memberService.create(new MemberCreateRequest(
                rawLoginId, INITIAL_PASSWORD, INITIAL_PASSWORD,
                "  통합 회원  ", rawEmail));

        Member stored = requiresNew().execute(status -> {
            verifyTestSchemaConnection();
            entityManager.clear();
            return memberRepository.findById(Long.valueOf(created.getMemberId())).orElseThrow();
        });

        assertNotNull(stored.getMemberId());
        assertEquals(token, stored.getLoginId());
        assertEquals(token + "@example.test", stored.getEmail());
        assertEquals("통합 회원", stored.getMemberName());
        assertEquals("USER", stored.getRole());
        assertNotNull(stored.getCreatedAt());
        assertEquals(stored.getCreatedAt(), stored.getUpdatedAt());
        assertTrue(stored.getPasswordHash().startsWith("$argon2id$v=19$m=19456,t=2,p=1$"));
        assertTrue(stored.getPasswordHash().length() <= 255);
        assertNotEquals(INITIAL_PASSWORD, stored.getPasswordHash());
        assertTrue(passwordEncoder.matches(INITIAL_PASSWORD, stored.getPasswordHash()));
        assertEquals(created.getMemberId(), memberService.getMe(stored.getMemberId()).getMemberId());
    }

    @Test
    void updatesNameAndEmailAndKeepsTimestampForNormalizedNoOp() {
        Member member = createCommittedMember(token());
        LocalDateTime createdAt = member.getCreatedAt();
        LocalDateTime initialUpdatedAt = member.getUpdatedAt();

        MemberResponse patched = memberService.patch(
                member.getMemberId(), nameRequest("  변경 회원  "));
        assertEquals("변경 회원", patched.getMemberName());
        assertTrue(patched.getUpdatedAt().isAfter(initialUpdatedAt));

        MemberResponse nameNoOp = memberService.patch(
                member.getMemberId(), nameRequest("  변경 회원  "));
        assertEquals(patched.getUpdatedAt(), nameNoOp.getUpdatedAt());

        String changedEmail = member.getLoginId() + ".changed@example.test";
        MemberResponse emailChanged = memberService.changeEmail(
                member.getMemberId(), new MemberEmailPatchRequest(
                        "  " + changedEmail.toUpperCase() + "  "));
        assertEquals(changedEmail, emailChanged.getEmail());
        assertTrue(emailChanged.getUpdatedAt().isAfter(nameNoOp.getUpdatedAt()));

        MemberResponse emailNoOp = memberService.changeEmail(
                member.getMemberId(), new MemberEmailPatchRequest(
                        "  " + changedEmail.toUpperCase() + "  "));
        assertEquals(emailChanged.getUpdatedAt(), emailNoOp.getUpdatedAt());

        Member stored = findCommitted(member.getMemberId());
        assertEquals(createdAt, stored.getCreatedAt());
        assertEquals(emailChanged.getUpdatedAt(), stored.getUpdatedAt());
        assertEquals("변경 회원", stored.getMemberName());
        assertEquals(changedEmail, stored.getEmail());
    }

    @Test
    void enforcesBusinessDuplicatesIdsRolesAndPasswordFailureAtomicity() {
        Member first = createCommittedMember(token());
        Member second = createCommittedMember(token());

        assertError(HttpStatus.CONFLICT, "DUPLICATE_LOGIN_ID",
                () -> memberService.create(new MemberCreateRequest(
                        first.getLoginId().toUpperCase(), INITIAL_PASSWORD, INITIAL_PASSWORD,
                        "중복 회원", token() + "@example.test")));
        assertError(HttpStatus.CONFLICT, "DUPLICATE_EMAIL",
                () -> memberService.create(new MemberCreateRequest(
                        token(), INITIAL_PASSWORD, INITIAL_PASSWORD,
                        "중복 회원", first.getEmail().toUpperCase())));
        assertError(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED",
                () -> memberService.getMe(0L));
        assertError(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED",
                () -> memberService.getMe(Long.MAX_VALUE));

        Member admin = createCommittedMember(token());
        requiresNew().executeWithoutResult(status -> {
            Member stored = memberRepository.findById(admin.getMemberId()).orElseThrow();
            stored.setRole("ADMIN");
            memberRepository.flush();
        });
        assertEquals("ADMIN", memberService.getMe(admin.getMemberId()).getRole());

        String originalHash = findCommitted(first.getMemberId()).getPasswordHash();
        LocalDateTime originalUpdatedAt = findCommitted(first.getMemberId()).getUpdatedAt();
        assertError(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS",
                () -> memberService.changePassword(first.getMemberId(),
                        new MemberPasswordPatchRequest(
                                "Wrong Current Password 15!",
                                CHANGED_PASSWORD, CHANGED_PASSWORD)));
        assertError(HttpStatus.BAD_REQUEST, "INVALID_VALUE",
                () -> memberService.changePassword(first.getMemberId(),
                        new MemberPasswordPatchRequest(
                                INITIAL_PASSWORD,
                                CHANGED_PASSWORD, "Different Password 15!")));
        Member unchanged = findCommitted(first.getMemberId());
        assertEquals(originalHash, unchanged.getPasswordHash());
        assertEquals(originalUpdatedAt, unchanged.getUpdatedAt());

        memberService.changePassword(first.getMemberId(),
                new MemberPasswordPatchRequest(
                        INITIAL_PASSWORD, CHANGED_PASSWORD, CHANGED_PASSWORD));
        Member changed = findCommitted(first.getMemberId());
        assertNotEquals(originalHash, changed.getPasswordHash());
        assertFalse(passwordEncoder.matches(INITIAL_PASSWORD, changed.getPasswordHash()));
        assertTrue(passwordEncoder.matches(CHANGED_PASSWORD, changed.getPasswordHash()));
        assertTrue(changed.getUpdatedAt().isAfter(originalUpdatedAt));

        assertNotNull(second.getMemberId());
    }

    @Test
    void distinguishesServicePrecheckFromActualOracleUniqueConstraint() {
        Member existing = createCommittedMember(token());

        assertError(HttpStatus.CONFLICT, "DUPLICATE_LOGIN_ID",
                () -> memberService.create(new MemberCreateRequest(
                        existing.getLoginId(), INITIAL_PASSWORD, INITIAL_PASSWORD,
                        "사전 검사", token() + "@example.test")));

        String uniqueEmail = token() + "@example.test";
        assertThrows(DataIntegrityViolationException.class,
                () -> requiresNew().executeWithoutResult(status -> {
                    Member duplicate = newMember(existing.getLoginId(), uniqueEmail, "USER");
                    memberRepository.saveAndFlush(duplicate);
                }));
        assertFalse(memberRepository.existsByEmail(uniqueEmail));
    }

    @Test
    void rollsBackServiceCreationAfterExceptionAndAllowsIndependentReadAfterCommit() {
        String committedLogin = token();
        Member committed = createCommittedMember(committedLogin);
        assertEquals(committedLogin,
                requiresNew().execute(status -> memberRepository
                        .findById(committed.getMemberId()).orElseThrow().getLoginId()));

        String rolledBackLogin = token();
        assertThrows(ForcedRollbackException.class,
                () -> requiresNew().executeWithoutResult(status -> {
                    memberService.create(createRequest(rolledBackLogin));
                    memberRepository.flush();
                    throw new ForcedRollbackException();
                }));
        assertFalse(memberRepository.existsByLoginId(rolledBackLogin));
    }

    @Test
    void serializesPessimisticUpdatesInIndependentTransactions() throws Exception {
        Member member = createCommittedMember(token());
        CountDownLatch firstUpdated = new CountDownLatch(1);
        CountDownLatch releaseFirst = new CountDownLatch(1);
        CountDownLatch secondAcquired = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<?> first = executor.submit(() -> requiresNew().executeWithoutResult(status -> {
                memberService.patch(member.getMemberId(), nameRequest("첫 번째 회원"));
                memberRepository.flush();
                firstUpdated.countDown();
                await(releaseFirst);
            }));
            assertTrue(firstUpdated.await(5, TimeUnit.SECONDS));

            Future<?> second = executor.submit(() -> requiresNew().executeWithoutResult(status -> {
                memberService.patch(member.getMemberId(), nameRequest("두 번째 회원"));
                memberRepository.flush();
                secondAcquired.countDown();
            }));
            assertFalse(secondAcquired.await(500, TimeUnit.MILLISECONDS));

            releaseFirst.countDown();
            first.get(5, TimeUnit.SECONDS);
            assertTrue(secondAcquired.await(5, TimeUnit.SECONDS));
            second.get(5, TimeUnit.SECONDS);
            assertEquals("두 번째 회원", findCommitted(member.getMemberId()).getMemberName());
        } finally {
            releaseFirst.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void permitsOnlyOneWinnerForConcurrentDuplicateCreateRequests() throws Exception {
        String sharedLogin = token();
        String sharedEmail = sharedLogin + "@example.test";
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger();
        AtomicInteger expectedFailures = new AtomicInteger();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<?> first = executor.submit(() -> runCompetingCreate(
                    sharedLogin, sharedEmail, ready, start, successes, expectedFailures));
            Future<?> second = executor.submit(() -> runCompetingCreate(
                    sharedLogin, sharedEmail, ready, start, successes, expectedFailures));
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            first.get(10, TimeUnit.SECONDS);
            second.get(10, TimeUnit.SECONDS);
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }

        assertEquals(1, successes.get());
        assertEquals(1, expectedFailures.get());
        assertEquals(1, memberRepository.findAll().stream()
                .filter(member -> member.getLoginId().equals(sharedLogin))
                .count());
    }

    private void runCompetingCreate(
            String loginId,
            String email,
            CountDownLatch ready,
            CountDownLatch start,
            AtomicInteger successes,
            AtomicInteger expectedFailures) {
        ready.countDown();
        await(start);
        try {
            memberService.create(new MemberCreateRequest(
                    loginId, INITIAL_PASSWORD, INITIAL_PASSWORD,
                    "경쟁 회원", email));
            successes.incrementAndGet();
        } catch (ResponseStatusException exception) {
            if (exception.getStatusCode() == HttpStatus.CONFLICT) {
                expectedFailures.incrementAndGet();
                return;
            }
            throw exception;
        } catch (DataIntegrityViolationException exception) {
            expectedFailures.incrementAndGet();
        }
    }

    private Member createCommittedMember(String loginId) {
        MemberResponse response = memberService.create(createRequest(loginId));
        return findCommitted(Long.valueOf(response.getMemberId()));
    }

    private MemberCreateRequest createRequest(String loginId) {
        return new MemberCreateRequest(
                loginId, INITIAL_PASSWORD, INITIAL_PASSWORD,
                "통합 회원", loginId + "@example.test");
    }

    private Member newMember(String loginId, String email, String role) {
        Member member = new Member();
        member.setLoginId(loginId);
        member.setPasswordHash(passwordEncoder.encode(INITIAL_PASSWORD));
        member.setMemberName("제약 회원");
        member.setEmail(email);
        member.setRole(role);
        LocalDateTime now = LocalDateTime.now().withNano(123456000);
        member.setCreatedAt(now);
        member.setUpdatedAt(now);
        return member;
    }

    private MemberPatchRequest nameRequest(String memberName) {
        ObjectNode input = JsonNodeFactory.instance.objectNode();
        input.put("member_name", memberName);
        return MemberPatchRequest.fromJson(input);
    }

    private Member findCommitted(Long memberId) {
        return requiresNew().execute(status -> {
            entityManager.clear();
            return memberRepository.findById(memberId).orElseThrow();
        });
    }

    private Set<Long> currentMemberIds() {
        return requiresNew().execute(status -> {
            Set<Long> ids = new HashSet<>();
            memberRepository.findAll().forEach(member -> ids.add(member.getMemberId()));
            return ids;
        });
    }

    private TransactionTemplate requiresNew() {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        template.setTimeout(10);
        return template;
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
            throw new IllegalStateException("Test-only Oracle schema verification failed", exception);
        }
    }

    private void assertError(
            HttpStatus status,
            String reason,
            Runnable action) {
        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class, action::run);
        assertEquals(status, exception.getStatusCode());
        assertEquals(reason, exception.getReason());
    }

    private void await(CountDownLatch latch) {
        try {
            assertTrue(latch.await(5, TimeUnit.SECONDS));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Member Oracle test thread was interrupted", exception);
        }
    }

    private String token() {
        return RUN_PREFIX + "_" + UUID.randomUUID()
                .toString().replace("-", "").substring(0, 8);
    }

    private static final class ForcedRollbackException extends RuntimeException {
    }
}
