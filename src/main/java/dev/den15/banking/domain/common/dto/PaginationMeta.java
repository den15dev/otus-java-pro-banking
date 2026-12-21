package dev.den15.banking.domain.common.dto;

public record PaginationMeta(
        int page,
        int size,
        long totalItems,
        int totalPages
) {}
