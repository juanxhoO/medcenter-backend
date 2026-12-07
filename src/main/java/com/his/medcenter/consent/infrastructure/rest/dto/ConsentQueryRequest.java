package com.his.medcenter.consent.infrastructure.rest.dto;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.SortDirection;
import com.his.medcenter.consent.domain.model.ConsentFilter;
import com.his.medcenter.consent.domain.model.ConsentType;

import java.util.UUID;

/**
 * Query parameters for filtering, sorting, and paginating consents
 * via {@code GET /api/v1/consents}.
 */
public record ConsentQueryRequest(
        UUID patientId,
        UUID grantedToUserId,
        ConsentType consentType,
        Boolean active,
        String documentHash,
        Integer page,
        Integer limit,
        String sortBy,
        SortDirection sortDirection
) {

    public ConsentFilter toFilter() {
        return new ConsentFilter(
                patientId,
                grantedToUserId,
                consentType,
                active,
                documentHash
        );
    }

    public PaginationQuery toPagination() {
        return PaginationQuery.of(page, limit, sortBy, sortDirection);
    }
}

