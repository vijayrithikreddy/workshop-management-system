
package com.vijayalaxmigears.managementsystem.job.exception;

public class InvalidJobOperationException extends RuntimeException {

    public InvalidJobOperationException(String message) {
        super(message);
    }

    public InvalidJobOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
