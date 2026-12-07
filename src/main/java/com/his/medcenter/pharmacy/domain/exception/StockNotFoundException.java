package com.his.medcenter.pharmacy.domain.exception;

import com.his.medcenter.common.domain.exception.EntityNotFoundException;
import com.his.medcenter.pharmacy.domain.model.StockId;

public class StockNotFoundException extends EntityNotFoundException {

    public StockNotFoundException(StockId id) {
        super("Stock not found with id: " + id.value());
    }

    public StockNotFoundException(String message) {
        super(message);
    }
}