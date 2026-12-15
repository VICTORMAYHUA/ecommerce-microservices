package com.ecommerce.product.application.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Página de resultados con un formato JSON estable (no expone la clase interna de Spring Data).
 */
public record PageResponse<ContentType>(
        List<ContentType> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages
) {

    public static <EntityType, ContentType> PageResponse<ContentType> fromPage(Page<EntityType> entityPage,
                                                                             Function<EntityType, ContentType> contentMapper) {
        return new PageResponse<>(
                entityPage.getContent().stream().map(contentMapper).toList(),
                entityPage.getNumber(),
                entityPage.getSize(),
                entityPage.getTotalElements(),
                entityPage.getTotalPages()
        );
    }
}
