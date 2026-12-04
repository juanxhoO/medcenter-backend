package com.his.medcenter.pharmacy.application.dto;

import java.math.BigDecimal;

/**
 * Command to create a new medication in the pharmacy catalog.
 *
 * <p>The medication ID, active status, and timestamps are managed by
 * the domain and persistence layers.</p>
 */
public record CreateMedicationCommand(
        String code,
        String name,
        String genericName,
        String dosageForm,
        String strength,
        String unit,
        BigDecimal unitPrice,
        boolean controlled
) {
}