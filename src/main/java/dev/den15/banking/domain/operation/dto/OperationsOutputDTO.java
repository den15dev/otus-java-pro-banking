package dev.den15.banking.domain.operation.dto;

import dev.den15.banking.domain.common.dto.PaginationMeta;

import java.util.List;

public record OperationsOutputDTO(
        List<OperationSummaryDTO> items,
        PaginationMeta meta
) {}