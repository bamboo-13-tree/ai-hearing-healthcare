package kim.boot.hearinghealthcare.common;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.JsonNode;

public final class JsonInputValidator {

    private static final BigInteger LONG_MAX_VALUE = BigInteger.valueOf(Long.MAX_VALUE);
    private static final Pattern EXTERNAL_ID_PATTERN = Pattern.compile("[0-9]+");
    private static final Pattern LOCAL_DATE_PATTERN = Pattern.compile("[0-9]{4}-[0-9]{2}-[0-9]{2}");
    private static final Pattern LOCAL_DATE_TIME_PATTERN = Pattern.compile(
            "[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}(?:\\.[0-9]{1,6})?");
    private static final DateTimeFormatter LOCAL_DATE_FORMATTER = DateTimeFormatter
            .ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter LOCAL_DATE_TIME_FORMATTER = DateTimeFormatter
            .ISO_LOCAL_DATE_TIME
            .withResolverStyle(ResolverStyle.STRICT);

    private JsonInputValidator() {
    }

    public static JsonNode requireObject(JsonNode input) {
        if (input == null || input.isNull()) {
            throw invalidRequest();
        }
        if (!input.isObject()) {
            throw invalidDataType();
        }
        return input;
    }

    public static void validateAllowedFields(JsonNode object, Set<String> allowedFields) {
        requireObject(object);
        if (allowedFields == null) {
            throw new IllegalArgumentException("allowedFields must not be null");
        }

        for (String fieldName : object.propertyNames()) {
            if (!allowedFields.contains(fieldName)) {
                throw invalidRequest();
            }
        }
    }

    public static JsonNode field(
            JsonNode object,
            String fieldName,
            boolean required,
            boolean nullable) {
        requireObject(object);
        if (fieldName == null) {
            throw new IllegalArgumentException("fieldName must not be null");
        }

        JsonNode value = object.get(fieldName);
        if (value == null) {
            if (required) {
                throw invalidRequest();
            }
            return null;
        }
        if (value.isNull() && !nullable) {
            throw invalidRequest();
        }
        return value;
    }

    public static int integer(JsonNode value, int minimum, int maximum) {
        if (minimum > maximum) {
            throw new IllegalArgumentException("minimum must not exceed maximum");
        }
        BigInteger integer = integralValue(value);
        if (integer.compareTo(BigInteger.valueOf(minimum)) < 0
                || integer.compareTo(BigInteger.valueOf(maximum)) > 0) {
            throw invalidValue();
        }
        return integer.intValueExact();
    }

    public static long longInteger(JsonNode value, long minimum, long maximum) {
        if (minimum > maximum) {
            throw new IllegalArgumentException("minimum must not exceed maximum");
        }
        BigInteger integer = integralValue(value);
        if (integer.compareTo(BigInteger.valueOf(minimum)) < 0
                || integer.compareTo(BigInteger.valueOf(maximum)) > 0) {
            throw invalidValue();
        }
        return integer.longValueExact();
    }

    public static BigDecimal decimal(
            JsonNode value,
            int precision,
            int scale,
            BigDecimal minimum,
            BigDecimal maximum) {
        if (precision < 1 || scale < 0 || scale > precision) {
            throw new IllegalArgumentException("invalid precision or scale");
        }
        if (minimum != null && maximum != null && minimum.compareTo(maximum) > 0) {
            throw new IllegalArgumentException("minimum must not exceed maximum");
        }
        if (value == null
                || !(value.isIntegralNumber() || value.isFloatingPointNumber())) {
            throw invalidDataType();
        }

        BigDecimal decimal = value.decimalValue();
        BigDecimal normalized = decimal.stripTrailingZeros();
        int fractionalDigits = Math.max(0, normalized.scale());
        int integerDigits = Math.max(0, normalized.precision() - normalized.scale());
        if (fractionalDigits > scale || integerDigits > precision - scale
                || minimum != null && decimal.compareTo(minimum) < 0
                || maximum != null && decimal.compareTo(maximum) > 0) {
            throw invalidValue();
        }
        return decimal;
    }

    public static long externalId(String value) {
        if (value == null || !EXTERNAL_ID_PATTERN.matcher(value).matches()) {
            throw invalidValue();
        }

        BigInteger id = new BigInteger(value);
        if (id.signum() <= 0 || id.compareTo(LONG_MAX_VALUE) > 0) {
            throw invalidValue();
        }
        return id.longValueExact();
    }

    public static long externalId(JsonNode value) {
        if (value == null || !value.isString()) {
            throw invalidDataType();
        }
        return externalId(value.stringValue());
    }

    public static String string(
            JsonNode value,
            int maximumCodePoints,
            boolean allowEmpty,
            boolean allowBlank) {
        if (maximumCodePoints < 0) {
            throw new IllegalArgumentException("maximumCodePoints must not be negative");
        }
        if (value == null || !value.isString()) {
            throw invalidDataType();
        }

        String text = value.stringValue();
        int codePointCount = text.codePointCount(0, text.length());
        if (codePointCount > maximumCodePoints
                || !allowEmpty && text.isEmpty()
                || !allowBlank && text.isBlank()) {
            throw invalidValue();
        }
        return text;
    }

    public static boolean bool(JsonNode value) {
        if (value == null || !value.isBoolean()) {
            throw invalidDataType();
        }
        return value.booleanValue();
    }

    public static LocalDate localDate(JsonNode value) {
        String text = dateText(value);
        if (!LOCAL_DATE_PATTERN.matcher(text).matches()) {
            throw invalidValue();
        }
        try {
            return LocalDate.parse(text, LOCAL_DATE_FORMATTER);
        } catch (DateTimeParseException exception) {
            throw invalidValue();
        }
    }

    public static LocalDateTime localDateTime(JsonNode value) {
        String text = dateText(value);
        if (!LOCAL_DATE_TIME_PATTERN.matcher(text).matches()) {
            throw invalidValue();
        }
        try {
            return LocalDateTime.parse(text, LOCAL_DATE_TIME_FORMATTER);
        } catch (DateTimeParseException exception) {
            throw invalidValue();
        }
    }

    private static BigInteger integralValue(JsonNode value) {
        if (value == null || !value.isIntegralNumber()) {
            throw invalidDataType();
        }
        return value.bigIntegerValue();
    }

    private static String dateText(JsonNode value) {
        if (value == null || !value.isString()) {
            throw invalidDataType();
        }
        return value.stringValue();
    }

    private static ResponseStatusException invalidRequest() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST");
    }

    private static ResponseStatusException invalidDataType() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_DATA_TYPE");
    }

    private static ResponseStatusException invalidValue() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
    }
}
