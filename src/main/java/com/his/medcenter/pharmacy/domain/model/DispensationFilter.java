package com.his.medcenter.pharmacy.domain.model;

/**
 * Filter criteria for querying Dispensation aggregates.
 * All fields are optional; {@code null} fields are ignored.
 */
public record DispensationFilter(
        Long patientId,
        Long prescriptionId,
        Long dispensedByStaffId,
        DispensationStatus status,
        DispensationType dispensationType,
        String batchNumber,
        Boolean reversed,
        String search) {

    public static DispensationFilter empty() {
        return new DispensationFilter(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
    }
}