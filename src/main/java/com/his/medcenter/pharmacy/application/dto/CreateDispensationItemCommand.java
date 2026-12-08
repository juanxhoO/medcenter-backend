package com.his.medcenter.pharmacy.application.dto;

import java.math.BigDecimal;

public record CreateDispensationItemCommand(
        Long prescriptionItemId,
        Long medicationId,
        Long stockId,
        int quantity,
        BigDecimal unitPriceAtDispense,
        String dosageInstruction
) {
}
