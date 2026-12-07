
package com.vijayalaxmigears.managementsystem.item.exception;

public class InvalidItemOperationException extends RuntimeException {

    public InvalidItemOperationException(String message) {
        super(message);
    }

    public InvalidItemOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
