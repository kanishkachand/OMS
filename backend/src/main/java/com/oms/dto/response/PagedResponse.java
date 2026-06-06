package com.oms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Generic paginated response wrapper.
 * <p>
 * Wraps Spring Data's Page information into a clean API contract.
 *
 * @param <T> the type of items in the page
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagedResponse<T> {

    private boolean success;
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;
    private LocalDateTime timestamp;

    /**
     * Factory method to create a PagedResponse from Spring Data Page.
     */
    public static <T> PagedResponse<T> of(org.springframework.data.domain.Page<T> springPage) {
        return PagedResponse.<T>builder()
                .success(true)
                .content(springPage.getContent())
                .page(springPage.getNumber())
                .size(springPage.getSize())
                .totalElements(springPage.getTotalElements())
                .totalPages(springPage.getTotalPages())
                .last(springPage.isLast())
                .timestamp(LocalDateTime.now())
                .build();
    }
}
