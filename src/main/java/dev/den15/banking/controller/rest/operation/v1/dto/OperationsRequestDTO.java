package dev.den15.banking.controller.rest.operation.v1.dto;

import dev.den15.banking.domain.operation.enums.OperationDirection;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record OperationsRequestDTO(
        OperationDirection direction,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate from,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate to,

        @Min(0)
        Integer page,

        @Min(1)
        @Max(100)
        Integer size
) {
    public OperationsRequestDTO {
        if (page == null) {
            page = 0;
        }

        if (size == null) {
            size = 20;
        }
    }
}