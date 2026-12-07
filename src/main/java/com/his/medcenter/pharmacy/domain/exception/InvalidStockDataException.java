package com.his.medcenter.pharmacy.domain.exception;

public class InvalidStockDataException extends RuntimeException {

    public InvalidStockDataException(String message) {
        super(message);
    }
}