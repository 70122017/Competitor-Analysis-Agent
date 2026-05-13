package com.competitor.analysis.backend.common.web;

import com.competitor.analysis.backend.common.api.ApiError;
import com.competitor.analysis.backend.common.api.Result;
import com.competitor.analysis.backend.common.error.BusinessException;
import com.competitor.analysis.backend.common.error.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(
            BusinessException exception,
            HttpServletRequest request
    ) {
        ErrorCode errorCode = exception.errorCode();
        ApiError error = ApiError.builder()
                .errorCode(errorCode.name())
                .message(exception.getMessage())
                .details(exception.details())
                .build();
        return ResponseEntity
                .status(errorCode.httpStatus())
                .body(Result.fail(RequestIds.current(request), error));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValidationException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        Map<String, Object> details = new LinkedHashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            details.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return validationError(request, details);
    }

    @ExceptionHandler({
            ConstraintViolationException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<Result<Void>> handleBadRequest(Exception exception, HttpServletRequest request) {
        return validationError(request, Map.of("reason", exception.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleUnhandledException(Exception exception, HttpServletRequest request) {
        ApiError error = ApiError.builder()
                .errorCode(ErrorCode.INTERNAL_ERROR.name())
                .message(ErrorCode.INTERNAL_ERROR.defaultMessage())
                .details(Map.of("exception", exception.getClass().getSimpleName()))
                .build();
        return ResponseEntity
                .status(ErrorCode.INTERNAL_ERROR.httpStatus())
                .body(Result.fail(RequestIds.current(request), error));
    }

    private ResponseEntity<Result<Void>> validationError(HttpServletRequest request, Map<String, Object> details) {
        ApiError error = ApiError.builder()
                .errorCode(ErrorCode.VALIDATION_ERROR.name())
                .message(ErrorCode.VALIDATION_ERROR.defaultMessage())
                .details(details)
                .build();
        return ResponseEntity
                .status(ErrorCode.VALIDATION_ERROR.httpStatus())
                .body(Result.fail(RequestIds.current(request), error));
    }
}
