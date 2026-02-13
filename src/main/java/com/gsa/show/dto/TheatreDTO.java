package com.gsa.show.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class TheatreDTO {

    private Long id;
    private String name;
    private String city;
}
