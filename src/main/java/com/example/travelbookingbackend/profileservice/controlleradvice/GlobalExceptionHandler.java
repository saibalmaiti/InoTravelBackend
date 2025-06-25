package com.example.travelbookingbackend.profileservice.controlleradvice;

import com.example.travelbookingbackend.common.exception.FileValidationException;
import com.example.travelbookingbackend.common.exception.UnAuthorizedAccessException;
import com.example.travelbookingbackend.common.exception.UserAlreadyExistsException;
import com.example.travelbookingbackend.common.exception.UserDoesnotExistsException;
import com.example.travelbookingbackend.userquery.exception.DuplicateOpenQueryException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

        return ResponseEntity
                .badRequest()
                .body(Map.of("error", "Validation failed", "message", errors));
    }

    @ExceptionHandler({ UnAuthorizedAccessException.class })
    public ResponseEntity<?> handleUnauthorized(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Unauthorized", "message", ex.getMessage()));
    }

    @ExceptionHandler({ UserAlreadyExistsException.class })
    public ResponseEntity<?> handleUserAlreadyExists(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("error", "Conflict", "message", ex.getMessage()));
    }

    @ExceptionHandler({ UserDoesnotExistsException.class })
    public ResponseEntity<?> handleUserDoesNotExistsExists(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Not Found", "message", ex.getMessage()));
    }

    @ExceptionHandler({ IllegalArgumentException.class })
    public ResponseEntity<?> handleIllegalArgument(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Bad Request", "message", ex.getMessage()));
    }

    @ExceptionHandler(FileValidationException.class)
    public ResponseEntity<?> handleFileValidationException(FileValidationException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Bad Request", "message", ex.getMessage()));
    }

    @ExceptionHandler({ DuplicateOpenQueryException.class })
    public ResponseEntity<?> handleDuplicateOpenQuery(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("error", "Conflict", "message", ex.getMessage()));
    }
}
