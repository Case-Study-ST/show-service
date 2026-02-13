package com.gsa.show.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Schema(description = "Request object for updating an existing show")
public class UpdateShowRequest {

    @NotNull
    @Schema(example = "2024-06-01T17:00:00", description = "Updated start time")
    private LocalDateTime startTime;

    @NotNull
    @Schema(example = "300.00", description = "Updated base price")
    private BigDecimal basePrice;

    @Schema(example = "ACTIVE", description = "Show status (ACTIVE / CANCELLED)")
    private String status;
}
