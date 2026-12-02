package com.his.medcenter.common.application.dto;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;

import java.util.List;
import java.util.function.Function;

/**
 * Standardized paginated API response wrapper reusable across all modules.
 * Mirrors the infinity-pagination pattern ({@code data} + {@code hasNextPage})
 * while also exposing page metadata.
 */
public record InfinityPaginationResponse<T>(
        List<T> data,
        boolean hasNextPage,
        int page,
        int limit,
        long totalElements
) {

    public static <D, R> InfinityPaginationResponse<R> from(
            PagedResult<D> result,
            PaginationQuery query,
            Function<D, R> mapper
    ) {
        List<R> mapped = result.items().stream().map(mapper).toList();
        return new InfinityPaginationResponse<>(
                mapped,
                result.hasNextPage(),
                query.page(),
                query.limit(),
                result.totalElements()
        );
    }
}

