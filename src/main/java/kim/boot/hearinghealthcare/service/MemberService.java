package kim.boot.hearinghealthcare.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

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
import kim.boot.hearinghealthcare.entity.Member;
import kim.boot.hearinghealthcare.repository.MemberRepository;

@Service
public class MemberService {

    private static final String USER = "USER";
    private static final String ADMIN = "ADMIN";
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Seoul");

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberService(
            MemberRepository memberRepository,
            PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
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
