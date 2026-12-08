package com.his.medcenter.pharmacy.application.port.in;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.pharmacy.application.dto.DispensationResponseDto;
import com.his.medcenter.pharmacy.domain.model.DispensationFilter;
import com.his.medcenter.pharmacy.domain.model.DispensationId;

public interface GetDispensationUseCase {

    DispensationResponseDto getDispensationById(DispensationId id);

    InfinityPaginationResponse<DispensationResponseDto> getDispensations(
            DispensationFilter filter,
            PaginationQuery pagination
    );
}
