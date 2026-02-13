package com.gsa.show.client;

import com.gsa.show.dto.TheatreDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class TheatreClient {

    private final RestTemplate restTemplate;

    @Value("${theatre.service.url}")
    private String theatreServiceUrl;


    @CircuitBreaker(name = "theatreService", fallbackMethod = "fallbackTheatreById")
    public TheatreDTO getTheatreById(Long theatreId) {

        return restTemplate.getForObject(
                theatreServiceUrl + "/" + theatreId,
                TheatreDTO.class
        );
    }


    // Fallback method
    public TheatreDTO fallbackTheatreById(Long theatreId, Throwable ex) {

        log.error("Circuit breaker triggered for getTheatreById(). theatreId={}, reason={}",
                theatreId,
                ex.getMessage(),
                ex);

        // Option 1 — return default object
        return TheatreDTO.builder()
                .id(theatreId)
                .name("Unavailable")
                .city("Unavailable")
                .build();

    }

    @CircuitBreaker(name = "theatreService", fallbackMethod = "fallbackTheatres")
    public List<TheatreDTO> getTheatresByIdsAndCity(
            List<Long> ids,
            String city) {

        String url = theatreServiceUrl + "/bulk/by-city?city=" + city;

        ResponseEntity<List<TheatreDTO>> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.POST,
                        new HttpEntity<>(ids),
                        new ParameterizedTypeReference<List<TheatreDTO>>() {}
                );

        return response.getBody();
    }

    // Fallback method
    public List<TheatreDTO> fallbackTheatres(
            List<Long> ids,
            String city,
            Throwable ex) {

        log.error(
                "Circuit breaker triggered for bulk theatre lookup. city={}, theatreIds={}, reason={}",
                city,
                ids,
                ex.getMessage(),
                ex
        );

        return Collections.emptyList();
    }

}
