package kim.boot.hearinghealthcare.common;

import java.util.Map;

import org.springframework.beans.ConversionNotSupportedException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.exc.InvalidFormatException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Map<String, HttpStatus> ERROR_STATUSES = Map.ofEntries(
            Map.entry("INVALID_REQUEST", HttpStatus.BAD_REQUEST),
            Map.entry("INVALID_DATA_TYPE", HttpStatus.BAD_REQUEST),
            Map.entry("INVALID_VALUE", HttpStatus.BAD_REQUEST),
            Map.entry("INVALID_DATE_RANGE", HttpStatus.BAD_REQUEST),
            Map.entry("UNAUTHENTICATED", HttpStatus.UNAUTHORIZED),
            Map.entry("INVALID_CREDENTIALS", HttpStatus.UNAUTHORIZED),
            Map.entry("FORBIDDEN", HttpStatus.FORBIDDEN),
            Map.entry("INVALID_CSRF_TOKEN", HttpStatus.FORBIDDEN),
            Map.entry("RESOURCE_NOT_FOUND", HttpStatus.NOT_FOUND),
            Map.entry("DUPLICATE_LOGIN_ID", HttpStatus.CONFLICT),
            Map.entry("DUPLICATE_EMAIL", HttpStatus.CONFLICT),
            Map.entry("RESOURCE_IN_USE", HttpStatus.CONFLICT),
            Map.entry("OVERLAPPING_USAGE", HttpStatus.CONFLICT),
            Map.entry("INQUIRY_ALREADY_ANSWERED", HttpStatus.CONFLICT),
            Map.entry("TOO_MANY_REQUESTS", HttpStatus.TOO_MANY_REQUESTS),
            Map.entry("INTERNAL_SERVER_ERROR", HttpStatus.INTERNAL_SERVER_ERROR),
            Map.entry("INVALID_AI_RESPONSE", HttpStatus.BAD_GATEWAY),
            Map.entry("INVALID_ML_RESPONSE", HttpStatus.BAD_GATEWAY),
            Map.entry("AI_UNAVAILABLE", HttpStatus.SERVICE_UNAVAILABLE),
            Map.entry("ML_UNAVAILABLE", HttpStatus.SERVICE_UNAVAILABLE),
            Map.entry("ML_SERVICE_UNAVAILABLE", HttpStatus.SERVICE_UNAVAILABLE),
            Map.entry("MODEL_NOT_READY", HttpStatus.SERVICE_UNAVAILABLE),
            Map.entry("MODEL_VERSION_MISMATCH", HttpStatus.SERVICE_UNAVAILABLE),
            Map.entry("ML_BUSY", HttpStatus.SERVICE_UNAVAILABLE),
            Map.entry("INSUFFICIENT_DATA", HttpStatus.UNPROCESSABLE_ENTITY),
            Map.entry("INVALID_FEATURE", HttpStatus.UNPROCESSABLE_ENTITY),
            Map.entry("UNSUPPORTED_CATEGORY", HttpStatus.UNPROCESSABLE_ENTITY),
            Map.entry("PREDICTION_OUT_OF_RANGE", HttpStatus.UNPROCESSABLE_ENTITY),
            Map.entry("ANALYSIS_SAVE_FAILED", HttpStatus.INTERNAL_SERVER_ERROR),
            Map.entry("AI_TIMEOUT", HttpStatus.GATEWAY_TIMEOUT),
            Map.entry("ML_TIMEOUT", HttpStatus.GATEWAY_TIMEOUT));

    private static final Map<String, String> ERROR_MESSAGES = Map.ofEntries(
            Map.entry("INVALID_REQUEST", "요청 데이터가 올바르지 않습니다."),
            Map.entry("INVALID_DATA_TYPE", "입력값의 자료형이 올바르지 않습니다."),
            Map.entry("INVALID_VALUE", "입력값이 허용 범위를 벗어났습니다."),
            Map.entry("INVALID_DATE_RANGE", "날짜 또는 시간 범위가 올바르지 않습니다."),
            Map.entry("UNAUTHENTICATED", "로그인이 필요합니다."),
            Map.entry("INVALID_CREDENTIALS", "아이디 또는 비밀번호가 올바르지 않습니다."),
            Map.entry("FORBIDDEN", "해당 기능을 사용할 권한이 없습니다."),
            Map.entry("INVALID_CSRF_TOKEN", "요청 인증 정보가 올바르지 않습니다."),
            Map.entry("RESOURCE_NOT_FOUND", "요청한 데이터를 찾을 수 없습니다."),
            Map.entry("DUPLICATE_LOGIN_ID", "사용할 수 없는 아이디입니다."),
            Map.entry("DUPLICATE_EMAIL", "사용할 수 없는 이메일입니다."),
            Map.entry("RESOURCE_IN_USE", "다른 데이터에서 참조 중입니다."),
            Map.entry("OVERLAPPING_USAGE", "사용 시간이 기존 기록과 중복됩니다."),
            Map.entry("INQUIRY_ALREADY_ANSWERED", "답변이 완료된 문의입니다."),
            Map.entry("TOO_MANY_REQUESTS", "잠시 후 다시 시도해 주세요."),
            Map.entry("INTERNAL_SERVER_ERROR", "서버 처리 중 오류가 발생했습니다."),
            Map.entry("INVALID_AI_RESPONSE", "AI 응답을 처리할 수 없습니다."),
            Map.entry("INVALID_ML_RESPONSE", "분석 응답을 처리할 수 없습니다."),
            Map.entry("AI_UNAVAILABLE", "AI 서비스를 사용할 수 없습니다."),
            Map.entry("ML_UNAVAILABLE", "분석 서비스를 사용할 수 없습니다."),
            Map.entry("ML_SERVICE_UNAVAILABLE", "분석 서비스를 사용할 수 없습니다."),
            Map.entry("MODEL_NOT_READY", "분석 모델이 준비되지 않았습니다."),
            Map.entry("MODEL_VERSION_MISMATCH", "분석 모델 버전이 일치하지 않습니다."),
            Map.entry("ML_BUSY", "분석 시스템이 사용 중입니다."),
            Map.entry("INSUFFICIENT_DATA", "분석에 필요한 기록 또는 측정 근거가 부족합니다."),
            Map.entry("INVALID_FEATURE", "분석 입력값이 유효하지 않습니다."),
            Map.entry("UNSUPPORTED_CATEGORY", "교육용 모델이 학습하지 않은 범주입니다."),
            Map.entry("PREDICTION_OUT_OF_RANGE", "예측 결과가 허용 범위를 벗어났습니다."),
            Map.entry("ANALYSIS_SAVE_FAILED", "분석 결과를 저장할 수 없습니다."),
            Map.entry("AI_TIMEOUT", "AI 응답 시간이 초과되었습니다."),
            Map.entry("ML_TIMEOUT", "분석 응답 시간이 초과되었습니다."));

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableMessage(
            HttpMessageNotReadableException exception) {
        String code = hasCause(exception, InvalidFormatException.class)
                ? "INVALID_DATA_TYPE"
                : "INVALID_REQUEST";
        return error(code);
    }

    @ExceptionHandler(TypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(TypeMismatchException exception) {
        if (exception instanceof ConversionNotSupportedException) {
            return error("INTERNAL_SERVER_ERROR");
        }
        return error("INVALID_DATA_TYPE");
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentNotValidException.class
    })
    public ResponseEntity<ApiErrorResponse> handleInvalidRequest() {
        return error("INVALID_REQUEST");
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodValidation(
            HandlerMethodValidationException exception) {
        if (exception.isForReturnValue()) {
            return error("INTERNAL_SERVER_ERROR");
        }
        return error("INVALID_REQUEST");
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> handleResponseStatus(ResponseStatusException exception) {
        ResponseEntity.BodyBuilder response = ResponseEntity.status(exception.getStatusCode())
                .headers(exception.getHeaders());

        String code = exception.getReason();
        HttpStatus registeredStatus = code == null ? null : ERROR_STATUSES.get(code);
        if (registeredStatus == null
                || registeredStatus.value() != exception.getStatusCode().value()) {
            return response.build();
        }
        return response.body(new ApiErrorResponse(code, ERROR_MESSAGES.get(code)));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleUnexpectedException(Exception exception) throws Exception {
        if (hasCause(exception, AuthenticationException.class)
                || hasCause(exception, AccessDeniedException.class)
                || exception instanceof AsyncRequestNotUsableException) {
            throw exception;
        }

        if (exception instanceof ErrorResponse frameworkError) {
            return ResponseEntity.status(frameworkError.getStatusCode())
                    .headers(frameworkError.getHeaders())
                    .build();
        }

        return error("INTERNAL_SERVER_ERROR");
    }

    private ResponseEntity<ApiErrorResponse> error(String code) {
        HttpStatus status = ERROR_STATUSES.get(code);
        String message = ERROR_MESSAGES.get(code);
        if (status == null || message == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiErrorResponse(
                            "INTERNAL_SERVER_ERROR",
                            ERROR_MESSAGES.get("INTERNAL_SERVER_ERROR")));
        }
        return ResponseEntity.status(status)
                .body(new ApiErrorResponse(code, message));
    }

    private boolean hasCause(Throwable exception, Class<? extends Throwable> causeType) {
        Throwable current = exception;
        while (current != null) {
            if (causeType.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
