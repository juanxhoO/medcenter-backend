package com.his.medcenter.pharmacy.domain.exception;

public class InvalidDispensationException extends RuntimeException {

    public InvalidDispensationException(String message) {
        super(message);
    }
}