package dev.den15.banking.domain.operation.dto;

import dev.den15.banking.domain.operation.enums.OperationDirection;

import java.time.LocalDate;

public record OperationFilter(
        OperationDirection direction,
        LocalDate from,
        LocalDate to,
        int page,
        int size
) {}