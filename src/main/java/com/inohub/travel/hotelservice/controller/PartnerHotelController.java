package com.inohub.travel.hotelservice.controller;

import com.inohub.travel.common.util.LocationService;
import com.inohub.travel.hotelservice.dto.CreateHotelRequest;
import com.inohub.travel.hotelservice.dto.HotelResponseDTO;
import com.inohub.travel.hotelservice.dto.UpdateHotelRequest;
import com.inohub.travel.hotelservice.service.PartnerHotelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/partner")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Partner Hotel Management", description = "APIs for partners to manage their hotels, create, update, and delete hotel information")
public class PartnerHotelController {
    private final PartnerHotelService partnerHotelService;
    private final LocationService locationService;

    @PostMapping("/createhotel")
    @Operation(
            summary = "Create a new hotel",
            description = "Creates a new hotel for the authenticated partner"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Hotel created successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(type = "integer")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid hotel data",
                    content = @Content(schema = @Schema(hidden = true))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<?> createHotel(
            @Parameter(
                    description = "Hotel creation data",
                    required = true
            )
            @RequestBody @Valid CreateHotelRequest createHotelRequest
    ) {
        String uid = getTokenUid();
        long hotel_Id = partnerHotelService.createHotel(createHotelRequest, uid);
        return ResponseEntity.status(HttpStatus.CREATED).body(hotel_Id);
    }

    @GetMapping("/gethotels")
    @Operation(
            summary = "Get partner hotels",
            description = "Retrieves all hotels owned by the authenticated partner"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Partner hotels retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = HotelResponseDTO.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<List<HotelResponseDTO>> getPartnerHotels() {
        String partnerId = getTokenUid(); // Extract Firebase UID
        List<HotelResponseDTO> hotels = partnerHotelService.getHotelsByPartner(partnerId);
        return ResponseEntity.ok(hotels);
    }

    @PatchMapping("/{hotelId}/updatehotel")
    @Operation(
            summary = "Update hotel information",
            description = "Updates the information of a specific hotel owned by the authenticated partner"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Hotel updated successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = HotelResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid Parameter",
                    content = @Content(schema = @Schema(hidden = true))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<HotelResponseDTO> updateHotel(
            @Parameter(
                    description = "Hotel ID to update",
                    required = true
            )
            @PathVariable Long hotelId,
            @Parameter(
                    description = "Hotel update data",
                    required = true
            )
            @Valid @RequestBody UpdateHotelRequest updateHotelRequest
    ) {
        String uid = getTokenUid();
        HotelResponseDTO hotelResponseDTO = partnerHotelService.updateHotel(hotelId, uid, updateHotelRequest);
        return ResponseEntity.ok(hotelResponseDTO);
    }

    @DeleteMapping("/{hotelId}/deletehotel")
    @Operation(
            summary = "Delete hotel",
            description = "Permanently deletes a hotel owned by the authenticated partner"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Hotel deleted successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid parameter"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access"
            )
    })
    public ResponseEntity<Void> deleteHotel(
            @Parameter(
                    description = "Hotel ID to delete",
                    required = true
            )
            @PathVariable Long hotelId
    ) {
        String uid = getTokenUid();
        partnerHotelService.deleteHotel(hotelId, uid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/get-area")
    @Operation(
            summary = "Get all available areas",
            description = "Retrieves a list of all available areas for hotel registration"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Areas retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation=String.class))
                    )
            )
    })
    public ResponseEntity<List<String>> getAllArea() {
        return ResponseEntity.ok(locationService.getAllArea());
    }


    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
