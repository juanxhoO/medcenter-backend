package com.his.medcenter.pharmacy.domain.exception;

import com.his.medcenter.common.domain.exception.BusinessConflictException;

public class MedicationAlreadyExistsException extends BusinessConflictException {

    public MedicationAlreadyExistsException(String message) {
        super(message);
    }
}