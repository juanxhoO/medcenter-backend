package com.his.medcenter.pharmacy.domain.exception;

public class InvalidMedicationDataException extends RuntimeException {

    public InvalidMedicationDataException(String message) {
        super(message);
    }
}