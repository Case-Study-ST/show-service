package com.gsa.show.controller;

import com.gsa.show.dto.CreateShowRequest;
import com.gsa.show.dto.ShowResponse;
import com.gsa.show.dto.TheatreShowResponse;
import com.gsa.show.dto.UpdateShowRequest;
import com.gsa.show.service.ShowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
@Tag(name = "Show Management", description = "APIs for managing movie shows and browsing theatres")
public class ShowController {

    private final ShowService showService;


    @Operation(
            summary = "Create a new show",
            description = "Creates a new movie show for a specific theatre, screen, and start time."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Show created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload", content = @Content),
            @ApiResponse(responseCode = "404", description = "Theatre or screen not found", content = @Content)
    })
    @PostMapping
    public ResponseEntity<?> createShow(
            @Valid @RequestBody CreateShowRequest request) {

        return ResponseEntity.ok(showService.createShow(request));
    }


    @Operation(
            summary = "Browse shows by movie, date, and city",
            description = "Returns list of theatres running the selected movie in a given city on a specified date."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Shows retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid query parameters", content = @Content)
    })
    @GetMapping("/browse")
    public ResponseEntity<List<ShowResponse>> browse(

            @Parameter(description = "Movie ID", example = "101", required = true)
            @RequestParam Long movieId,

            @Parameter(description = "Date in yyyy-MM-dd format", example = "2024-06-01", required = true)
            @RequestParam String date,

            @Parameter(description = "City name", example = "Bangalore", required = true)
            @RequestParam String city) {

        return ResponseEntity.ok(
                showService.browseShows(
                        movieId,
                        LocalDate.parse(date),
                        city
                )
        );
    }

    @Operation(
            summary = "Browse unique theatres with grouped show timings",
            description = "Returns unique theatres running the selected movie in a city with grouped show timings for the given date."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Theatre-wise grouped shows retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid query parameters", content = @Content)
    })
    @GetMapping("/browse/unique")
    public ResponseEntity<List<TheatreShowResponse>> browseUnique(

            @Parameter(description = "Movie ID", example = "101", required = true)
            @RequestParam Long movieId,

            @Parameter(description = "Date in yyyy-MM-dd format", example = "2024-06-01", required = true)
            @RequestParam String date,

            @Parameter(description = "City name", example = "Bangalore", required = true)
            @RequestParam String city) {

        return ResponseEntity.ok(
                showService.browseShowsUnique(
                        movieId,
                        LocalDate.parse(date),
                        city
                )
        );
    }

    @Operation(
            summary = "Update an existing show",
            description = "Updates start time, price, or status of a show"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Show updated successfully"),
            @ApiResponse(responseCode = "404", description = "Show not found", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<ShowResponse> updateShow(

            @Parameter(description = "Show ID", example = "1", required = true)
            @PathVariable Long id,

            @Valid @RequestBody UpdateShowRequest request) {

        return ResponseEntity.ok(
                showService.updateShow(id, request)
        );
    }


    @Operation(
            summary = "Delete show by ID",
            description = "Deletes an existing show. Only allowed if business rules permit deletion."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Show deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Show not found", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(

            @Parameter(description = "Show ID", example = "10", required = true)
            @PathVariable Long id) {

        showService.deleteShow(id);
        return ResponseEntity.noContent().build();
    }
}
