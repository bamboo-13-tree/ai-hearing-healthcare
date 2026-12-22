package kim.boot.hearinghealthcare.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.dto.MemberCreateRequest;
import kim.boot.hearinghealthcare.dto.MemberEmailPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberPasswordPatchRequest;
import kim.boot.hearinghealthcare.dto.MemberResponse;
import kim.boot.hearinghealthcare.entity.*;
import kim.boot.hearinghealthcare.repository.*;

@Service
public class MemberService {

    private static final String USER = "USER";
    private static final String ADMIN = "ADMIN";
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Seoul");

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final RecommendationRepository recommendations;
    private final MlAnalysisResultRepository analyses;
    private final UserFeedbackRepository feedbacks;
    private final HearingAidUsageLogRepository usages;
    private final HearingAidStatusLogRepository statuses;
    private final HearingAidSettingRepository settings;
    private final HearingAidRepository aids;
    private final HearingTestResultRepository testResults;
    private final HearingTestRepository hearingTests;
    private final InquiryAnswerRepository answers;
    private final InquiryRepository inquiries;

    public MemberService(
            MemberRepository memberRepository,
            PasswordEncoder passwordEncoder,
            RecommendationRepository recommendations,
            MlAnalysisResultRepository analyses,
            UserFeedbackRepository feedbacks,
            HearingAidUsageLogRepository usages,
            HearingAidStatusLogRepository statuses,
            HearingAidSettingRepository settings,
            HearingAidRepository aids,
            HearingTestResultRepository testResults,
            HearingTestRepository hearingTests,
            InquiryAnswerRepository answers,
            InquiryRepository inquiries) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.recommendations = recommendations;
        this.analyses = analyses;
        this.feedbacks = feedbacks;
        this.usages = usages;
        this.statuses = statuses;
        this.settings = settings;
        this.aids = aids;
        this.testResults = testResults;
        this.hearingTests = hearingTests;
        this.answers = answers;
        this.inquiries = inquiries;
    }

    @Transactional
    public MemberResponse create(MemberCreateRequest request) {
        if (request == null) {
            throw invalidValue();
        }

        String loginId = normalizeLoginId(request.getLoginId());
        String memberName = normalizeMemberName(request.getMemberName());
        String email = normalizeEmail(request.getEmail());
        validateNewPassword(request.getPassword(), request.getPasswordConfirm());

        if (memberRepository.existsByLoginId(loginId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "DUPLICATE_LOGIN_ID");
        }
        if (memberRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "DUPLICATE_EMAIL");
        }

        Member member = new Member();
        member.setLoginId(loginId);
        member.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        member.setMemberName(memberName);
        member.setEmail(email);
        member.setRole(USER);

        LocalDateTime now = now();
        member.setCreatedAt(now);
        member.setUpdatedAt(now);
        return toResponse(memberRepository.save(member));
    }

    @Transactional(readOnly = true)
    public MemberResponse getMe(Long memberId) {
        return toResponse(requireMember(memberId, false));
    }

    @Transactional
    public MemberResponse patch(Long memberId, MemberPatchRequest request) {
        if (request == null || !request.hasMemberName()) {
            throw invalidValue();
        }

        Member member = requireMember(memberId, true);
        String memberName = normalizeMemberName(request.getMemberName());
        if (memberName.equals(member.getMemberName())) {
            return toResponse(member);
        }

        member.setMemberName(memberName);
        member.setUpdatedAt(now());
        return toResponse(memberRepository.save(member));
    }

    @Transactional
    public void changePassword(Long memberId, MemberPasswordPatchRequest request) {
        if (request == null || request.getCurrentPassword() == null) {
            throw invalidValue();
        }

        Member member = requireMember(memberId, true);
        if (!isValidUnicode(request.getCurrentPassword())
                || !passwordEncoder.matches(
                        request.getCurrentPassword(),
                        member.getPasswordHash())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "INVALID_CREDENTIALS");
        }

        validateNewPassword(request.getNewPassword(), request.getNewPasswordConfirm());
        if (passwordEncoder.matches(request.getNewPassword(), member.getPasswordHash())) {
            throw invalidValue();
        }

        member.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        member.setUpdatedAt(now());
        memberRepository.save(member);
    }

    @Transactional
    public MemberResponse changeEmail(Long memberId, MemberEmailPatchRequest request) {
        if (request == null) {
            throw invalidValue();
        }

        Member member = requireMember(memberId, true);
        String email = normalizeEmail(request.getEmail());
        if (email.equals(member.getEmail())) {
            return toResponse(member);
        }
        if (memberRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "DUPLICATE_EMAIL");
        }

        member.setEmail(email);
        member.setUpdatedAt(now());
        return toResponse(memberRepository.save(member));
    }

    @Transactional
    public void withdraw(Long memberId) {
        Member member = requireMember(memberId, true);
        if (!USER.equals(member.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN");
        }

        // The Member lock serializes this operation with every USER write. Lock the
        // parents in ID order before reading children, including admin-managed rows.
        List<HearingAid> ownedAids = aids.findByMemberId(memberId).stream()
                .sorted(Comparator.comparing(HearingAid::getHearingAidId))
                .map(row -> aids.findLockedByHearingAidId(row.getHearingAidId())
                        .filter(locked -> memberId.equals(locked.getMemberId()))
                        .orElseThrow(MemberService::resourceInUse))
                .toList();
        Set<Long> aidIds = ownedAids.stream().map(HearingAid::getHearingAidId).collect(Collectors.toSet());
        List<MlAnalysisResult> ownedAnalyses = analyses.findByMemberId(memberId).stream()
                .sorted(Comparator.comparing(MlAnalysisResult::getAnalysisId))
                .map(row -> analyses.findLockedByAnalysisId(row.getAnalysisId())
                        .filter(locked -> memberId.equals(locked.getMemberId()))
                        .orElseThrow(MemberService::resourceInUse))
                .toList();
        List<HearingTest> ownedTests = hearingTests.findByMemberIdOrderByTestDateDesc(memberId).stream()
                .sorted(Comparator.comparing(HearingTest::getHearingTestId))
                .map(row -> hearingTests.findLockedByHearingTestId(row.getHearingTestId())
                        .filter(locked -> memberId.equals(locked.getMemberId()))
                        .orElseThrow(MemberService::resourceInUse))
                .toList();
        List<Inquiry> ownedInquiries = inquiries.findByMemberId(memberId).stream()
                .sorted(Comparator.comparing(Inquiry::getInquiryId))
                .map(row -> inquiries.findLockedByInquiryId(row.getInquiryId())
                        .filter(locked -> memberId.equals(locked.getMemberId()))
                        .orElseThrow(MemberService::resourceInUse))
                .toList();

        List<HearingAidSetting> ownedSettings = new ArrayList<>();
        List<UserFeedback> ownedFeedbacks = new ArrayList<>();
        List<HearingAidUsageLog> ownedUsages = new ArrayList<>();
        List<HearingAidStatusLog> ownedStatuses = new ArrayList<>();
        for (HearingAid aid : ownedAids) {
            Long aidId = aid.getHearingAidId();
            ownedSettings.addAll(settings.findByHearingAidIdOrderBySettingAtDescSettingIdDesc(aidId));
            ownedFeedbacks.addAll(feedbacks.findByHearingAidId(aidId));
            ownedUsages.addAll(usages.findByHearingAidId(aidId));
            ownedStatuses.addAll(statuses.findByHearingAidIdOrderByMeasuredAtDesc(aidId));
        }
        List<Recommendation> ownedRecommendations = new ArrayList<>();
        for (MlAnalysisResult analysis : ownedAnalyses) {
            Long aidId = analysis.getHearingAidId();
            if (aidId != null && !aidIds.contains(aidId)) throw resourceInUse();
            recommendations.findByAnalysisId(analysis.getAnalysisId()).ifPresent(row -> {
                if (aidId == null || !Objects.equals(aidId, row.getHearingAidId())
                        || row.getSettingId() != null && ownedSettings.stream().noneMatch(setting ->
                                row.getSettingId().equals(setting.getSettingId())
                                        && aidId.equals(setting.getHearingAidId()))) {
                    throw resourceInUse();
                }
                ownedRecommendations.add(row);
            });
        }

        List<HearingTestResult> ownedResults = new ArrayList<>();
        for (HearingTest test : ownedTests) {
            ownedResults.addAll(testResults.findByHearingTestId(test.getHearingTestId()));
        }
        List<InquiryAnswer> ownedAnswers = new ArrayList<>();
        for (Inquiry inquiry : ownedInquiries) {
            // The answer author is the administrator. Ownership follows the inquiry.
            answers.findLockedByInquiryId(inquiry.getInquiryId()).ifPresent(ownedAnswers::add);
        }

        // Flush each ordered table operation so its FK-safe order is enforced by Oracle.
        // A conflicting external reference must abort the entire transaction.
        try {
            ownedRecommendations.sort(Comparator.comparing(Recommendation::getRecommendationId));
            recommendations.deleteAll(ownedRecommendations);
            recommendations.flush();
            analyses.deleteAll(ownedAnalyses);
            analyses.flush();
            ownedFeedbacks.sort(Comparator.comparing(UserFeedback::getFeedbackId));
            feedbacks.deleteAll(ownedFeedbacks);
            feedbacks.flush();
            ownedUsages.sort(Comparator.comparing(HearingAidUsageLog::getUsageLogId));
            usages.deleteAll(ownedUsages);
            usages.flush();
            ownedStatuses.sort(Comparator.comparing(HearingAidStatusLog::getStatusLogId));
            statuses.deleteAll(ownedStatuses);
            statuses.flush();
            ownedSettings.sort(Comparator.comparing(HearingAidSetting::getSettingId));
            settings.deleteAll(ownedSettings);
            settings.flush();
            aids.deleteAll(ownedAids);
            aids.flush();
            ownedResults.sort(Comparator.comparing(HearingTestResult::getHearingTestResultId));
            testResults.deleteAll(ownedResults);
            testResults.flush();
            hearingTests.deleteAll(ownedTests);
            hearingTests.flush();
            ownedAnswers.sort(Comparator.comparing(InquiryAnswer::getAnswerId));
            answers.deleteAll(ownedAnswers);
            answers.flush();
            inquiries.deleteAll(ownedInquiries);
            inquiries.flush();
            memberRepository.delete(member);
            memberRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql && sql.getErrorCode() == 2292) throw resourceInUse();
            }
            throw exception;
        }
    }

    private static ResponseStatusException resourceInUse() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "RESOURCE_IN_USE");
    }

    private Member requireMember(Long memberId, boolean locked) {
        if (memberId == null || memberId <= 0) {
            throw unauthenticated();
        }

        Member member = (locked
                ? memberRepository.findLockedByMemberId(memberId)
                : memberRepository.findById(memberId))
                .orElseThrow(MemberService::unauthenticated);
        if (!USER.equals(member.getRole()) && !ADMIN.equals(member.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "FORBIDDEN");
        }
        return member;
    }

    private String normalizeLoginId(String value) {
        if (value == null || !isValidUnicode(value)) {
            throw invalidValue();
        }
        String normalized = toLowerAscii(value.trim());
        if (normalized.length() < 4 || normalized.length() > 50) {
            throw invalidValue();
        }
        for (int index = 0; index < normalized.length(); index++) {
            char current = normalized.charAt(index);
            if (!isLowercaseLetter(current)
                    && !isDigit(current)
                    && current != '_') {
                throw invalidValue();
            }
        }
        return normalized;
    }

    private String normalizeMemberName(String value) {
        if (value == null || !isValidUnicode(value)) {
            throw invalidValue();
        }
        for (int index = 0; index < value.length(); index++) {
            char current = value.charAt(index);
            if (!isEnglishLetter(current)
                    && !(current >= '\uAC00' && current <= '\uD7A3')
                    && !(current >= '\u3131' && current <= '\u314E')
                    && !(current >= '\u314F' && current <= '\u3163')
                    && current != ' ') {
                throw invalidValue();
            }
        }
        String normalized = value.trim();
        if (normalized.isEmpty() || normalized.length() > 50) {
            throw invalidValue();
        }
        return normalized;
    }

    private String normalizeEmail(String value) {
        if (value == null || !isValidUnicode(value)) {
            throw invalidValue();
        }
        String normalized = toLowerAscii(value.trim());
        if (normalized.isEmpty() || normalized.length() > 254) {
            throw invalidValue();
        }

        int atIndex = -1;
        for (int index = 0; index < normalized.length(); index++) {
            if (normalized.charAt(index) == '@') {
                if (atIndex >= 0) {
                    throw invalidValue();
                }
                atIndex = index;
            }
        }
        if (atIndex <= 0 || atIndex >= normalized.length() - 1) {
            throw invalidValue();
        }

        validateEmailLocalPart(normalized.substring(0, atIndex));
        validateEmailDomain(normalized.substring(atIndex + 1));
        return normalized;
    }

    private void validateEmailLocalPart(String localPart) {
        if (localPart.charAt(0) == '.'
                || localPart.charAt(localPart.length() - 1) == '.') {
            throw invalidValue();
        }
        for (int index = 0; index < localPart.length(); index++) {
            char current = localPart.charAt(index);
            boolean allowed = isLowercaseLetter(current)
                    || isDigit(current)
                    || current == '.'
                    || current == '_'
                    || current == '%'
                    || current == '+'
                    || current == '-';
            if (!allowed || current == '.'
                    && index > 0
                    && localPart.charAt(index - 1) == '.') {
                throw invalidValue();
            }
        }
    }

    private void validateEmailDomain(String domain) {
        if (domain.charAt(0) == '.'
                || domain.charAt(domain.length() - 1) == '.') {
            throw invalidValue();
        }

        boolean hasDot = false;
        int segmentStart = 0;
        for (int index = 0; index < domain.length(); index++) {
            char current = domain.charAt(index);
            if (current == '.') {
                if (index == segmentStart
                        || domain.charAt(index - 1) == '-'
                        || index + 1 >= domain.length()
                        || domain.charAt(index + 1) == '-') {
                    throw invalidValue();
                }
                hasDot = true;
                segmentStart = index + 1;
            } else if (!isLowercaseLetter(current)
                    && !isDigit(current)
                    && current != '-') {
                throw invalidValue();
            } else if (current == '-' && index == segmentStart) {
                throw invalidValue();
            }
        }
        if (!hasDot || domain.charAt(domain.length() - 1) == '-') {
            throw invalidValue();
        }
    }

    private void validateNewPassword(String password, String passwordConfirm) {
        if (password == null
                || passwordConfirm == null
                || !password.equals(passwordConfirm)
                || !isValidUnicode(password)) {
            throw invalidValue();
        }

        int codePointCount = codePointCount(password);
        if (codePointCount < 15
                || codePointCount > 128
                || containsOnlyApprovedWhitespace(password)) {
            throw invalidValue();
        }
    }

    private boolean isValidUnicode(String value) {
        for (int index = 0; index < value.length(); index++) {
            char current = value.charAt(index);
            if (current >= '\uD800' && current <= '\uDBFF') {
                if (index + 1 >= value.length()) {
                    return false;
                }
                char next = value.charAt(index + 1);
                if (next < '\uDC00' || next > '\uDFFF') {
                    return false;
                }
                index++;
            } else if (current >= '\uDC00' && current <= '\uDFFF') {
                return false;
            }
        }
        return true;
    }

    private int codePointCount(String value) {
        int count = 0;
        for (int index = 0; index < value.length(); index++) {
            char current = value.charAt(index);
            if (current >= '\uD800' && current <= '\uDBFF') {
                index++;
            }
            count++;
        }
        return count;
    }

    private boolean containsOnlyApprovedWhitespace(String value) {
        if (value.isEmpty()) {
            return false;
        }
        for (int index = 0; index < value.length(); index++) {
            char current = value.charAt(index);
            if (!isApprovedWhitespace(current)) {
                return false;
            }
        }
        return true;
    }

    private boolean isApprovedWhitespace(char value) {
        return value >= 0x0009 && value <= 0x000D
                || value == 0x0020
                || value == 0x0085
                || value == 0x00A0
                || value == 0x1680
                || value >= 0x2000 && value <= 0x200A
                || value == 0x2028
                || value == 0x2029
                || value == 0x202F
                || value == 0x205F
                || value == 0x3000;
    }

    private String toLowerAscii(String value) {
        String result = "";
        for (int index = 0; index < value.length(); index++) {
            char current = value.charAt(index);
            if (current >= 'A' && current <= 'Z') {
                current = (char) (current + ('a' - 'A'));
            }
            result = result + current;
        }
        return result;
    }

    private boolean isEnglishLetter(char value) {
        return value >= 'A' && value <= 'Z'
                || value >= 'a' && value <= 'z';
    }

    private boolean isLowercaseLetter(char value) {
        return value >= 'a' && value <= 'z';
    }

    private boolean isDigit(char value) {
        return value >= '0' && value <= '9';
    }

    private LocalDateTime now() {
        return LocalDateTime.now(BUSINESS_ZONE).truncatedTo(ChronoUnit.MICROS);
    }

    private MemberResponse toResponse(Member member) {
        return new MemberResponse(
                member.getMemberId().toString(),
                member.getLoginId(),
                member.getMemberName(),
                member.getEmail(),
                member.getRole(),
                member.getCreatedAt(),
                member.getUpdatedAt());
    }

    private static ResponseStatusException invalidValue() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
    }

    private static ResponseStatusException unauthenticated() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED");
    }
}
