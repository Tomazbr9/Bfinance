package com.tomazbr9.bfinance.transactions.presentation.exception;
import com.tomazbr9.bfinance.shared.exception.ApiError;
import com.tomazbr9.bfinance.transactions.application.exception.TransactionNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
@RestControllerAdvice public class TransactionExceptionHandler {
    @ExceptionHandler(TransactionNotFoundException.class)
    public ResponseEntity<ApiError> notFound(TransactionNotFoundException e, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(404, "Not Found", e.getMessage(), request.getRequestURI(), LocalDateTime.now()));
    }
}
