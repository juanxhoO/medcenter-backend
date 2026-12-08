package com.his.medcenter.pharmacy.application.dto;

import com.his.medcenter.pharmacy.domain.model.DispensationType;

import java.math.BigDecimal;
import java.util.List;

public record CreateDispensationCommand(
        Long prescriptionId,
        Long patientId,
        Long dispensedByStaffId,
        DispensationType dispensationType,
        List<CreateDispensationItemCommand> items,
        BigDecimal patientAmount,
        BigDecimal coveredAmount,
        String notes
) {
}
