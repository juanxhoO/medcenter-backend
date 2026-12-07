package com.his.medcenter.clinical.application.port.in.prescription;

import com.his.medcenter.clinical.application.dto.PrescriptionResponseDto;
import com.his.medcenter.clinical.domain.model.PrescriptionId;

public interface ChangePrescriptionStatusUseCase {

    PrescriptionResponseDto cancelPrescription(
            PrescriptionId prescriptionId,
            String reason);
}