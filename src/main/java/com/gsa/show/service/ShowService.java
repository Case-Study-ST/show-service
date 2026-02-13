package com.gsa.show.service;

import com.gsa.show.client.TheatreClient;
import com.gsa.show.dto.CreateShowRequest;
import com.gsa.show.dto.ShowResponse;
import com.gsa.show.dto.ShowTimeResponse;
import com.gsa.show.dto.TheatreDTO;
import com.gsa.show.dto.TheatreShowResponse;
import com.gsa.show.dto.UpdateShowRequest;
import com.gsa.show.entity.Show;
import com.gsa.show.repository.ShowRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShowService {

    private final ShowRepository showRepository;
    private final TheatreClient theatreClient;

    public Show createShow(CreateShowRequest request) {

        Show show = Show.builder()
                .screenId(request.getScreenId())
                .movieId(request.getMovieId())
                .theatreId(request.getTheatreId())
                .startTime(request.getStartTime())
                .basePrice(request.getBasePrice())
                .status("ACTIVE")
                .build();

        return showRepository.save(show);
    }

    public List<ShowResponse> browseShows(Long movieId,
                                          LocalDate date,
                                          String city) {

        // Fetch shows by movie & date
        List<Show> shows =
                showRepository.findShowsByMovieAndDate(movieId, date);

        if (shows.isEmpty()) {
            return Collections.emptyList();
        }

        // Extract unique theatre IDs
        List<Long> theatreIds = shows.stream()
                .map(Show::getTheatreId)
                .distinct()
                .toList();

        // Single bulk call with city filter pushed down
        List<TheatreDTO> theatres =
                theatreClient.getTheatresByIdsAndCity(theatreIds, city);

        if (theatres.isEmpty()) {
            return Collections.emptyList();
        }

        // Convert to map for O(1) lookup
        Map<Long, TheatreDTO> theatreMap =
                theatres.stream()
                        .collect(Collectors.toMap(
                                TheatreDTO::getId,
                                Function.identity()
                        ));

        // Map shows to response only if theatre exists
        return shows.stream()
                .filter(show -> theatreMap.containsKey(show.getTheatreId()))
                .map(show -> {
                    TheatreDTO theatre =
                            theatreMap.get(show.getTheatreId());

                    return ShowResponse.builder()
                            .showId(show.getId())
                            .movieId(show.getMovieId())
                            .startTime(show.getStartTime())
                            .theatreName(theatre.getName())
                            .city(theatre.getCity())
                            .build();
                })
                .toList();
    }

    public List<TheatreShowResponse> browseShowsUnique(Long movieId,
                                                       LocalDate date,
                                                       String city) {

        List<Show> shows =
                showRepository.findShowsByMovieAndDate(movieId, date);

        if (shows.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> theatreIds = shows.stream()
                .map(Show::getTheatreId)
                .distinct()
                .toList();

        List<TheatreDTO> theatres =
                theatreClient.getTheatresByIdsAndCity(theatreIds, city);

        if (theatres.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, TheatreDTO> theatreMap =
                theatres.stream()
                        .collect(Collectors.toMap(
                                TheatreDTO::getId,
                                Function.identity()
                        ));

        // Group shows by theatreId
        Map<Long, List<Show>> groupedShows =
                shows.stream()
                        .filter(show -> theatreMap.containsKey(show.getTheatreId()))
                        .collect(Collectors.groupingBy(
                                Show::getTheatreId
                        ));

        // Build response
        return groupedShows.entrySet()
                .stream()
                .map(entry -> {

                    Long theatreId = entry.getKey();
                    TheatreDTO theatre = theatreMap.get(theatreId);

                    List<ShowTimeResponse> showTimes =
                            entry.getValue()
                                    .stream()
                                    .map(show -> ShowTimeResponse.builder()
                                            .showId(show.getId())
                                            .startTime(show.getStartTime())
                                            .build())
                                    .toList();

                    return TheatreShowResponse.builder()
                            .theatreId(theatreId)
                            .theatreName(theatre.getName())
                            .city(theatre.getCity())
                            .shows(showTimes)
                            .build();
                })
                .toList();
    }

    @Transactional
    public ShowResponse updateShow(Long showId, UpdateShowRequest request) {

        Show show = showRepository.findById(showId)
                .orElseThrow(() ->
                        new RuntimeException("Show not found with id: " + showId)
                );

        // Update fields
        show.setStartTime(request.getStartTime());
        show.setBasePrice(request.getBasePrice());

        if (request.getStatus() != null) {
            show.setStatus(request.getStatus());
        }

        showRepository.save(show);

        return ShowResponse.builder()
                .showId(show.getId())
                .movieId(show.getMovieId())
                .startTime(show.getStartTime())
                .theatreName(null) // Optional if not needed here
                .city(null)
                .build();
    }


    public void deleteShow(Long id) {
        showRepository.deleteById(id);
    }
}