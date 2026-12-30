package com.nexora.payment;

import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class PaymentExceptionHandler {
    @ExceptionHandler(PaymentConflictException.class)
    ProblemDetail conflict(PaymentConflictException exception) { return problem(HttpStatus.CONFLICT, exception.getMessage()); }
    @ExceptionHandler(PaymentProviderUnavailableException.class)
    ProblemDetail unavailable(PaymentProviderUnavailableException exception) { return problem(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage()); }
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail invalid(IllegalArgumentException exception) { return problem(HttpStatus.BAD_REQUEST, exception.getMessage()); }
    private ProblemDetail problem(HttpStatus status, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail); body.setProperty("timestamp", Instant.now()); return body;
    }
}
