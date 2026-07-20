package dev.transitairquality.analytics.domain.model;

import java.util.List;

/** Generic pagination envelope returned by query use cases. */
public record PageResult<T>(List<T> content, int page, int size, long totalElements) {

    public int totalPages() {
        if (size <= 0) {
            return 0;
        }
        return (int) Math.ceil((double) totalElements / size);
    }

    public static <T> PageResult<T> of(List<T> content, int page, int size, long totalElements) {
        return new PageResult<>(content, page, size, totalElements);
    }
}
