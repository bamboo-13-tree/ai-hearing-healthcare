package kim.boot.hearinghealthcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import kim.boot.hearinghealthcare.security.SecurityConfig;

class SecurityConfigArgon2IntegrationTests {

    private static final Pattern PHC_PATTERN = Pattern.compile(
            "^\\$argon2id\\$v=(\\d+)\\$m=(\\d+),t=(\\d+),p=(\\d+)\\$([^$]+)\\$([^$]+)$");
    private static final String PASSWORD = "Test-only 비밀번호 15자 이상 !Aa1 🔒";

    @Test
    void createsOnlyApprovedArgon2PasswordEncoderBean() {
        try (AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(SecurityConfig.class)) {
            Map<String, PasswordEncoder> encoders = context.getBeansOfType(PasswordEncoder.class);

            assertEquals(1, encoders.size());
            assertTrue(encoders.containsKey("passwordEncoder"));
            assertInstanceOf(Argon2PasswordEncoder.class, encoders.get("passwordEncoder"));
        }
    }

    @Test
    void encodesAndMatchesWithApprovedArgon2idParameters() {
        try (AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(SecurityConfig.class)) {
            PasswordEncoder encoder = context.getBean(PasswordEncoder.class);
            String first = encoder.encode(PASSWORD);
            String second = encoder.encode(PASSWORD);

            assertNotEquals(first, second);
            assertTrue(encoder.matches(PASSWORD, first));
            assertTrue(encoder.matches(PASSWORD, second));
            assertFalse(encoder.matches(PASSWORD + "-wrong", first));

            Matcher firstPhc = approvedPhc(first);
            Matcher secondPhc = approvedPhc(second);
            assertNotEquals(firstPhc.group(5), secondPhc.group(5));
            assertTrue(first.length() <= 255);
            assertTrue(second.length() <= 255);
        }
    }

    @Test
    void preservesUnicodeWhitespaceAndCaseThroughActualBean() {
        try (AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(SecurityConfig.class)) {
            PasswordEncoder encoder = context.getBean(PasswordEncoder.class);

            verifyPassword(encoder, "한글비밀번호테스트열다섯글자이상");
            verifyPassword(encoder, "Special !@#$%^&*() Password 123");
            verifyPassword(encoder, "Emoji 🔒🎧 비밀번호 Test 123!");

            String whitespacePassword = "  앞뒤 공백 비밀번호 Test 123!  ";
            String whitespaceHash = encoder.encode(whitespacePassword);
            assertTrue(encoder.matches(whitespacePassword, whitespaceHash));
            assertFalse(encoder.matches(whitespacePassword.trim(), whitespaceHash));

            String caseHash = encoder.encode(PASSWORD);
            assertFalse(encoder.matches(PASSWORD.toLowerCase(Locale.ROOT), caseHash));

            String maxLengthPassword = "가".repeat(127) + "🔒";
            assertEquals(128, maxLengthPassword.codePointCount(0, maxLengthPassword.length()));
            verifyPassword(encoder, maxLengthPassword);
        }
    }

    private Matcher approvedPhc(String encoded) {
        Matcher matcher = PHC_PATTERN.matcher(encoded);
        assertTrue(matcher.matches());
        assertEquals("19", matcher.group(1));
        assertEquals("19456", matcher.group(2));
        assertEquals("2", matcher.group(3));
        assertEquals("1", matcher.group(4));
        assertEquals(16, Base64.getDecoder().decode(matcher.group(5)).length);
        assertEquals(32, Base64.getDecoder().decode(matcher.group(6)).length);
        return matcher;
    }

    private void verifyPassword(PasswordEncoder encoder, String rawPassword) {
        String encoded = encoder.encode(rawPassword);
        assertTrue(encoder.matches(rawPassword, encoded));
        approvedPhc(encoded);
    }
}
