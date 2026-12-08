package com.vijayalaxmigears.managementsystem.process.exception;

public class ProcessNotFoundException extends RuntimeException {

    public ProcessNotFoundException(String message) {
        super(message);
    }

    public ProcessNotFoundException(Long id) {
        super("Process not found with ID: " + id);
    }
}