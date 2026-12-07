
package com.vijayalaxmigears.managementsystem.item.exception;

public class ItemNotFoundException extends RuntimeException {

    public ItemNotFoundException(String message) {
        super(message);
    }

    public ItemNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public ItemNotFoundException(Long id) {
        super("Item not found with ID: " + id);
    }
}
