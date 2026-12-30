package com.nexora.cart.controller;

import com.nexora.cart.service.CartConflictException;
import com.nexora.cart.service.CartItemNotFoundException;
import com.nexora.cart.service.InsufficientStockException;
import com.nexora.cart.service.ProductServiceUnavailableException;
import com.nexora.cart.service.ProductUnavailableException;
import java.time.Instant;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ProductUnavailableException.class)
    ProblemDetail productMissing(RuntimeException exception) { return problem(HttpStatus.NOT_FOUND, exception.getMessage()); }
    @ExceptionHandler(CartItemNotFoundException.class)
    ProblemDetail cartItemMissing(RuntimeException exception) { return problem(HttpStatus.NOT_FOUND, exception.getMessage()); }
    @ExceptionHandler({InsufficientStockException.class, CartConflictException.class})
    ProblemDetail conflict(RuntimeException exception) { return problem(HttpStatus.CONFLICT, exception.getMessage()); }
    @ExceptionHandler(ProductServiceUnavailableException.class)
    ProblemDetail productUnavailable(RuntimeException exception) { return problem(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage()); }
    @ExceptionHandler({MethodArgumentNotValidException.class, HandlerMethodValidationException.class, ConstraintViolationException.class, IllegalArgumentException.class})
    ProblemDetail invalid(Exception exception) { return problem(HttpStatus.BAD_REQUEST, "One or more request values are invalid"); }

    private ProblemDetail problem(HttpStatus status, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setProperty("timestamp", Instant.now());
        return body;
    }
}
