package com.his.medcenter.pharmacy.domain.exception;

import com.his.medcenter.common.domain.exception.BusinessConflictException;

public class StockAlreadyExistsException extends BusinessConflictException {

    public StockAlreadyExistsException(String message) {
        super(message);
    }
}