package com.his.medcenter.consent.domain.exception;

import com.his.medcenter.common.domain.exception.BusinessConflictException;

public class ConsentAlreadyExistsException extends BusinessConflictException {

    public ConsentAlreadyExistsException(String message) {
        super(message);
    }
}

