
package com.vijayalaxmigears.managementsystem.job.exception;

public class DuplicateJobNumberException extends RuntimeException {

    public DuplicateJobNumberException(String message) {
        super(message);
    }

    public DuplicateJobNumberException(String message, Throwable cause) {
        super(message, cause);
    }
}
