package com.example.university_pizzery.exception;

public class UsernameAlreadyExistsException extends RuntimeException {
    public UsernameAlreadyExistsException(String username) {
        super("Používateľské meno " + username + " už existuje.");
    }
}