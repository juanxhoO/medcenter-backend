package com.his.medcenter.pharmacy.application.port.in;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.pharmacy.application.dto.StockMovementResponseDto;
import com.his.medcenter.pharmacy.domain.model.StockMovementFilter;
import com.his.medcenter.pharmacy.domain.model.StockMovementId;

public interface GetStockMovementUseCase {

    StockMovementResponseDto getStockMovementById(StockMovementId id);

    InfinityPaginationResponse<StockMovementResponseDto> getStockMovements(
            StockMovementFilter filter,
            PaginationQuery pagination
    );
}
