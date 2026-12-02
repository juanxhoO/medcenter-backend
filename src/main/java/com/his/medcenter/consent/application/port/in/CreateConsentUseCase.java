package com.his.medcenter.consent.application.port.in;

import com.his.medcenter.consent.application.dto.ConsentResponseDto;
import com.his.medcenter.consent.application.dto.CreateConsentCommand;

public interface CreateConsentUseCase {

    ConsentResponseDto createConsent(CreateConsentCommand command);
}

