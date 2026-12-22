package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.dto.MemberCreateRequest;
import kim.boot.hearinghealthcare.dto.MemberEmailPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberPasswordPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberResponse;
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.repository.MemberRepository;
import kim.boot.hearinghealthcare.repository.*;
import kim.boot.hearinghealthcare.service.MemberService;
import tools.jackson.databind.json.JsonMapper;

class MemberServiceTests {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String VALID_PASSWORD = " Valid Password 15! ";

    private final MemberRepository memberRepository = mock(MemberRepository.class);
    private final PasswordEncoder passwordEncoder =
            new Argon2PasswordEncoder(16, 32, 1, 19456, 2);
    private final MemberService memberService =
            new MemberService(memberRepository, passwordEncoder,
                    mock(RecommendationRepository.class), mock(MlAnalysisResultRepository.class),
                    mock(UserFeedbackRepository.class), mock(HearingAidUsageLogRepository.class),
                    mock(HearingAidStatusLogRepository.class), mock(HearingAidSettingRepository.class),
                    mock(HearingAidRepository.class), mock(HearingTestResultRepository.class),
                    mock(HearingTestRepository.class), mock(InquiryAnswerRepository.class),
                    mock(InquiryRepository.class));

    @Test
    void createsUserWithNormalizedValuesAndArgon2idHash() {
        Member saved = responseMember(
                "member_01", "홍 길동", "user+test@example.com", "USER");
        when(memberRepository.save(any(Member.class))).thenReturn(saved);

        MemberResponse response = memberService.create(new MemberCreateRequest(
                "  Member_01  ",
                VALID_PASSWORD,
                VALID_PASSWORD,
                "  홍 길동  ",
                "  User+Test@Example.COM  "));

        ArgumentCaptor<Member> captor = ArgumentCaptor.forClass(Member.class);
        verify(memberRepository).save(captor.capture());
        Member created = captor.getValue();
        assertEquals("member_01", created.getLoginId());
        assertEquals("홍 길동", created.getMemberName());
        assertEquals("user+test@example.com", created.getEmail());
        assertEquals("USER", created.getRole());
        assertNotNull(created.getCreatedAt());
        assertEquals(created.getCreatedAt(), created.getUpdatedAt());
        assertNotEquals(VALID_PASSWORD, created.getPasswordHash());
        assertTrue(created.getPasswordHash().startsWith("$argon2id$v=19$"));
        assertTrue(passwordEncoder.matches(VALID_PASSWORD, created.getPasswordHash()));
        assertEquals("1", response.getMemberId());
    }

    @Test
    void validatesLoginIdBoundariesAndCharacters() {
        createWithoutSaving("abcd", "홍길동", "user@example.com", password(15));
        createWithoutSaving(repeat('a', 50), "홍길동", "user@example.com", password(15));

        assertInvalidCreate("abc", "홍길동", "user@example.com", password(15));
        assertInvalidCreate(repeat('a', 51), "홍길동", "user@example.com", password(15));
        for (String invalid : List.of("ab cd", "ab-cd", "한글id", "abc!")) {
            assertInvalidCreate(invalid, "홍길동", "user@example.com", password(15));
        }
    }

    @Test
    void validatesMemberNameBoundariesAndApprovedCharacters() {
        for (String valid : List.of("홍길동", "홍 길동", "John", "John Smith", "김John", "ㄱㄴㄷ", "ㅏㅑㅓ")) {
            createWithoutSaving("member_01", valid, "user@example.com", password(15));
        }
        createWithoutSaving("member_01", repeat('가', 50), "user@example.com", password(15));

        for (String invalid : List.of("", "   ", "홍길동123", "John!", "홍길동😀", "홍\t길동")) {
            assertInvalidCreate("member_01", invalid, "user@example.com", password(15));
        }
        assertInvalidCreate("member_01", repeat('가', 51), "user@example.com", password(15));
    }

    @Test
    void acceptsEveryApprovedEmailLocalCharacterAndNormalizesAsciiCase() {
        List<String> validEmails = List.of(
                "user@example.com",
                "user123@example.com",
                "USER123@example.com",
                "user.name@example.com",
                "user_name@example.com",
                "user%test@example.com",
                "user+test@example.com",
                "user-name@example.com",
                "user123@sub.example.com",
                "user123@my-domain.com");

        for (String email : validEmails) {
            createWithoutSaving("member_01", "홍길동", email, password(15));
        }
    }

    @Test
    void rejectsInvalidEmailLocalPartAndAtStructure() {
        for (String email : List.of(
                "user!name@example.com",
                "user#name@example.com",
                "user$name@example.com",
                "user&name@example.com",
                "user..name@example.com",
                ".user@example.com",
                "user.@example.com",
                "사용자@example.com",
                "user name@example.com",
                "user@@example.com",
                "@example.com",
                "user@")) {
            assertInvalidCreate("member_01", "홍길동", email, password(15));
        }
    }

    @Test
    void rejectsInvalidEmailDomainAndValidatesMaximumLength() {
        for (String email : List.of(
                "user@example",
                "user@example..com",
                "user@-example.com",
                "user@example-.com",
                "user@.example.com",
                "user@example.com.")) {
            assertInvalidCreate("member_01", "홍길동", email, password(15));
        }

        createWithoutSaving(
                "member_01", "홍길동", repeat('a', 242) + "@example.com", password(15));
        assertInvalidCreate(
                "member_01", "홍길동", repeat('a', 243) + "@example.com", password(15));
    }

    @Test
    void validatesPasswordCodePointBoundariesIncludingEmoji() {
        String fifteenCodePoints = emojiPassword(15);
        String oneHundredTwentyEightCodePoints = emojiPassword(128);
        String oneHundredTwentyNineCodePoints = emojiPassword(129);

        assertEquals(16, fifteenCodePoints.length());
        assertEquals(129, oneHundredTwentyEightCodePoints.length());
        createWithoutSaving("member_01", "홍길동", "user@example.com", fifteenCodePoints);
        createWithoutSaving(
                "member_01", "홍길동", "user@example.com", oneHundredTwentyEightCodePoints);

        assertInvalidCreate("member_01", "홍길동", "user@example.com", password(14));
        assertInvalidCreate(
                "member_01", "홍길동", "user@example.com", oneHundredTwentyNineCodePoints);
    }

    @Test
    void rejectsMalformedSurrogatesAndPreservesValidUnicode() {
        assertInvalidCreate("member_01", "홍길동", "user@example.com", password(14) + "\uD800");
        assertInvalidCreate("member_01", "홍길동", "user@example.com", password(14) + "\uDC00");
        assertInvalidCreate("member_01", "홍길동", "user@example.com", password(14) + "\uD800A");

        String valid = " Aa\u030A한글😀 Password123! ";
        createWithoutSaving("member_01", "홍길동", "user@example.com", valid);
    }

    @Test
    void rejectsEachApprovedWhitespaceAndMixedWhitespaceOnlyPasswords() {
        char[] whitespace = {
                0x0009, 0x000A, 0x000B, 0x000C, 0x000D, '\u0020',
                '\u0085', '\u00A0', '\u1680', '\u2000', '\u2001', '\u2002',
                '\u2003', '\u2004', '\u2005', '\u2006', '\u2007', '\u2008',
                '\u2009', '\u200A', '\u2028', '\u2029', '\u202F', '\u205F',
                '\u3000'
        };

        for (char current : whitespace) {
            assertInvalidCreate(
                    "member_01", "홍길동", "user@example.com", repeat(current, 15));
        }

        String mixed = "";
        for (int index = 0; index < whitespace.length; index++) {
            mixed = mixed + whitespace[index];
        }
        assertInvalidCreate("member_01", "홍길동", "user@example.com", mixed);
        createWithoutSaving(
                "member_01", "홍길동", "user@example.com", repeat('\u00A0', 14) + "A");
    }

    @Test
    void rejectsPasswordConfirmationMismatchAndDuplicateMemberValues() {
        assertCode("INVALID_VALUE", () -> memberService.create(new MemberCreateRequest(
                "member_01", VALID_PASSWORD, VALID_PASSWORD + "x", "홍길동", "user@example.com")));

        when(memberRepository.existsByLoginId("member_01")).thenReturn(true);
        assertCode("DUPLICATE_LOGIN_ID", () -> memberService.create(validCreateRequest()));

        when(memberRepository.existsByLoginId("member_01")).thenReturn(false);
        when(memberRepository.existsByEmail("user@example.com")).thenReturn(true);
        assertCode("DUPLICATE_EMAIL", () -> memberService.create(validCreateRequest()));
    }

    @Test
    void getsMemberAndRejectsMissingUnknownOrForbiddenActor() {
        Member user = responseMember("member_01", "홍길동", "user@example.com", "USER");
        when(memberRepository.findById(1L)).thenReturn(Optional.of(user));
        assertEquals("member_01", memberService.getMe(1L).getLoginId());

        assertCode("UNAUTHENTICATED", () -> memberService.getMe(null));
        assertCode("UNAUTHENTICATED", () -> memberService.getMe(0L));
        assertCode("UNAUTHENTICATED", () -> memberService.getMe(-1L));
        when(memberRepository.findById(2L)).thenReturn(Optional.empty());
        assertCode("UNAUTHENTICATED", () -> memberService.getMe(2L));

        Member admin = responseMember("admin_01", "관리자", "admin@example.com", "ADMIN");
        when(memberRepository.findById(4L)).thenReturn(Optional.of(admin));
        assertEquals("ADMIN", memberService.getMe(4L).getRole());

        Member forbidden = responseMember("member_01", "홍길동", "user@example.com", "GUEST");
        when(memberRepository.findById(3L)).thenReturn(Optional.of(forbidden));
        assertCode("FORBIDDEN", () -> memberService.getMe(3L));
    }

    @Test
    void changesMemberNameButDoesNotSaveNoOpPatch() {
        LocalDateTime originalUpdatedAt = LocalDateTime.of(2026, 12, 22, 10, 0);
        Member noOp = statefulMember(
                "member_01", "홍길동", "user@example.com", "USER", originalUpdatedAt);
        when(memberRepository.findLockedByMemberId(1L)).thenReturn(Optional.of(noOp));

        MemberResponse noOpResponse = memberService.patch(
                1L, MemberPatchRequest.fromJson(JSON.createObjectNode().put("member_name", " 홍길동 ")));
        assertEquals("홍길동", noOpResponse.getMemberName());
        assertEquals(originalUpdatedAt, noOpResponse.getUpdatedAt());
        verify(memberRepository, never()).save(noOp);
        verify(noOp, never()).setUpdatedAt(any(LocalDateTime.class));

        when(memberRepository.save(noOp)).thenReturn(noOp);
        MemberResponse changedResponse = memberService.patch(
                1L, MemberPatchRequest.fromJson(JSON.createObjectNode().put("member_name", " 김 John ")));
        ArgumentCaptor<Member> savedCaptor = ArgumentCaptor.forClass(Member.class);
        verify(noOp).setMemberName("김 John");
        verify(memberRepository).save(savedCaptor.capture());
        assertEquals(noOp, savedCaptor.getValue());
        assertEquals("김 John", savedCaptor.getValue().getMemberName());
        assertEquals("김 John", changedResponse.getMemberName());
        assertNotEquals(originalUpdatedAt, changedResponse.getUpdatedAt());
    }

    @Test
    void changesEmailButDoesNotSaveNormalizedNoOpAndRejectsDuplicate() {
        LocalDateTime originalUpdatedAt = LocalDateTime.of(2026, 12, 22, 10, 0);
        Member member = statefulMember(
                "member_01", "홍길동", "user@example.com", "USER", originalUpdatedAt);
        when(memberRepository.findLockedByMemberId(1L)).thenReturn(Optional.of(member));

        MemberResponse noOp = memberService.changeEmail(
                1L, new MemberEmailPatchRequest(" USER@EXAMPLE.COM "));
        assertEquals("user@example.com", noOp.getEmail());
        assertEquals(originalUpdatedAt, noOp.getUpdatedAt());
        verify(memberRepository, never()).existsByEmail("user@example.com");
        verify(memberRepository, never()).save(member);
        verify(member, never()).setUpdatedAt(any(LocalDateTime.class));

        when(memberRepository.existsByEmail("other@example.com")).thenReturn(true);
        assertCode("DUPLICATE_EMAIL", () -> memberService.changeEmail(
                1L, new MemberEmailPatchRequest("other@example.com")));

        when(memberRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(memberRepository.save(member)).thenReturn(member);
        MemberResponse changedResponse = memberService.changeEmail(
                1L, new MemberEmailPatchRequest("NEW@EXAMPLE.COM"));
        ArgumentCaptor<Member> savedCaptor = ArgumentCaptor.forClass(Member.class);
        verify(member).setEmail("new@example.com");
        verify(memberRepository).save(savedCaptor.capture());
        assertEquals(member, savedCaptor.getValue());
        assertEquals("new@example.com", savedCaptor.getValue().getEmail());
        assertEquals("new@example.com", changedResponse.getEmail());
        assertNotEquals(originalUpdatedAt, changedResponse.getUpdatedAt());
    }

    @Test
    void rejectsInvalidNewPasswordPathsWithoutChangingStoredHashOrTimestamp() {
        String currentPassword = "Current Password 15!";
        String currentHash = passwordEncoder.encode(currentPassword);
        Member member = statefulMember(
                "member_01",
                "홍길동",
                "user@example.com",
                "USER",
                LocalDateTime.of(2026, 12, 22, 10, 0));
        when(member.getPasswordHash()).thenReturn(currentHash);
        when(memberRepository.findLockedByMemberId(1L)).thenReturn(Optional.of(member));

        assertCode("INVALID_VALUE", () -> memberService.changePassword(
                1L,
                new MemberPasswordPatchRequest(currentPassword, password(14), password(14))));
        assertCode("INVALID_VALUE", () -> memberService.changePassword(
                1L,
                new MemberPasswordPatchRequest(currentPassword, password(129), password(129))));
        assertCode("INVALID_VALUE", () -> memberService.changePassword(
                1L,
                new MemberPasswordPatchRequest(
                        currentPassword,
                        "New Password Value 15!",
                        "different confirmation")));

        assertEquals(currentHash, member.getPasswordHash());
        verify(member, never()).setPasswordHash(any(String.class));
        verify(member, never()).setUpdatedAt(any(LocalDateTime.class));
        verify(memberRepository, never()).save(member);
    }

    @Test
    void changesPasswordWithArgon2idAndRejectsInvalidCredentialsAndSamePassword() {
        String currentPassword = "Current Password 15!";
        LocalDateTime originalUpdatedAt = LocalDateTime.of(2026, 12, 22, 10, 0);
        Member member = statefulMember(
                "member_01", "홍길동", "user@example.com", "USER", originalUpdatedAt);
        when(member.getPasswordHash()).thenReturn(passwordEncoder.encode(currentPassword));
        when(memberRepository.findLockedByMemberId(1L)).thenReturn(Optional.of(member));
        when(memberRepository.save(member)).thenReturn(member);

        assertCode("INVALID_CREDENTIALS", () -> memberService.changePassword(
                1L,
                new MemberPasswordPatchRequest(
                        "wrong password value",
                        "New Password Value 15!",
                        "New Password Value 15!")));
        assertCode("INVALID_VALUE", () -> memberService.changePassword(
                1L,
                new MemberPasswordPatchRequest(
                        currentPassword,
                        currentPassword,
                        currentPassword)));

        String newPassword = " New Password 한글😀 15! ";
        memberService.changePassword(
                1L,
                new MemberPasswordPatchRequest(
                        currentPassword,
                        newPassword,
                        newPassword));

        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        verify(member).setPasswordHash(hashCaptor.capture());
        assertTrue(passwordEncoder.matches(newPassword, hashCaptor.getValue()));
        assertFalse(passwordEncoder.matches(newPassword.trim(), hashCaptor.getValue()));
        verify(member).setUpdatedAt(any(LocalDateTime.class));
        assertNotEquals(originalUpdatedAt, member.getUpdatedAt());
        verify(memberRepository).save(member);
    }

    private void createWithoutSaving(
            String loginId,
            String memberName,
            String email,
            String password) {
        Member saved = responseMember("member_01", memberName.trim(), email.trim(), "USER");
        when(memberRepository.save(any(Member.class))).thenReturn(saved);
        memberService.create(new MemberCreateRequest(
                loginId, password, password, memberName, email));
    }

    private void assertInvalidCreate(
            String loginId,
            String memberName,
            String email,
            String password) {
        assertCode("INVALID_VALUE", () -> memberService.create(new MemberCreateRequest(
                loginId, password, password, memberName, email)));
    }

    private MemberCreateRequest validCreateRequest() {
        return new MemberCreateRequest(
                "member_01",
                VALID_PASSWORD,
                VALID_PASSWORD,
                "홍길동",
                "user@example.com");
    }

    private Member responseMember(
            String loginId,
            String memberName,
            String email,
            String role) {
        Member member = mock(Member.class);
        when(member.getMemberId()).thenReturn(1L);
        when(member.getLoginId()).thenReturn(loginId);
        when(member.getMemberName()).thenReturn(memberName);
        when(member.getEmail()).thenReturn(email);
        when(member.getRole()).thenReturn(role);
        when(member.getCreatedAt()).thenReturn(LocalDateTime.of(2026, 12, 22, 10, 0));
        when(member.getUpdatedAt()).thenReturn(LocalDateTime.of(2026, 12, 22, 10, 0));
        return member;
    }

    private Member statefulMember(
            String loginId,
            String memberName,
            String email,
            String role,
            LocalDateTime updatedAt) {
        Member member = mock(Member.class);
        String[] currentMemberName = {memberName};
        String[] currentEmail = {email};
        LocalDateTime[] currentUpdatedAt = {updatedAt};

        when(member.getMemberId()).thenReturn(1L);
        when(member.getLoginId()).thenReturn(loginId);
        when(member.getMemberName()).thenAnswer(invocation -> currentMemberName[0]);
        when(member.getEmail()).thenAnswer(invocation -> currentEmail[0]);
        when(member.getRole()).thenReturn(role);
        when(member.getCreatedAt()).thenReturn(LocalDateTime.of(2026, 12, 22, 10, 0));
        when(member.getUpdatedAt()).thenAnswer(invocation -> currentUpdatedAt[0]);
        doAnswer(invocation -> {
            currentMemberName[0] = invocation.getArgument(0);
            return null;
        }).when(member).setMemberName(any(String.class));
        doAnswer(invocation -> {
            currentEmail[0] = invocation.getArgument(0);
            return null;
        }).when(member).setEmail(any(String.class));
        doAnswer(invocation -> {
            currentUpdatedAt[0] = invocation.getArgument(0);
            return null;
        }).when(member).setUpdatedAt(any(LocalDateTime.class));
        return member;
    }

    private String password(int codePoints) {
        if (codePoints <= 0) {
            return "";
        }
        return repeat('A', codePoints - 1) + "!";
    }

    private String emojiPassword(int codePoints) {
        return repeat('A', codePoints - 1) + "😀";
    }

    private String repeat(char value, int count) {
        String result = "";
        for (int index = 0; index < count; index++) {
            result = result + value;
        }
        return result;
    }

    private void assertCode(String expectedCode, Runnable action) {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                action::run);
        assertEquals(expectedCode, exception.getReason());
    }
}
