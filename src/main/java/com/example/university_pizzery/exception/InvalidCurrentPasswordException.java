package com.example.university_pizzery.exception;

public class InvalidCurrentPasswordException extends RuntimeException {
    public InvalidCurrentPasswordException() {
        super("Aktuálne heslo nie je správne.");
    }
}