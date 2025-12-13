package com.inohub.travel.hotelservice.controller;

import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.hotelservice.dto.HotelSearchResultDTO;
import com.inohub.travel.hotelservice.dto.PublicHotelResponseDTO;
import com.inohub.travel.hotelservice.service.PublicHotelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/public")
@Tag(name = "Public Hotel Services", description = "APIs for public hotel search and information retrieval")
public class PublicHotelController {
    private final PublicHotelService publicHotelService;


    @GetMapping("/search-hotel")
    @Operation(
            summary = "Search for hotels",
            description = "Search for available hotels based on location, dates, room requirements, and optional filters like price range, tags, and amenities"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Hotels found successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PaginatedResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid search parameters",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<PaginatedResponse<HotelSearchResultDTO>> searchHotels(
            @Parameter(
                    description = "Location to search for hotels",
                    required = true
            )
            @RequestParam String location,
            @Parameter(
                    description = "Check-in date (YYYY-MM-DD format)",
                    required = true
            )
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @Parameter(
                    description = "Check-out date (YYYY-MM-DD format)",
                    required = true
            )
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @Parameter(
                    description = "Number of rooms required",
                    required = true
            )
            @RequestParam int requiredRoomCount,
            @Parameter(
                    description = "Page number (0-based)"
            )
            @RequestParam(defaultValue = "0") int page,
            @Parameter(
                    description = "Number of results per page"
            )
            @RequestParam(defaultValue = "10") int size,
            @Parameter(
                    description = "Minimum price per night"
            )
            @RequestParam(required = false) Double minPrice,
            @Parameter(
                    description = "Maximum price per night"
            )
            @RequestParam(required = false) Double maxPrice,
            @Parameter(
                    description = "Hotel tags to filter by",
                    name = "tags",
                    in = ParameterIn.QUERY,
                    array = @ArraySchema(schema = @Schema(type = "string"))
            )
            @RequestParam(required = false) List<String> tags,
            @Parameter(
                    description = "Amenities to filter by",
                    name = "amenities",
                    in = ParameterIn.QUERY,
                    array = @ArraySchema(schema = @Schema(type = "string"))
            )
            @RequestParam(required = false) List<String> amenities
    ) {
        log.info("Searching hotels with: {}", checkIn + ", " + checkOut);
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(publicHotelService.searchHotels(location, checkIn, checkOut, requiredRoomCount, minPrice, maxPrice, tags, amenities, pageable));
    }

    @GetMapping("/{id}/get-hotel")
    @Operation(
            summary = "Get hotel details by ID",
            description = "Retrieves detailed information about a specific hotel including rooms, amenities, and availability for given dates"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Hotel details retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PublicHotelResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Hotel not found",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<PublicHotelResponseDTO> getHotelById(
            @Parameter(
                    description = "Hotel ID",
                    required = true
            )
            @PathVariable Long id,
            @Parameter(
                    description = "Check-in date (YYYY-MM-DD format)",
                    required = true
            )
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @Parameter(
                    description = "Check-out date (YYYY-MM-DD format)",
                    required = true
            )
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut
    ) {
        return ResponseEntity.ok(publicHotelService.getHotelById(id, checkIn, checkOut));
    }

    @GetMapping("/get-location")
    @Operation(
            summary = "Get all available locations",
            description = "Retrieves a list of all locations where hotels are available"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Locations retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = String.class))
                    )
            )
    })
    public ResponseEntity<List<String>> getLocations() {
        return ResponseEntity.ok(publicHotelService.getLocations());
    }

}
