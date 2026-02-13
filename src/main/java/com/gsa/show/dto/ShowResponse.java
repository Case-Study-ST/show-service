package com.gsa.show.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class ShowResponse {

    private Long showId;
    private Long movieId;
    private LocalDateTime startTime;
    private String theatreName;
    private String city;
}
