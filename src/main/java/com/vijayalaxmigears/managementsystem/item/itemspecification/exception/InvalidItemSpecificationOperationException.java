package com.vijayalaxmigears.managementsystem.item.itemspecification.exception;

public class InvalidItemSpecificationOperationException
        extends RuntimeException {

    public InvalidItemSpecificationOperationException(String message) {
        super(message);
    }

    public InvalidItemSpecificationOperationException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}
