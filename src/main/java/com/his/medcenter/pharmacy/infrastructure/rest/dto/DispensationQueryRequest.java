package com.his.medcenter.pharmacy.infrastructure.rest.dto;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.SortDirection;
import com.his.medcenter.pharmacy.domain.model.DispensationFilter;
import com.his.medcenter.pharmacy.domain.model.DispensationStatus;
import com.his.medcenter.pharmacy.domain.model.DispensationType;

/**
 * Query parameters for filtering, sorting, and paginating dispensations
 * via {@code GET /api/v1/pharmacy/dispensations}.
 */
public record DispensationQueryRequest(
        Long patientId,
        Long prescriptionId,
        Long dispensedByStaffId,
        DispensationStatus status,
        DispensationType dispensationType,
        String batchNumber,
        Boolean reversed,
        String search,
        Integer page,
        Integer limit,
        String sortBy,
        SortDirection sortDirection
) {

    public DispensationFilter toFilter() {
        return new DispensationFilter(
                patientId,
                prescriptionId,
                dispensedByStaffId,
                status,
                dispensationType,
                batchNumber,
                reversed,
                search
        );
    }

    public PaginationQuery toPagination() {
        return PaginationQuery.of(page, limit, sortBy, sortDirection);
    }
}
