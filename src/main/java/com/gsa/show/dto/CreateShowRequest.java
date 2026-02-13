package com.gsa.show.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class CreateShowRequest {

    @NotNull
    private Long screenId;

    @NotNull
    private Long movieId;

    @NotNull
    private Long theatreId;

    @NotNull
    private LocalDateTime startTime;

    @NotNull
    private BigDecimal basePrice;
}
