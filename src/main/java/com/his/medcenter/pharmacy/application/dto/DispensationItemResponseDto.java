package com.his.medcenter.pharmacy.application.dto;

import com.his.medcenter.pharmacy.domain.model.DispensationItem;

import java.math.BigDecimal;
import java.util.UUID;

public record DispensationItemResponseDto(
        UUID id,
        Long prescriptionItemId,
        Long medicationId,
        Long stockId,
        int quantity,
        BigDecimal unitPriceAtDispense,
        BigDecimal subtotal,
        String dosageInstruction
) {

    public static DispensationItemResponseDto fromDomain(DispensationItem item) {
        return new DispensationItemResponseDto(
                item.getId(),
                item.getPrescriptionItemId(),
                item.getMedicationId().value(),
                item.getStockId().value(),
                item.getQuantity(),
                item.getUnitPriceAtDispense(),
                item.getSubtotal(),
                item.getDosageInstruction()
        );
    }
}
