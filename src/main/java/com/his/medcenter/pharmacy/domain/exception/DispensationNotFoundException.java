package com.his.medcenter.pharmacy.domain.exception;

import com.his.medcenter.common.domain.exception.EntityNotFoundException;
import com.his.medcenter.pharmacy.domain.model.DispensationId;

public class DispensationNotFoundException extends EntityNotFoundException {

    public DispensationNotFoundException(DispensationId id) {
        super("Dispensation not found with id: " + id.value());
    }
}
