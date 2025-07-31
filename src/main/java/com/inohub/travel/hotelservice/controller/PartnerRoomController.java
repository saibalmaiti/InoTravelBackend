package com.inohub.travel.hotelservice.controller;

import com.inohub.travel.hotelservice.dto.CreateRoomRequest;
import com.inohub.travel.hotelservice.dto.RoomResponseDTO;
import com.inohub.travel.hotelservice.dto.UpdateRoomRequest;
import com.inohub.travel.hotelservice.service.PartnerRoomService;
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
@Tag(name = "Partner Room Management", description = "APIs for partners to manage rooms in their hotels, create, update, and delete room information")
public class PartnerRoomController {
    private final PartnerRoomService partnerRoomService;

    @PostMapping("/{hotelId}/rooms")
    @Operation(
            summary = "Add rooms to a hotel",
            description = "Adds multiple rooms to a specific hotel owned by the authenticated partner"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Rooms added successfully",
                    content = @Content(schema = @Schema(hidden = true))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid room data",
                    content = @Content(schema = @Schema(hidden = true))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<?> addRoom(
            @Parameter(
                    description = "Hotel ID to add rooms to",
                    required = true
            )
            @PathVariable Long hotelId,
            @Parameter(
                    description = "List of rooms to add",
                    required = true
            )
            @RequestBody @Valid List<CreateRoomRequest> request
    ) {
        String uid = getTokenUid();
        partnerRoomService.addRooms(uid, hotelId, request);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @GetMapping("/{hotelId}/rooms")
    @Operation(
            summary = "Get hotel rooms",
            description = "Retrieves all rooms for a specific hotel owned by the authenticated partner"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Hotel rooms retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = RoomResponseDTO.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access",
                    content = @Content(schema = @Schema(hidden = true))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Hotel Id not found",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<List<RoomResponseDTO>> getRooms(
            @Parameter(
                    description = "Hotel ID to get rooms for",
                    required = true
            )
            @PathVariable Long hotelId
    ) {
        String uid = getTokenUid();
        List<RoomResponseDTO> rooms = partnerRoomService.getRooms(uid, hotelId);
        return ResponseEntity.ok(rooms);
    }

    @PatchMapping("/{roomId}/rooms")
    @Operation(
            summary = "Update room information",
            description = "Updates the information of a specific room owned by the authenticated partner"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Room updated successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RoomResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid update data",
                    content = @Content(schema = @Schema(hidden = true))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access"
            )
    })
    public ResponseEntity<RoomResponseDTO> updateRoom(
            @Parameter(
                    description = "Room ID to update",
                    required = true
            )
            @PathVariable Long roomId,
            @Parameter(
                    description = "Room update data",
                    required = true
            )
            @RequestBody @Valid UpdateRoomRequest request
    ) {
        String uid = getTokenUid();
        RoomResponseDTO roomResponseDTO = partnerRoomService.updateRoom(uid, roomId, request);
        return ResponseEntity.ok(roomResponseDTO);
    }

    @DeleteMapping("/{roomId}/rooms")
    @Operation(
            summary = "Delete room",
            description = "Permanently deletes a room owned by the authenticated partner"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Room deleted successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Incorrect parameter, room not found"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access"
            )
    })
    public ResponseEntity<Void> deleteRoom(
            @Parameter(
                    description = "Room ID to delete",
                    required = true
            )
            @PathVariable Long roomId
    ) {
        String uid = getTokenUid();
        partnerRoomService.deleteRoom(uid, roomId);
        return ResponseEntity.noContent().build();
    }


    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
