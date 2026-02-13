package com.gsa.show.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class TheatreShowResponse {

    private Long theatreId;
    private String theatreName;
    private String city;
    private List<ShowTimeResponse> shows;
}