package com.stark.vms.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Paginated collection response with page metadata")
public class PageResponse<T> {

    @Schema(description = "List of items on the current page")
    private List<T> content;

    @Schema(description = "Zero-based current page index", example = "0")
    private int pageNumber;

    @Schema(description = "Requested page size", example = "10")
    private int pageSize;

    @Schema(description = "Total number of matching elements across all pages", example = "10")
    private long totalElements;

    @Schema(description = "Total number of available pages", example = "1")
    private int totalPages;

    @Schema(description = "True when this is the final page", example = "true")
    private boolean last;

    @Schema(description = "True when subsequent pages exist", example = "false")
    private boolean hasNext;

    public static <T> PageResponse<T> fromPage(Page<T> page) {
        return PageResponse.<T>builder()
                .content(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .build();
    }
}
