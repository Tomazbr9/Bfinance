package com.tomazbr9.bfinance.transactions.presentation.exception;

import com.tomazbr9.bfinance.shared.exception.ApiError;
import com.tomazbr9.bfinance.transactions.application.exception.AccountBalanceAccountNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class AccountBalanceExceptionHandler {

    @ExceptionHandler(AccountBalanceAccountNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(
            AccountBalanceAccountNotFoundException exception,
            HttpServletRequest request
    ) {
        ApiError response = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                exception.getMessage(),
                request.getRequestURI(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
}
