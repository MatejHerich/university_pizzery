package com.example.university_pizzery.exception;

public class PasswordMismatchException extends RuntimeException {
    public PasswordMismatchException() {
        super("Heslo a potvrdenie hesla sa nezhodujú.");
    }
}