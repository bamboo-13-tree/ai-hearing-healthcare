package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.repository.*;
import kim.boot.hearinghealthcare.service.MemberService;

class MemberWithdrawalServiceTests {
    private final MemberRepository members = mock(MemberRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final RecommendationRepository recommendations = mock(RecommendationRepository.class);
    private final MlAnalysisResultRepository analyses = mock(MlAnalysisResultRepository.class);
    private final UserFeedbackRepository feedbacks = mock(UserFeedbackRepository.class);
    private final HearingAidUsageLogRepository usages = mock(HearingAidUsageLogRepository.class);
    private final HearingAidStatusLogRepository statuses = mock(HearingAidStatusLogRepository.class);
    private final HearingAidSettingRepository settings = mock(HearingAidSettingRepository.class);
    private final HearingAidRepository aids = mock(HearingAidRepository.class);
    private final HearingTestResultRepository results = mock(HearingTestResultRepository.class);
    private final HearingTestRepository tests = mock(HearingTestRepository.class);
    private final InquiryAnswerRepository answers = mock(InquiryAnswerRepository.class);
    private final InquiryRepository inquiries = mock(InquiryRepository.class);
    private final MemberService service = new MemberService(members, encoder, recommendations, analyses,
            feedbacks, usages, statuses, settings, aids, results, tests, answers, inquiries);

    @Test
    void rejectsMissingUnknownAndAdminBeforeAnyChildAccess() {
        Member admin = new Member();
        admin.setRole("ADMIN");
        when(members.findLockedByMemberId(2L)).thenReturn(Optional.of(admin));
        assertReason("UNAUTHENTICATED", () -> service.withdraw(null));
        assertReason("UNAUTHENTICATED", () -> service.withdraw(0L));
        assertReason("UNAUTHENTICATED", () -> service.withdraw(99L));
        assertReason("FORBIDDEN", () -> service.withdraw(2L));
        verify(members, never()).delete(any());
        verifyNoInteractions(encoder, recommendations, analyses, feedbacks, usages, statuses, settings,
                aids, results, tests, answers, inquiries);
    }

    @Test
    void emptyMemberUsesExactOrderedDeletesAndFlushesWithoutPasswordCheck() {
        Member member = user();
        service.withdraw(1L);
        var order = inOrder(members, recommendations, analyses, feedbacks, usages, statuses, settings,
                aids, results, tests, answers, inquiries);
        order.verify(members).findLockedByMemberId(1L);
        order.verify(recommendations).deleteAll(List.of());
        order.verify(recommendations).flush();
        order.verify(analyses).deleteAll(List.of());
        order.verify(analyses).flush();
        order.verify(feedbacks).deleteAll(List.of());
        order.verify(feedbacks).flush();
        order.verify(usages).deleteAll(List.of());
        order.verify(usages).flush();
        order.verify(statuses).deleteAll(List.of());
        order.verify(statuses).flush();
        order.verify(settings).deleteAll(List.of());
        order.verify(settings).flush();
        order.verify(aids).deleteAll(List.of());
        order.verify(aids).flush();
        order.verify(results).deleteAll(List.of());
        order.verify(results).flush();
        order.verify(tests).deleteAll(List.of());
        order.verify(tests).flush();
        order.verify(answers).deleteAll(List.of());
        order.verify(answers).flush();
        order.verify(inquiries).deleteAll(List.of());
        order.verify(inquiries).flush();
        order.verify(members).delete(member);
        order.verify(members).flush();
        verifyNoInteractions(encoder);
    }

    @Test
    void stopsAfterIntermediateFailureAndMapsOracleReferenceConflict() {
        user();
        doThrow(new DataIntegrityViolationException("fixture",
                new SQLException("fixture foreign key", "23000", 2292))).when(settings).flush();
        assertReason("RESOURCE_IN_USE", () -> service.withdraw(1L));
        verify(usages).flush();
        verify(statuses).flush();
        verify(aids, never()).deleteAll(any(Iterable.class));
        verify(members, never()).delete(any());
    }

    private Member user() {
        Member member = new Member();
        member.setRole("USER");
        when(members.findLockedByMemberId(1L)).thenReturn(Optional.of(member));
        return member;
    }

    private static void assertReason(String reason, org.junit.jupiter.api.function.Executable action) {
        assertEquals(reason, assertThrows(ResponseStatusException.class, action).getReason());
    }
}
