package com.his.medcenter.pharmacy.application.port.in;

import com.his.medcenter.pharmacy.application.dto.DispensationResponseDto;
import com.his.medcenter.pharmacy.application.dto.ReverseDispensationCommand;
import com.his.medcenter.pharmacy.domain.model.DispensationId;

public interface ReverseDispensationUseCase {

    DispensationResponseDto reverseDispensation(
            DispensationId id,
            ReverseDispensationCommand command
    );
}
