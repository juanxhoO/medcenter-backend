package com.his.medcenter.pharmacy.application.port.in;

import com.his.medcenter.pharmacy.application.dto.CreateStockCommand;
import com.his.medcenter.pharmacy.application.dto.StockResponseDto;

public interface CreateStockUseCase {

    StockResponseDto createStock(CreateStockCommand command);
}