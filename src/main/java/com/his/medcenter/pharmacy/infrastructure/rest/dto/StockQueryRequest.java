package com.his.medcenter.pharmacy.infrastructure.rest.dto;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.SortDirection;
import com.his.medcenter.pharmacy.domain.model.StockFilter;

import java.time.LocalDate;

/**
 * Query parameters for filtering, sorting, and paginating pharmacy stock
 * via {@code GET /api/v1/pharmacy/stocks}.
 */
public record StockQueryRequest(
        Long medicationId,
        String batchNumber,
        LocalDate expiryDateFrom,
        LocalDate expiryDateTo,
        LocalDate receivedDateFrom,
        LocalDate receivedDateTo,
        String storageLocation,
        Boolean availableOnly,
        Boolean expiringOnly,
        Integer page,
        Integer limit,
        String sortBy,
        SortDirection sortDirection
) {

    public StockFilter toFilter() {
        return new StockFilter(
                medicationId,
                batchNumber,
                expiryDateFrom,
                expiryDateTo,
                receivedDateFrom,
                receivedDateTo,
                storageLocation,
                availableOnly,
                expiringOnly
        );
    }

    public PaginationQuery toPagination() {
        return PaginationQuery.of(page, limit, sortBy, sortDirection);
    }
}
