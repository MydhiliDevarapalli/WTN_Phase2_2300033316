package com.nexora.order.controller;

import com.nexora.order.service.DownstreamServiceException;
import com.nexora.order.service.OrderConflictException;
import com.nexora.order.service.OrderNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(OrderNotFoundException.class)
    ProblemDetail missing(RuntimeException exception) { return problem(HttpStatus.NOT_FOUND, exception.getMessage()); }
    @ExceptionHandler(OrderConflictException.class)
    ProblemDetail conflict(RuntimeException exception) { return problem(HttpStatus.CONFLICT, exception.getMessage()); }
    @ExceptionHandler(DownstreamServiceException.class)
    ProblemDetail unavailable(RuntimeException exception) { return problem(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage()); }
    @ExceptionHandler({MethodArgumentNotValidException.class, HandlerMethodValidationException.class, ConstraintViolationException.class, IllegalArgumentException.class})
    ProblemDetail invalid(Exception exception) { return problem(HttpStatus.BAD_REQUEST, "One or more order values are invalid"); }

    private ProblemDetail problem(HttpStatus status, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setProperty("timestamp", Instant.now()); return body;
    }
}
