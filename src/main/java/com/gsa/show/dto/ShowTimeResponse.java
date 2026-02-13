package com.gsa.show.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class ShowTimeResponse {

    private Long showId;
    private LocalDateTime startTime;
}
