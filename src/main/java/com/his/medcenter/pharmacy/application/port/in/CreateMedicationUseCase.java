package com.his.medcenter.pharmacy.application.port.in;

import com.his.medcenter.pharmacy.application.dto.CreateMedicationCommand;
import com.his.medcenter.pharmacy.application.dto.MedicationResponseDto;

public interface CreateMedicationUseCase {

    MedicationResponseDto createMedication(CreateMedicationCommand command);
}