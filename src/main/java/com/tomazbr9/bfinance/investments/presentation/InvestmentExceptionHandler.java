package com.tomazbr9.bfinance.investments.presentation;

import com.tomazbr9.bfinance.investments.application.InvestmentNotFoundException;
import com.tomazbr9.bfinance.shared.exception.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class InvestmentExceptionHandler {

    @ExceptionHandler(InvestmentNotFoundException.class)
    public ResponseEntity<ApiError> handleMissingInvestment(
            InvestmentNotFoundException exception,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                new ApiError(
                        404,
                        "Not Found",
                        exception.getMessage(),
                        request.getRequestURI(),
                        LocalDateTime.now()
                )
        );
    }
}
