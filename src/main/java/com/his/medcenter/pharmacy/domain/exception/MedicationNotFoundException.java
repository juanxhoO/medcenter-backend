package com.his.medcenter.pharmacy.domain.exception;

import com.his.medcenter.common.domain.exception.EntityNotFoundException;
import com.his.medcenter.pharmacy.domain.model.MedicationId;

public class MedicationNotFoundException extends EntityNotFoundException {

    public MedicationNotFoundException(MedicationId id) {
        super("Medication not found with id: " + id.value());
    }

    public MedicationNotFoundException(String message) {
        super(message);
    }
}