package com.vijayalaxmigears.managementsystem.item.itemprocess.exception;

public class ItemProcessNotFoundException extends RuntimeException {

    public ItemProcessNotFoundException(String message) {
        super(message);
    }

    public ItemProcessNotFoundException(Long itemProcessId) {
        super("ItemProcess not found with ID: " + itemProcessId);
    }
}