package com.his.medcenter.pharmacy.infrastructure.rest.dto;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.SortDirection;
import com.his.medcenter.pharmacy.domain.model.StockMovementFilter;
import com.his.medcenter.pharmacy.domain.model.StockMovementType;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Query parameters for filtering, sorting, and paginating stock movements
 * via {@code GET /api/v1/pharmacy/stock-movements}.
 */
public record StockMovementQueryRequest(
        Long stockId,
        Long medicationId,
        StockMovementType movementType,
        String referenceType,
        String referenceId,
        UUID performedBy,
        LocalDateTime createdAtFrom,
        LocalDateTime createdAtTo,
        Integer page,
        Integer limit,
        String sortBy,
        SortDirection sortDirection
) {

    public StockMovementFilter toFilter() {
        return new StockMovementFilter(
                stockId,
                medicationId,
                movementType,
                referenceType,
                referenceId,
                performedBy,
                createdAtFrom,
                createdAtTo
        );
    }

    public PaginationQuery toPagination() {
        return PaginationQuery.of(page, limit, sortBy, sortDirection);
    }
}
