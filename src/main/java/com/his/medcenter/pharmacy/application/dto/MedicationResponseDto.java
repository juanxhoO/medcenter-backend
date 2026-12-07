package com.his.medcenter.pharmacy.application.dto;

import com.his.medcenter.pharmacy.domain.model.Medication;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MedicationResponseDto(
        Long id,
        String code,
        String name,
        String genericName,
        String dosageForm,
        String strength,
        String unit,
        BigDecimal unitPrice,
        boolean controlled,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static MedicationResponseDto fromDomain(Medication medication) {
        return new MedicationResponseDto(
                medication.getId().value(),
                medication.getCode(),
                medication.getName(),
                medication.getGenericName(),
                medication.getDosageForm(),
                medication.getStrength(),
                medication.getUnit(),
                medication.getUnitPrice(),
                medication.isControlled(),
                medication.isActive(),
                medication.getCreatedAt(),
                medication.getUpdatedAt()
        );
    }
}