package com.quickbasket.orders.common;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.quickbasket.orders.payment.GatewayTimeoutException;
import com.quickbasket.orders.payment.PaymentDeclinedException;

/** Translates exceptions thrown anywhere in a controller into consistent JSON errors. */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFound(NotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, List.of(ex.getMessage()));
    }

    /** Covers illegal status changes, out-of-stock and unbookable slots (all subclasses). */
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiError> conflict(BusinessRuleException ex) {
        return error(HttpStatus.CONFLICT, List.of(ex.getMessage()));
    }

    @ExceptionHandler(PaymentDeclinedException.class)
    public ResponseEntity<ApiError> declined(PaymentDeclinedException ex) {
        return error(HttpStatus.PAYMENT_REQUIRED, List.of(ex.getMessage()));
    }

    @ExceptionHandler(GatewayTimeoutException.class)
    public ResponseEntity<ApiError> gatewayDown(GatewayTimeoutException ex) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, List.of(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> invalid(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .sorted()
                .toList();
        return error(HttpStatus.BAD_REQUEST, details);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> unreadable(Exception ex) {
        return error(HttpStatus.BAD_REQUEST, List.of("Request could not be read: check the JSON body and parameters"));
    }

    private ResponseEntity<ApiError> error(HttpStatus status, List<String> details) {
        return ResponseEntity.status(status)
                .body(new ApiError(status.value(), status.getReasonPhrase(), details));
    }
}
