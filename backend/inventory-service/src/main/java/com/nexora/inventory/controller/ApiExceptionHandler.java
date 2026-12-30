package com.nexora.inventory.controller;

import com.nexora.inventory.service.InsufficientInventoryException;
import com.nexora.inventory.service.ReservationConflictException;
import com.nexora.inventory.service.ReservationNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(InsufficientInventoryException.class)
    ProblemDetail insufficient(RuntimeException exception) { return problem(HttpStatus.CONFLICT, exception.getMessage()); }
    @ExceptionHandler(ReservationConflictException.class)
    ProblemDetail conflict(RuntimeException exception) { return problem(HttpStatus.CONFLICT, exception.getMessage()); }
    @ExceptionHandler(ReservationNotFoundException.class)
    ProblemDetail missing(RuntimeException exception) { return problem(HttpStatus.NOT_FOUND, exception.getMessage()); }
    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail forbidden(AccessDeniedException exception) { return problem(HttpStatus.FORBIDDEN, "Service credential is invalid"); }
    @ExceptionHandler({MethodArgumentNotValidException.class, HandlerMethodValidationException.class, ConstraintViolationException.class, IllegalArgumentException.class})
    ProblemDetail invalid(Exception exception) { return problem(HttpStatus.BAD_REQUEST, "One or more reservation values are invalid"); }

    private ProblemDetail problem(HttpStatus status, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setProperty("timestamp", Instant.now());
        return body;
    }
}
