package com.dosemate.common.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Paginated list response.
 *
 * <p>Wrap paginated results in this class and return inside {@link ApiResponse#ok(Object)}.
 *
 * @param <T> type of each item in the page
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor
public class PageResponse<T> {

    /** The items in this page. */
    private List<T> content;

    /** 0-based page number. */
    private int page;

    /** Number of items per page. */
    private int size;

    /** Total number of items across all pages. */
    private long totalElements;

    /** Total number of pages. */
    private int totalPages;

    /** True if this is the first page. */
    private boolean first;

    /** True if this is the last page. */
    private boolean last;

    /**
     * Create from Spring Data's {@link org.springframework.data.domain.Page}.
     */
    public static <T> PageResponse<T> of(org.springframework.data.domain.Page<T> page) {
        return new PageResponse<>(
            page.getContent(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages(),
            page.isFirst(),
            page.isLast()
        );
    }
}
