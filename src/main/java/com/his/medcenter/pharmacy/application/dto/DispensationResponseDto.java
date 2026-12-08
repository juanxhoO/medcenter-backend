package com.his.medcenter.pharmacy.application.dto;

import com.his.medcenter.pharmacy.domain.model.Dispensation;
import com.his.medcenter.pharmacy.domain.model.DispensationStatus;
import com.his.medcenter.pharmacy.domain.model.DispensationType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record DispensationResponseDto(
        Long id,
        Long prescriptionId,
        Long patientId,
        Long dispensedByStaffId,
        DispensationType dispensationType,
        DispensationStatus status,
        BigDecimal totalAmount,
        BigDecimal patientAmount,
        BigDecimal coveredAmount,
        List<DispensationItemResponseDto> items,
        LocalDateTime dispensedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String notes
) {

    public static DispensationResponseDto fromDomain(Dispensation dispensation) {
        List<DispensationItemResponseDto> itemDtos = dispensation.getItems().stream()
                .map(DispensationItemResponseDto::fromDomain)
                .toList();

        return new DispensationResponseDto(
                dispensation.getId() != null ? dispensation.getId().value() : null,
                dispensation.getPrescriptionId(),
                dispensation.getPatientId(),
                dispensation.getDispensedByStaffId(),
                dispensation.getDispensationType(),
                dispensation.getStatus(),
                dispensation.getTotalAmount(),
                dispensation.getPatientAmount(),
                dispensation.getCoveredAmount(),
                itemDtos,
                dispensation.getDispensedAt(),
                dispensation.getCreatedAt(),
                dispensation.getUpdatedAt(),
                dispensation.getNotes()
        );
    }
}
