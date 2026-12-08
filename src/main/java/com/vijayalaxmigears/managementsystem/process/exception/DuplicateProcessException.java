package com.vijayalaxmigears.managementsystem.process.exception;

public class DuplicateProcessException extends RuntimeException {

    public DuplicateProcessException(String message) {
        super(message);
    }

    public DuplicateProcessException(String name, boolean duplicateName) {
        super("A process with the name '" + name + "' already exists.");
    }
}