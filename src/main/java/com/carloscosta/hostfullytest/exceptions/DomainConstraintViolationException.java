package com.carloscosta.hostfullytest.exceptions;

/**
 * Exception used to indicate a violation of domain business constraints.
 *
 */
public class DomainConstraintViolationException extends RuntimeException {
    public DomainConstraintViolationException(String message) {
        super(message);
    }
}
