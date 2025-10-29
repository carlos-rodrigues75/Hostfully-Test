package com.carloscosta.hostfullytest.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.springframework.http.HttpStatus.*;

@ControllerAdvice
@Slf4j
public class ControllerExceptionHandler {
    @ExceptionHandler(DomainObjectNotFoundException.class)
    public ResponseEntity<Map<String,String>> handleDomainObjectNotFoundException(final DomainObjectNotFoundException ex) {
        return ResponseEntity.status(404).build();
    }

    @ResponseStatus(UNPROCESSABLE_ENTITY)
    @ExceptionHandler(DomainConstraintViolationException.class)
    public ResponseEntity<Map<String,String>> handleDomainConstraintViolation(final DomainConstraintViolationException ex) {
        final var response = new HashMap<String,String>();
        response.put("error", ex.getMessage());

        return ResponseEntity.status(UNPROCESSABLE_ENTITY).body(response);
    }

    @ResponseStatus(UNPROCESSABLE_ENTITY)
    @ExceptionHandler(TimeWindowOverlapException.class)
    public ResponseEntity<Map<String,Object>> handleOverlapException(final TimeWindowOverlapException ex) {
        final var response = new LinkedHashMap<String,Object>();
        response.put("error", ex.getMessage());
        response.put("overlaps", ex.getOverlaps());

        return ResponseEntity.status(UNPROCESSABLE_ENTITY).body(response);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Map<String,String>> handleOptimisticLockingFailureException(final OptimisticLockingFailureException ex) {
        log.warn("Unexpected OptimisticLockingFailureException caught in Controller layer", ex);

        final var response = new HashMap<String,String>();
        response.put("error", "The resource you are trying to modify has been changed by another process. Please reload and try again.");
        return ResponseEntity.status(CONFLICT).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        final var errors = new HashMap<String,String>();

        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        return ResponseEntity.badRequest().body(errors);
    }
}