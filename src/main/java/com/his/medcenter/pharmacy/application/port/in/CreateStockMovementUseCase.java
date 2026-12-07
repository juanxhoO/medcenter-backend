package com.his.medcenter.pharmacy.application.port.in;

import com.his.medcenter.pharmacy.application.dto.CreateStockMovementCommand;
import com.his.medcenter.pharmacy.application.dto.StockMovementResponseDto;

public interface CreateStockMovementUseCase {

    StockMovementResponseDto createStockMovement(CreateStockMovementCommand command);
}
