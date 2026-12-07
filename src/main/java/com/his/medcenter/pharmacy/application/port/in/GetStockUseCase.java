package com.his.medcenter.pharmacy.application.port.in;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.pharmacy.application.dto.StockResponseDto;
import com.his.medcenter.pharmacy.domain.model.StockFilter;
import com.his.medcenter.pharmacy.domain.model.StockId;

import java.util.List;

public interface GetStockUseCase {

    // ── Single-entity lookups ────────────────────────────────────────────

    StockResponseDto getStockById(StockId id);

    // ── Collection queries ───────────────────────────────────────────────

    List<StockResponseDto> getAllStock();

    InfinityPaginationResponse<StockResponseDto> getStock(
            StockFilter filter,
            PaginationQuery pagination);

    // ── Medication queries ───────────────────────────────────────────────

    List<StockResponseDto> getStockByMedicationId(Long medicationId);

    // ── Inventory queries ────────────────────────────────────────────────

    List<StockResponseDto> getAvailableStock();

    List<StockResponseDto> getExpiringStock();
}