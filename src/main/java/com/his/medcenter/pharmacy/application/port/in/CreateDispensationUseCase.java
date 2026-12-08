package com.his.medcenter.pharmacy.application.port.in;

import com.his.medcenter.pharmacy.application.dto.CreateDispensationCommand;
import com.his.medcenter.pharmacy.application.dto.DispensationResponseDto;

public interface CreateDispensationUseCase {

    DispensationResponseDto createDispensation(CreateDispensationCommand command);
}
