package com.his.medcenter.consent.domain.exception;

import com.his.medcenter.common.domain.exception.EntityNotFoundException;
import com.his.medcenter.consent.domain.model.ConsentId;

public class ConsentNotFoundException extends EntityNotFoundException {

    public ConsentNotFoundException(ConsentId id) {
        super("Consent not found with id: " + id.value());
    }

    public ConsentNotFoundException(String message) {
        super(message);
    }
}

