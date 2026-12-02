package com.his.medcenter.common.domain.model;

import java.util.List;
import java.util.Objects;

/**
 * Framework-agnostic pagination query parameters for domain repositories
 * and application services. Uses 1-based page indexing and caps {@code limit}
 * at {@value #MAX_LIMIT} to protect against unbounded queries.
 */
public record PaginationQuery(
        int page,
        int limit,
        String sortBy,
        SortDirection sortDirection
) {

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_LIMIT = 10;
    public static final int MAX_LIMIT = 50;

    public PaginationQuery {
        page = Math.max(page, DEFAULT_PAGE);
        if (limit < 1) {
            limit = DEFAULT_LIMIT;
        } else if (limit > MAX_LIMIT) {
            limit = MAX_LIMIT;
        }
        sortBy = (sortBy != null && !sortBy.isBlank()) ? sortBy.trim() : null;
        sortDirection = sortDirection != null ? sortDirection : SortDirection.DESC;
    }

    public static PaginationQuery of(Integer page, Integer limit, String sortBy, SortDirection sortDirection) {
        return new PaginationQuery(
                page != null ? page : DEFAULT_PAGE,
                limit != null ? limit : DEFAULT_LIMIT,
                sortBy,
                sortDirection
        );
    }

    public int zeroBasedPage() {
        return page - 1;
    }

    public enum SortDirection {
        ASC,
        DESC;

        public boolean isAscending() {
            return this == ASC;
        }
    }

    /**
     * Generic framework-agnostic page result returned by domain repositories.
     */
    public record PagedResult<T>(
            List<T> items,
            boolean hasNextPage,
            long totalElements
    ) {
        public PagedResult {
            Objects.requireNonNull(items, "Items cannot be null");
        }
    }
}

