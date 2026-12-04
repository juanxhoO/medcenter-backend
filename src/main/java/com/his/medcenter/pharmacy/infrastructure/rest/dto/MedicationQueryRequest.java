package com.his.medcenter.pharmacy.infrastructure.rest.dto;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.SortDirection;
import com.his.medcenter.pharmacy.domain.model.MedicationFilter;

/**
 * Query parameters for filtering, sorting, and paginating medications
 * via {@code GET /api/v1/pharmacy/medications}.
 */
public record MedicationQueryRequest(
        String code,
        String name,
        String genericName,
        String dosageForm,
        String strength,
        Boolean controlled,
        Boolean active,
        Integer page,
        Integer limit,
        String sortBy,
        SortDirection sortDirection
) {

    public MedicationFilter toFilter() {
        return new MedicationFilter(
                code,
                name,
                genericName,
                dosageForm,
                strength,
                controlled,
                active
        );
    }

    public PaginationQuery toPagination() {
        return PaginationQuery.of(page, limit, sortBy, sortDirection);
    }
}