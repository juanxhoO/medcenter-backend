package com.his.medcenter.pharmacy.domain.exception;

import com.his.medcenter.common.domain.exception.BusinessConflictException;

public class InsufficientStockException extends BusinessConflictException {

    public InsufficientStockException(String message) {
        super(message);
    }
}
