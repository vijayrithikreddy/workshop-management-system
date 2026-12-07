package com.vijayalaxmigears.managementsystem.item.itemspecification.exception;

public class ItemSpecificationNotFoundException extends RuntimeException {

    public ItemSpecificationNotFoundException(String message) {
        super(message);
    }

    public ItemSpecificationNotFoundException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }

    public ItemSpecificationNotFoundException(
            Long specificationId,
            Long itemId
    ) {
        super(
                "Specification ID " + specificationId
                        + " not found under Item ID " + itemId
        );
    }
}
