package com.example.university_pizzery.exception;

public class ObjectNotFoundException extends RuntimeException {
    public ObjectNotFoundException(String objectType, Object id) {
        super(objectType + " s identifikátorom " + id + " nebol nájdený.");
    }
}