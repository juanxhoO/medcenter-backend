package com.his.medcenter.consent.domain.exception;

import com.his.medcenter.common.domain.exception.DomainValidationException;

public class InvalidConsentDataException extends DomainValidationException {

    public InvalidConsentDataException(String message) {
        super(message);
    }
}

