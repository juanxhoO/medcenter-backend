package com.his.medcenter.pharmacy.domain.model;

/**
 * Filter criteria for querying Medication aggregates.
 * All fields are optional; {@code null} fields are ignored.
 */
public record MedicationFilter(
        String code,
        String name,
        String genericName,
        String dosageForm,
        String strength,
        Boolean controlled,
        Boolean active
) {

    public static MedicationFilter empty() {
        return new MedicationFilter(
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }
}