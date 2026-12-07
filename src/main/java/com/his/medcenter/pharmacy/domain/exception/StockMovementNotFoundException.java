package com.his.medcenter.pharmacy.domain.exception;

import com.his.medcenter.common.domain.exception.EntityNotFoundException;
import com.his.medcenter.pharmacy.domain.model.StockMovementId;

public class StockMovementNotFoundException extends EntityNotFoundException {

    public StockMovementNotFoundException(StockMovementId id) {
        super("Stock movement not found with id: " + id.value());
    }
}
